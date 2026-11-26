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
import org.apache.kafka.clients.admin.Admin;
import org.apache.kafka.clients.admin.AdminClientConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Properties;

@Configuration
public class KafkaTopicFactory {

    private final KafkaPropertiesConfig kafkaProperties;
    private DeploymentEnum deploymentEnum;

    @Autowired
    public KafkaTopicFactory(KafkaPropertiesConfig kafkaProperties) {
        this.kafkaProperties = kafkaProperties;
    }

    @Bean
    public Admin kafkaAdmin() {
        final Properties properties = new Properties();
        generateProperties(properties);
        final Admin admin = Admin.create(properties);
        return admin;
    }

    private void generateProperties(Properties properties){
        properties.setProperty(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG, kafkaProperties.getBootstrapaddress());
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
        }    }

    private void cloudProperties(Properties properties){
        properties.setProperty("security.protocol", "SASL_SSL");
        properties.setProperty("sasl.jaas.config", "org.apache.kafka.common.security.plain.PlainLoginModule required username='"+kafkaProperties.getSasluser()+"' "+"password='"+kafkaProperties.getSaslpassword()+"';");
        properties.setProperty("sasl.mechanism", kafkaProperties.getSaslmechanism());
        properties.setProperty("client.dns.lookup", kafkaProperties.getClientdnslookup());
    }

}


