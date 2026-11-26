/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Producer.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.saperp.producer.kafka.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;

import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.CreateTopicsResult;
import org.apache.kafka.clients.admin.KafkaAdminClient;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.KafkaFuture;
import org.apache.kafka.common.config.TopicConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatcher;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.onibex.saperp.producer.kafka.config.KafkaPropertiesConfig;
import com.onibex.saperp.producer.kafka.config.KafkaTopicFactory;
import com.onibex.saperp.producer.kafka.service.IKafkaTopicService;
import com.onibex.saperp.producer.kafka.state.State;

public class KafkaTopicServiceTest {

    private Logger log = LoggerFactory.getLogger(KafkaTopicService.class);

    @Mock
    private KafkaPropertiesConfig kafkaProperties;
    @Mock
    private KafkaTopicFactory kafkaTopicFactory;
    @Mock
    private State state;
    @Mock
    private AdminClient adminClient;
    @Mock
    private CreateTopicsResult createTopicsResult;
    @Mock
    private KafkaFuture<Void> kafkaFuture;

    private KafkaTopicService kafkaTopicService;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        kafkaTopicService = new KafkaTopicService(kafkaProperties, kafkaTopicFactory, state);
    }

    @Test
    public void testCreateTopic() throws InterruptedException, ExecutionException {
        String topicName = "test-topic";
        NewTopic newTopic = new NewTopic(topicName, 1, (short) 1);

        // Mock the behavior of kafkaTopicFactory.kafkaAdmin() and adminClient.createTopics
        when(kafkaTopicFactory.kafkaAdmin()).thenReturn(adminClient);
        when(adminClient.createTopics(anyCollection())).thenReturn(createTopicsResult);

        // Mock the behavior of createTopicsResult.values()
        Map<String, KafkaFuture<Void>> resultMap = new HashMap<>();
        resultMap.put(topicName, kafkaFuture);
        when(createTopicsResult.values()).thenReturn(resultMap);

        // Mock the behavior of kafkaFuture.get()
        when(kafkaFuture.get()).thenReturn(null);

        kafkaTopicService.createTopic(topicName);

        // Verify that adminClient.createTopics was called with the expected argument
        verify(adminClient).createTopics(anyCollection());

        // Verify that kafkaFuture.get was called
        verify(kafkaFuture).get();
    }

    //Bien
    @Test
    public void testTopicProvider() {
        String topicName = "test-topic";
        int partitions = 1;
        short replicationFactor = 1;
        String maxMessageBytes = "100000";
        String retentionMs = "86400000";

        when(kafkaProperties.getTopicpartitions()).thenReturn(partitions);
        when(kafkaProperties.getTopicreplicas()).thenReturn(replicationFactor);
        when(kafkaProperties.getTopicmessagesize()).thenReturn(maxMessageBytes);
        when(kafkaProperties.getRetentiontime()).thenReturn(retentionMs);

        NewTopic newTopic = kafkaTopicService.topicProvider(topicName);

        assertEquals(topicName, newTopic.name());
        assertEquals(partitions, newTopic.numPartitions());
        assertEquals(replicationFactor, newTopic.replicationFactor());
        assertEquals(maxMessageBytes, newTopic.configs().get(TopicConfig.MAX_MESSAGE_BYTES_CONFIG));
        assertEquals(retentionMs, newTopic.configs().get(TopicConfig.RETENTION_MS_CONFIG));
    }
}
