/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Producer.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.saperp.producer.kafka.service.impl;

import com.onibex.saperp.producer.app.rest.controller.actuator.MetricsHelper;
import com.onibex.saperp.producer.domain.metrics.dto.ProducerMetric;
import com.onibex.saperp.producer.kafka.config.KafkaProducerConfig;
import org.apache.kafka.clients.producer.Callback;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.apache.kafka.common.errors.TimeoutException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.slf4j.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * When Kafka rejects a message sent asynchronously, the callback counts an error without adding
 * a request (the endpoint already counted it). The log stays as it was.
 */
class KafkaProducerServiceAsyncCallbackTest {

    private static final String TOPIC = "client_dev_INBOUND";
    private static final String FAILURE = "Expiring 1 record(s) for " + TOPIC + "-0";

    private KafkaProducer<String, String> producer;
    private KafkaProducerService service;
    private Logger log;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        MetricsHelper.resetMetrics();
        producer = mock(KafkaProducer.class);
        KafkaProducerConfig config = mock(KafkaProducerConfig.class);
        when(config.producer()).thenReturn(producer);
        service = new KafkaProducerService(config);
        log = mock(Logger.class);
        service.log = log;
    }

    @AfterEach
    void tearDown() {
        MetricsHelper.resetMetrics();
    }

    @SuppressWarnings("unchecked")
    private Callback capturedCallback() {
        ArgumentCaptor<Callback> callback = ArgumentCaptor.forClass(Callback.class);
        verify(producer).send(any(ProducerRecord.class), callback.capture());
        return callback.getValue();
    }

    private static void assertCounters(long requests, long errors, long bytes) {
        ProducerMetric metric = MetricsHelper.calculateMetric(new ProducerMetric());
        assertEquals(requests, metric.getRequests().longValue(), "requests");
        assertEquals(errors, metric.getApiErrorRate().longValue(), "errors");
        assertEquals(bytes, metric.getProcessedData().longValue(), "processed bytes");
    }

    @Test
    void failedSend_countsOneErrorWithoutARequest() {
        service.sendMessageAsync(TOPIC, "{\"a\":1}");

        capturedCallback().onCompletion(null, new TimeoutException(FAILURE));

        assertCounters(0, 1, 0);
        verify(log).info(FAILURE);
    }

    @Test
    void failedSendWithKey_countsOneErrorWithoutARequest() {
        service.sendMessageAsync(TOPIC, "key", "{\"a\":1}");

        capturedCallback().onCompletion(null, new TimeoutException(FAILURE));

        assertCounters(0, 1, 0);
        verify(log).info(FAILURE);
    }

    @Test
    void successfulSend_countsNothing() {
        service.sendMessageAsync(TOPIC, "{\"a\":1}");

        capturedCallback().onCompletion(mock(RecordMetadata.class), null);

        assertCounters(0, 0, 0);
        verify(log, never()).info(anyString());
    }
}
