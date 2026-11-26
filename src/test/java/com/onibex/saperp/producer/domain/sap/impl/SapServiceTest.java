/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Producer.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.saperp.producer.domain.sap.impl;
import static org.junit.jupiter.api.Assertions.*;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.stream.MalformedJsonException;
import com.onibex.saperp.producer.domain.sap.config.SapServiceProperties;
import com.onibex.saperp.producer.domain.utils.JsonUtils;
import com.onibex.saperp.producer.kafka.service.IKafkaProducerService;
import com.onibex.saperp.producer.kafka.service.impl.KafkaTopicService;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import static org.mockito.Mockito.*;

/**
@ExtendWith(MockitoExtension.class)
public class SapServiceTest{
    @InjectMocks
    private SapService sapService;
    @Mock
    private KafkaTopicService kafkaTopicService;
    @Mock
    private IKafkaProducerService kafkaProducerService;
    @Mock
    private SapServiceProperties properties;
    @Mock
    private JsonUtils jsonUtils;
    @Test
    public void saveData_withJsonCorrect_correctSave() throws MalformedJsonException {
        String data = "[" +
                "  { TEST" +
                "  }" +
                "]";
        when(properties.getClient()).thenReturn("testClient");
        when(properties.getEnvironment()).thenReturn("testEnviroment");
        when(properties.getPostfix()).thenReturn("testPostFix");
        String topicName= "testClient_testEnviroment_testPostFix";

        doNothing().when(kafkaTopicService).createTopic(topicName);

        JsonObject jsonObject = new JsonObject();
        when(jsonUtils.convertStringToJson(anyString())).thenReturn(jsonObject);

        when(kafkaProducerService.sendMessage(anyString(),anyString())).thenReturn(null);
        sapService.saveData(data);
        verify(properties).getClient();
        verify(properties).getEnvironment();
        verify(properties).getPostfix();
        verify(kafkaTopicService).createTopic(topicName);
        verify(jsonUtils).convertStringToJson(anyString());
        verify(kafkaProducerService).sendMessage(anyString(),anyString());
        }
    @Test
    public void saveData_withJson_badSave() throws MalformedJsonException {
        String data = "invalidJson";

        when(properties.getClient()).thenReturn("testClient");
        when(properties.getEnvironment()).thenReturn("testEnviroment");
        when(properties.getPostfix()).thenReturn("testPostFix");
        String topicName= "testClient_testEnviroment_testPostFix";
        String topicNameError= "testClient_testEnviroment_INBOUND_ERRORS";
        doNothing().when(kafkaTopicService).createTopic(anyString());
        when(jsonUtils.convertStringToJson(anyString())).thenThrow(new MalformedJsonException("Malformed JSON"));

        when(sapService.topicNameProvider()).thenReturn(topicName);
        when(sapService.topicNameError()).thenReturn(topicNameError);

        sapService.saveData(data);

        verify(properties,times(4)).getClient();
        verify(properties,times(3)).getEnvironment();
        verify(properties).getPostfix();
        verify(kafkaTopicService, times(2)).createTopic(anyString());
        verify(jsonUtils).convertStringToJson(anyString());
    }
    @Test
    public void processSynchronousMessage_Test() throws MalformedJsonException, ExecutionException, InterruptedException {
        String topicName = "testClient_testEnviroment_testPostFix";
        String data = "Prueba";

        JsonObject jsonMessage = new JsonObject();
        jsonMessage.addProperty("data", data);
        when(jsonUtils.convertStringToJson(data)).thenReturn(jsonMessage);

        Future<RecordMetadata> mockFuture = mock(Future.class);
        when(mockFuture.get()).thenReturn(null);
        when(kafkaProducerService.sendMessage(topicName, data)).thenReturn(mockFuture);

        String offset = sapService.processSynchronousMessage(topicName, data);

        verify(jsonUtils).convertStringToJson(data);
        verify(kafkaProducerService).sendMessage(topicName, data);
    }
    @Test
    public void processSynchronousMessage_tryCatch_test() throws MalformedJsonException, ExecutionException, InterruptedException {
        String topicName = "testClient_testEnviroment_testPostFix";
        String data = "Prueba";

        JsonObject jsonMessage = new JsonObject();
        jsonMessage.addProperty("data", data);
        when(jsonUtils.convertStringToJson(data)).thenReturn(jsonMessage);

        Future<RecordMetadata> mockFuture = mock(Future.class);
        when(mockFuture.get()).thenReturn(null);
        when(kafkaProducerService.sendMessage(topicName, data)).thenReturn(mockFuture);

        String result = sapService.processSynchronousMessage(topicName, data);

        verify(jsonUtils).convertStringToJson(data);
        verify(kafkaProducerService).sendMessage(topicName, data);
    }
    @Test
    public void saveDataSynchronous_test() throws ExecutionException, InterruptedException {
        when(properties.getClient()).thenReturn("testClient");
        when(properties.getEnvironment()).thenReturn("testEnviroment");
        when(properties.getPostfix()).thenReturn("testPostFix");

        String topicName= "testClient_testEnviroment_testPostFix";
        doNothing().when(kafkaTopicService).createTopic(topicName);

        String data = "{\"key\": \"value\"}";
        JsonObject jsonData = new Gson().fromJson(data, JsonObject.class);
        String jsonDataString = jsonData.toString();

        Future<RecordMetadata> futureRecord = mock(Future.class);
        RecordMetadata recordMetadata = mock(RecordMetadata.class);
        when(futureRecord.get()).thenReturn(recordMetadata);
        when(kafkaProducerService.sendMessage(anyString(), anyString())).thenReturn(futureRecord);

        String offset = sapService.saveDataSynchronous(data);

        verify(properties).getClient();
        verify(properties).getEnvironment();
        verify(properties).getPostfix();
        verify(kafkaTopicService).createTopic(topicName);
        verify(kafkaProducerService).sendMessage(anyString(), anyString());
        verify(futureRecord).get();
    }
    @Test
    public void saveErrorData_test(){
        when(properties.getClient()).thenReturn("testClient");
        when(properties.getEnvironment()).thenReturn("testEnvironment");


        String topicNameError = "testClient_testEnvironment_INBOUND_ERRORS";
        doNothing().when(kafkaTopicService).createTopic(topicNameError);

        String failedData = "failedData";
        sapService.saveErrorData(failedData);

        verify(properties).getClient();
        verify(properties).getEnvironment();
        verify(kafkaTopicService).createTopic(topicNameError);
        verify(kafkaProducerService).sendMessage(topicNameError, failedData);
    }
    @Test
    public void createInitialTopic_test() {

        sapService.createInitialTopic();
        verify(kafkaTopicService).createTopic(anyString());
    }
    @Test
    public void topicNameProvider_Test() {
        String client = "testClient";
        String environment = "testEnvironment";
        String postfix = "testPostfix";

        when(properties.getClient()).thenReturn(client);
        when(properties.getEnvironment()).thenReturn(environment);
        when(properties.getPostfix()).thenReturn(postfix);

        String topicName = sapService.topicNameProvider();

        String expectedTopicName = client + "_" + environment + "_" + postfix;
        assertEquals(expectedTopicName, topicName);
    }
}


*/