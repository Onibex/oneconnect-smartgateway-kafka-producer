/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Producer.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.saperp.producer.appenderconfig;

import com.onibex.saperp.producer.appenderconfig.model.LogsInstantDto;
import com.onibex.saperp.producer.appenderconfig.model.LogsProducerDto;
import org.apache.logging.log4j.core.Layout;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.appender.AbstractAppender;
import org.apache.logging.log4j.core.config.plugins.Plugin;
import org.apache.logging.log4j.core.config.plugins.PluginAttribute;
import org.apache.logging.log4j.core.config.plugins.PluginElement;
import org.apache.logging.log4j.core.config.plugins.PluginFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.apache.logging.log4j.core.Filter;

@Plugin(name = "BatchHttpAppender", category = "Core", elementType = AbstractAppender.ELEMENT_TYPE, printObject = true)
public class BatchHttpAppender extends AbstractAppender {

    private Map<String, LogsProducerDto> logBatchMap = new HashMap<>();
    private Integer timeBatch;
    private long timeWait;
    private static final int BATCH_SIZE = 1;
    private long CURRENT_TIME = System.currentTimeMillis();
    private SimpleDateFormat format = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");
    private Filter filter;
    private String urlLogs;
    private String oneConnectWordkspaceId;
    private ScheduledExecutorService scheduler;
    private String softSecurityToken;
    private String flagLogs;
    private String flagCompare = "ENABLE";

    protected BatchHttpAppender(String name, Layout<? extends Serializable> layout, Filter filter) {
        super(name, filter, layout, false);
        this.filter = filter;
        this.scheduler = Executors.newScheduledThreadPool(1);

        // Start the scheduled task
        initScheduledTask();
    }

    private void initScheduledTask() {
        try {
            InputStream input = getClass().getClassLoader().getResourceAsStream("application.properties");
            Properties prop = new Properties();
            prop.load(input);

            this.urlLogs = prop.getProperty("oneconnect.logs.url.producer");
            this.oneConnectWordkspaceId = prop.getProperty("oneconnect.workspace.id");
            this.softSecurityToken = prop.getProperty("oneconnect.softsecuritytoken");
            this.flagLogs = prop.getProperty("oneconnect.flag.logs");
            this.timeBatch = Integer.parseInt(prop.getProperty("time.batch"));

            String urlLogsEnv = System.getenv("ONECONNECT_LOGS_URL_PRODUCER");
            String oneConnectWorkspaceIdEnv = System.getenv("ONECONNECT_WORKSPACE_ID");
            String softSecurityTokenEnv = System.getenv("ONECONNECT_SOFTSECURITYTOKEN");
            String flagLogsEnv = System.getenv("ONECONNECT_FLAG_LOGS");
            String timeBatchEnv = System.getenv("TIME_BATCH");
            if(urlLogsEnv!= null && !urlLogsEnv.isEmpty() ){
                this.urlLogs = urlLogsEnv;
            }
            if(oneConnectWorkspaceIdEnv != null && !oneConnectWorkspaceIdEnv.isEmpty()){
                this.oneConnectWordkspaceId = oneConnectWorkspaceIdEnv;
            }
            if(softSecurityTokenEnv != null && !softSecurityTokenEnv.isEmpty()){
                this.softSecurityToken = softSecurityTokenEnv;
            }
            if(flagLogsEnv != null && !flagLogsEnv.isEmpty()){
                this.flagLogs = flagLogsEnv;
            }
            if(timeBatchEnv != null && !timeBatchEnv.isEmpty()){
                try{
                    Integer timeEnv = Integer.parseInt(timeBatchEnv);
                    this.timeBatch = timeEnv;
                }catch(Exception e){
                }
            }


            // Calculate time to wait until the next multiple of timeBatch
            long tiempoActual = System.currentTimeMillis();
            timeWait = timeBatch * 1000 - (tiempoActual % (timeBatch * 1000));
            scheduler.scheduleAtFixedRate(this::sendBatch, timeWait, timeBatch * 1000, TimeUnit.MILLISECONDS);

        } catch (IOException | NumberFormatException e) {
            e.printStackTrace();
            System.out.println("Error to load properties o change time.batch: " + e.getMessage());
        }
    }

    @PluginFactory
    public static BatchHttpAppender createAppender(
            @PluginAttribute("name") String name,
            @PluginElement("Layout") Layout<? extends Serializable> layout,
            @PluginElement("filter") Filter filter) {
        return new BatchHttpAppender(name, layout, filter);
    }

    @Override
    public void append(LogEvent event) {
        String messageKey = event.getMessage().getFormattedMessage();

        if (filter != null && filter.filter(event) == Filter.Result.DENY) {
            return;
        }

        if (logBatchMap.get(messageKey) == null) {
            LogsInstantDto instantDto = new LogsInstantDto();
            instantDto.setEpochSecond(event.getInstant().getEpochSecond());
            instantDto.setNanoOfSecond(event.getInstant().getNanoOfSecond());

            LogsProducerDto dto = new LogsProducerDto();
            dto.setInstant(instantDto);
            dto.setOneConnectWorkspaceId(oneConnectWordkspaceId);
            dto.setLevel(event.getLevel().name());
            dto.setTimeStampProducer(format.format(new java.util.Date()));
            dto.setEndOfBatch(event.isEndOfBatch());
            dto.setMessage(event.getMessage().getFormattedMessage());
            dto.setThread(event.getThreadName());
            dto.setLoggerFqcn(event.getLoggerFqcn());
            dto.setThreadPriority(event.getThreadPriority());
            dto.setLoggerName(event.getLoggerName());
            dto.setThreadId(event.getThreadId());
            logBatchMap.put(messageKey, dto);
        }
    }

    private void sendBatch() {
        try {
            Map<String, LogsProducerDto> mapClone = new HashMap<>(logBatchMap);
            logBatchMap.clear();

            List<LogsProducerDto> sendLogs = mapClone.values().stream().toList();
            mapClone.keySet().stream().forEach(System.out::println);
            if(flagLogs.equals(flagCompare)){
                RestTemplate restTemplate = new RestTemplate();
                HttpHeaders headers = new HttpHeaders();
                headers.setBearerAuth(this.softSecurityToken);
                HttpEntity<List<LogsProducerDto>> body = new HttpEntity<>(sendLogs, headers);
                restTemplate.postForEntity(urlLogs, body, Void.class);
            }

        } catch (Exception e) {
            System.out.println("ERROR sending logs: " + e.getMessage());
        }
    }
}