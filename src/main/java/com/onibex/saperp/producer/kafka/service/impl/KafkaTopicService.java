/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Producer.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.saperp.producer.kafka.service.impl;


import com.onibex.saperp.producer.kafka.config.KafkaPropertiesConfig;
import com.onibex.saperp.producer.kafka.config.KafkaTopicFactory;
import com.onibex.saperp.producer.kafka.service.IKafkaTopicService;
import com.onibex.saperp.producer.kafka.state.State;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.CreateTopicsResult;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.KafkaFuture;
import org.apache.kafka.common.config.TopicConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ExecutionException;

@Service
public class KafkaTopicService implements IKafkaTopicService {

    Logger log = LoggerFactory.getLogger(KafkaTopicService.class);

    private KafkaPropertiesConfig kafkaProperties;
    private KafkaTopicFactory kafkaTopicFactory;
    private State state;

    @Autowired
    public KafkaTopicService(KafkaPropertiesConfig kafkaProperties, KafkaTopicFactory kafkaTopicFactory,State state) {
        this.kafkaProperties=kafkaProperties;
        this.kafkaTopicFactory=kafkaTopicFactory;
        this.state = state;
    }

    @Override
    public void createTopic(String topicName) {
        log.debug("-->Start to create topic={}", topicName);
        CreateTopicsResult result = kafkaTopicFactory.kafkaAdmin()
                .createTopics(Collections.singleton(topicProvider(topicName)));
        KafkaFuture<Void> future = result.values().get(topicName);
        try  {
            /**
             * Wait for the application to get the result if this is not used there will be a bug where the message create
             * the topic with defaults config and we want to control the topic config
             */
            future.get();
        } catch (InterruptedException | ExecutionException e) {
            log.debug(e.getMessage());
        }
    }

    public NewTopic topicProvider(String topicName){
        int partitions = kafkaProperties.getTopicpartitions();
        short replicationFactor = kafkaProperties.getTopicreplicas();
        Map<String, String> newTopicConfig = new HashMap<>();
        newTopicConfig.put(TopicConfig.MAX_MESSAGE_BYTES_CONFIG,kafkaProperties.getTopicmessagesize());
        newTopicConfig.put(TopicConfig.RETENTION_MS_CONFIG,kafkaProperties.getRetentiontime());
        newTopicConfig.put(TopicConfig.COMPRESSION_TYPE_CONFIG, kafkaProperties.getCompression());
        newTopicConfig.put(TopicConfig.CLEANUP_POLICY_CONFIG, kafkaProperties.getCleanuppolicy());
        return new NewTopic(topicName, partitions, replicationFactor).configs(newTopicConfig);
    }


}
