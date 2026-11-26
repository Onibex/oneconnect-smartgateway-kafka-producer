/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Producer.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.saperp.producer.kafka.service.impl;

import com.onibex.saperp.producer.kafka.config.KafkaProducerConfig;
import com.onibex.saperp.producer.kafka.service.impl.KafkaProducerService;
import org.apache.kafka.clients.producer.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;


import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class KafkaProducerServiceTest {

    private KafkaProducerService kafkaProducerService;

    @Mock
    private KafkaProducerConfig kafkaProducerConfig;
    @Mock
    private KafkaProducer<String, String> producerMock;

    @Mock
    private Producer<String, String> producerMock2;

    @Mock
    private Future<RecordMetadata> futureMock;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        kafkaProducerService = new KafkaProducerService(kafkaProducerConfig);
    }

    @Test
    public void testSendMessageWithKey() throws Exception {
        String topicName = "test-topic";
        String key = "test-key";
        String value = "test-value";

        ProducerRecord<String, String> expectedRecord = new ProducerRecord<>(topicName, key, value);

        when(producerMock.send(any(ProducerRecord.class))).thenReturn(futureMock);
        when(kafkaProducerConfig.producer()).thenReturn(producerMock);

        Future<RecordMetadata> result = kafkaProducerService.sendMessage(topicName, key, value);

        assertEquals(futureMock, result);
        verify(producerMock).send(expectedRecord);
    }

    //BIEN
    @Test
    public void testSendMessageWithoutKey() throws Exception {
        String topicName = "test-topic";
        String value = "test-value";

        ProducerRecord<String, String> expectedRecord = new ProducerRecord<>(topicName, value);

        when(producerMock.send(any(ProducerRecord.class))).thenReturn(futureMock);
        when(kafkaProducerConfig.producer()).thenReturn(producerMock);

        Future<RecordMetadata> result = kafkaProducerService.sendMessage(topicName, value);

        assertEquals(futureMock, result);
        verify(producerMock).send(expectedRecord);
    }
}
