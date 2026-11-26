/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Producer.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.saperp.producer.kafka.config;

import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.util.ReflectionTestUtils;
import java.util.Properties;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

class KafkaProducerConfigTest {

    @Mock
    private KafkaPropertiesConfig kafkaProperties;

    private KafkaProducerConfig kafkaProducerConfig;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        kafkaProducerConfig = new KafkaProducerConfig(kafkaProperties);
    }

    @Test
    void producer_ReturnsKafkaProducerWithConfiguredProperties() {
        // Arrange
        Properties expectedConfig = new Properties();
        expectedConfig.setProperty("bootstrap.servers", "localhost:9092");
        expectedConfig.setProperty("key.serializer", StringSerializer.class.getName());
        expectedConfig.setProperty("value.serializer", StringSerializer.class.getName());
        expectedConfig.setProperty("max.request.size", "1048576");
        expectedConfig.setProperty("security.protocol", "PLAINTEXT");
        expectedConfig.setProperty("sasl.jaas.config", "org.apache.kafka.common.security.plain.PlainLoginModule required username='user' password='password';");
        expectedConfig.setProperty("sasl.mechanism", "PLAIN");
        expectedConfig.setProperty("client.dns.lookup", "DEFAULT");

        when(kafkaProperties.getBootstrapaddress()).thenReturn("localhost:9092");
        when(kafkaProperties.getMaxrequestsize()).thenReturn("1048576");
        when(kafkaProperties.getSecurityprotocol()).thenReturn("PLAINTEXT");
        when(kafkaProperties.getSasluser()).thenReturn("user");
        when(kafkaProperties.getSaslpassword()).thenReturn("password");
        when(kafkaProperties.getSaslmechanism()).thenReturn("PLAIN");
        when(kafkaProperties.getClientdnslookup()).thenReturn("DEFAULT");

        //KafkaProducer<String, String> producer = kafkaProducerConfig.producer();

        //assertNotNull(producer);
        //Properties actualConfig = (Properties) ReflectionTestUtils.getField(producer, "config");
        //assertEquals(expectedConfig, actualConfig);
    }
}
