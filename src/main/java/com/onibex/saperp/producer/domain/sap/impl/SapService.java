/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Producer.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.saperp.producer.domain.sap.impl;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.stream.MalformedJsonException;
import com.onibex.saperp.producer.domain.sap.ISapservice;
import com.onibex.saperp.producer.domain.sap.config.SapServiceProperties;
import com.onibex.saperp.producer.domain.utils.JsonUtils;
import com.onibex.saperp.producer.kafka.service.IKafkaProducerService;
import com.onibex.saperp.producer.kafka.service.impl.KafkaTopicService;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

@Service
public class SapService implements ISapservice {
    Logger log = LoggerFactory.getLogger(SapService.class);

    private final IKafkaProducerService kafkaProducerService;
    private final SapServiceProperties properties;
    private final KafkaTopicService kafkaTopicService;
    private final JsonUtils jsonUtils;

    @Autowired
    SapService(IKafkaProducerService kafkaProducerService, SapServiceProperties properties,
               KafkaTopicService kafkaTopicService,JsonUtils jsonUtils){
        this.kafkaProducerService=kafkaProducerService;
        this.properties=properties;
        this.kafkaTopicService=kafkaTopicService;
        this.jsonUtils=jsonUtils;
    }

    @Override
    public boolean saveData(String data){
        String topicName=topicNameProvider();
        kafkaTopicService.createTopic(topicName);
        log.debug("-->Sending record");
        try {
            kafkaProducerService.sendMessageAsync(topicName,this.jsonUtils.convertStringToJson(data).toString());
            return true;
        } catch (MalformedJsonException e) {
            log.error("-->MalformedJsonException ={}",e.getMessage());
            this.saveErrorData(data);
            return false;
        }
    }

    @Override
    public String saveDataSynchronous(String data){
        String topicName=topicNameProvider();
        kafkaTopicService.createTopic(topicName);
        log.debug("-->Sending record");
        return processSynchronousMessage(topicName,data);
    }

    public void saveErrorData(String failedData){
        String topicName=topicNameError();
        kafkaTopicService.createTopic(topicName);
        log.debug("-->Sending record");
        kafkaProducerService.sendMessage(topicName,failedData);
    }

    public String processSynchronousMessage(String topicName, String data){
        String offset = null;
        try {
            JsonObject message = this.jsonUtils.convertStringToJson(data);
            Future<RecordMetadata> record = kafkaProducerService.sendMessage(topicName,data.toString());
            Gson gson = new Gson();
            offset = gson.toJson(record.get());
        } catch (InterruptedException e) {
            log.error("-->InterruptedException ={}",e.getMessage());
        } catch (ExecutionException e) {
            log.error("-->ExecutionException ={}",e.getMessage());
        } catch (MalformedJsonException e) {
            log.error("-->MalformedJsonException ={}",e.getMessage());
            this.saveErrorData(data);
        }
        return offset;
    }

    public String topicNameProvider(){
        return properties.getClient()+"_"+properties.getEnvironment()+"_"+properties.getPostfix();
    }

    public String topicNameError(){
        return properties.getClient()+"_"+properties.getEnvironment()+"_INBOUND"+"_ERRORS";
    }

    @EventListener(ApplicationReadyEvent.class)
    public void createInitialTopic() {
        String topicName=topicNameProvider();
        kafkaTopicService.createTopic(topicName);
    }
}
