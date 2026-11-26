/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Producer.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.saperp.producer.appenderconfig.model;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.onibex.saperp.producer.appenderconfig.model.LogsInstantDto;


public class LogsProducerDto {

    @JsonProperty("oneconnect_workspace_id")
    @JsonAlias("oneconnect_workspace_id")
    private String oneConnectWorkspaceId;
    @JsonProperty("instant")
    @JsonAlias("instant")
    private LogsInstantDto instant;
    @JsonProperty("thread")
    @JsonAlias("thread")
    private String thread;
    @JsonProperty("level")
    @JsonAlias("level")
    private String level;
    @JsonProperty("loggerName")
    @JsonAlias("loggerName")
    private String loggerName;
    @JsonProperty("message")
    @JsonAlias("message")
    private String message;
    @JsonProperty("timeStampProducer")
    @JsonAlias("timeStampProducer")
    private String timeStampProducer;
    @JsonProperty("endOfBatch")
    @JsonAlias("endOfBatch")
    private boolean endOfBatch;
    @JsonProperty("loggerFqcn")
    @JsonAlias("loggerFqcn")
    private String loggerFqcn;
    @JsonProperty("threadId")
    @JsonAlias("threadId")
    private long threadId;
    @JsonProperty("threadPriority")
    @JsonAlias("threadPriority")
    private int threadPriority;


    public String getOneConnectWorkspaceId() {
        return oneConnectWorkspaceId;
    }

    public void setOneConnectWorkspaceId(String oneConnectWorkspaceId) {
        this.oneConnectWorkspaceId = oneConnectWorkspaceId;
    }

    public LogsInstantDto getInstant() {
        return instant;
    }

    public void setInstant(LogsInstantDto instant) {
        this.instant = instant;
    }

    public String getThread() {
        return thread;
    }

    public void setThread(String thread) {
        this.thread = thread;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public String getLoggerName() {
        return loggerName;
    }

    public void setLoggerName(String loggerName) {
        this.loggerName = loggerName;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getTimeStampProducer() {
        return timeStampProducer;
    }

    public void setTimeStampProducer(String timeStampProducer) {
        this.timeStampProducer = timeStampProducer;
    }

    public boolean isEndOfBatch() {
        return endOfBatch;
    }

    public void setEndOfBatch(boolean endOfBatch) {
        this.endOfBatch = endOfBatch;
    }

    public String getLoggerFqcn() {
        return loggerFqcn;
    }

    public void setLoggerFqcn(String loggerFqcn) {
        this.loggerFqcn = loggerFqcn;
    }

    public long getThreadId() {
        return threadId;
    }

    public void setThreadId(long threadId) {
        this.threadId = threadId;
    }

    public int getThreadPriority() {
        return threadPriority;
    }

    public void setThreadPriority(int threadPriority) {
        this.threadPriority = threadPriority;
    }
}
