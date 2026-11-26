/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Producer.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.saperp.producer.kafka.config;

import com.onibex.saperp.producer.kafka.config.enums.DeploymentEnum;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Properties;

@Configuration
public class KafkaProducerConfig {

    private KafkaPropertiesConfig kafkaProperties;
    private DeploymentEnum deploymentEnum;

    @Autowired
    KafkaProducerConfig(KafkaPropertiesConfig kafkaProperties){
        this.kafkaProperties=kafkaProperties;
    }

    @Bean
    public KafkaProducer<String, String> producer(){
        Properties properties = new Properties();
        generateProperties(properties);
        KafkaProducer<String, String> producer = new KafkaProducer<>(properties);
        return producer;
    }

    private void generateProperties(Properties properties){
        properties.setProperty(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, kafkaProperties.getBootstrapaddress());
        properties.setProperty(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        properties.setProperty(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        properties.setProperty(ProducerConfig.MAX_REQUEST_SIZE_CONFIG, kafkaProperties.getMaxrequestsize());
        properties.setProperty(ProducerConfig.CLIENT_ID_CONFIG,kafkaProperties.getClientid());
        if(kafkaProperties.getDeploymenttype().equalsIgnoreCase(deploymentEnum.ONPREMISE.name())){
            onPremiseProperties(properties);
        }
        else if(kafkaProperties.getDeploymenttype().equalsIgnoreCase(deploymentEnum.CLOUD.name())){
            cloudProperties(properties);
        }
    }

    private void onPremiseProperties(Properties properties){
        if(kafkaProperties.getSecurityprotocol().equalsIgnoreCase("NO_SECURITY")){
            return;
        }else{
            properties.setProperty("security.protocol", kafkaProperties.getSecurityprotocol());
            properties.setProperty("sasl.jaas.config", "org.apache.kafka.common.security.plain.PlainLoginModule required username='"+kafkaProperties.getSasluser()+"' "+"password='"+kafkaProperties.getSaslpassword()+"';");
            properties.setProperty("sasl.mechanism", kafkaProperties.getSaslmechanism());
            properties.setProperty("client.dns.lookup", kafkaProperties.getClientdnslookup());
        }
    }

    private void cloudProperties(Properties properties){
        properties.setProperty("security.protocol", "SASL_SSL");
        properties.setProperty("sasl.jaas.config", "org.apache.kafka.common.security.plain.PlainLoginModule required username='"+kafkaProperties.getSasluser()+"' "+"password='"+kafkaProperties.getSaslpassword()+"';");
        properties.setProperty("sasl.mechanism", kafkaProperties.getSaslmechanism());
        properties.setProperty("client.dns.lookup", kafkaProperties.getClientdnslookup());
    }

}
