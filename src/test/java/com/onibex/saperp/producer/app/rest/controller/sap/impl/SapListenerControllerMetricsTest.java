/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Producer.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.saperp.producer.app.rest.controller.sap.impl;

import com.onibex.saperp.producer.app.rest.controller.actuator.MetricsHelper;
import com.onibex.saperp.producer.app.rest.controller.sap.security.SecurityRestUtils;
import com.onibex.saperp.producer.domain.metrics.dto.ProducerMetric;
import com.onibex.saperp.producer.domain.sap.ISapservice;
import com.onibex.saperp.producer.domain.sap.config.SapServiceProperties;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Metrics counted by the SAP endpoints. The asynchronous one (the one SAP uses) did not count
 * anything before. MetricsHelper keeps static counters, so each test starts and ends at zero.
 */
class SapListenerControllerMetricsTest {

    private static final String AUTHORIZATION = "Basic test";
    // Non-ASCII on purpose: the metric counts bytes, not characters.
    private static final String JSON = "{\"MATNR\":\"ñandú-001\"}";
    private static final long JSON_BYTES = JSON.getBytes(StandardCharsets.UTF_8).length;

    private ISapservice service;
    private SecurityRestUtils securityRestUtils;
    private SapListenerController controller;

    @BeforeEach
    void setUp() {
        MetricsHelper.resetMetrics();
        service = mock(ISapservice.class);
        securityRestUtils = mock(SecurityRestUtils.class);
        controller = new SapListenerController(service, securityRestUtils, mock(SapServiceProperties.class));
    }

    @AfterEach
    void tearDown() {
        MetricsHelper.resetMetrics();
    }

    private void authorized(boolean value) {
        when(securityRestUtils.isAuthorized(eq(AUTHORIZATION), any(), any())).thenReturn(value);
    }

    private static InputStream body(String text) {
        return new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8));
    }

    private static void assertCounters(long requests, long errors, long bytes) {
        ProducerMetric metric = MetricsHelper.calculateMetric(new ProducerMetric());
        assertEquals(requests, metric.getRequests().longValue(), "requests");
        assertEquals(errors, metric.getApiErrorRate().longValue(), "errors");
        assertEquals(bytes, metric.getProcessedData().longValue(), "processed bytes");
    }

    @Test
    void saveData_accepted_countsRequestAndBytes() throws Exception {
        authorized(true);
        when(service.saveData(JSON)).thenReturn(true);

        controller.saveData(body(JSON), AUTHORIZATION);

        verify(service).saveData(JSON);
        assertCounters(1, 0, JSON_BYTES);
    }

    @Test
    void saveData_malformedJson_countsAnErrorAndStillAnswers201() throws Exception {
        authorized(true);
        when(service.saveData("{not json")).thenReturn(false);

        // No exception: the endpoint keeps answering 201 (@ResponseStatus), as SAP expects.
        controller.saveData(body("{not json"), AUTHORIZATION);

        verify(service).saveData("{not json");
        assertCounters(1, 1, "{not json".length());
    }

    @Test
    void saveData_badCredentials_countsAnErrorWithoutBytesAndAnswers401() {
        authorized(false);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> controller.saveData(body(JSON), AUTHORIZATION));

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
        verifyNoInteractions(service);
        assertCounters(1, 1, 0);
    }

    @Test
    void saveDataSynchronous_accepted_countsAsBefore() throws Exception {
        authorized(true);
        when(service.saveDataSynchronous("{\"a\":1}")).thenReturn("{\"offset\":0}");

        controller.saveDataSynchronous(body("{\"a\":1}"), AUTHORIZATION);

        assertCounters(1, 0, "{\"a\":1}".length());
    }

    @Test
    void saveDataSynchronous_badCredentials_countsAsBefore() {
        authorized(false);

        assertThrows(ResponseStatusException.class,
                () -> controller.saveDataSynchronous(body(JSON), AUTHORIZATION));

        assertCounters(1, 1, 0);
    }
}
