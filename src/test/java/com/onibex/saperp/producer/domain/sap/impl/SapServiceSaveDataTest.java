/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Producer.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.saperp.producer.domain.sap.impl;

import com.onibex.saperp.producer.domain.sap.config.SapServiceProperties;
import com.onibex.saperp.producer.domain.utils.JsonUtils;
import com.onibex.saperp.producer.kafka.service.IKafkaProducerService;
import com.onibex.saperp.producer.kafka.service.impl.KafkaTopicService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * saveData tells the endpoint whether the message was queued or went to the error topic,
 * so the endpoint can count the error.
 */
class SapServiceSaveDataTest {

    private IKafkaProducerService kafkaProducerService;
    private SapService service;

    @BeforeEach
    void setUp() {
        kafkaProducerService = mock(IKafkaProducerService.class);
        SapServiceProperties properties = mock(SapServiceProperties.class);
        when(properties.getClient()).thenReturn("client");
        when(properties.getEnvironment()).thenReturn("dev");
        when(properties.getPostfix()).thenReturn("INBOUND");
        service = new SapService(kafkaProducerService, properties, mock(KafkaTopicService.class), new JsonUtils());
    }

    @Test
    void validJson_isQueuedOnTheWorkspaceTopic_andReturnsTrue() {
        assertTrue(service.saveData("{\"a\":1}"));

        verify(kafkaProducerService).sendMessageAsync("client_dev_INBOUND", "{\"a\":1}");
        verify(kafkaProducerService, never()).sendMessage(anyString(), anyString());
    }

    @Test
    void malformedJson_goesToTheErrorTopic_andReturnsFalse() {
        assertFalse(service.saveData("{not json"));

        verify(kafkaProducerService).sendMessage("client_dev_INBOUND_ERRORS", "{not json");
        verify(kafkaProducerService, never()).sendMessageAsync(anyString(), anyString());
    }
}
