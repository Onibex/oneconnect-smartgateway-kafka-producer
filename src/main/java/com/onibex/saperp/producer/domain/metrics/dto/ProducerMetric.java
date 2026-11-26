/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Producer.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.saperp.producer.domain.metrics.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.Date;

public class ProducerMetric {

    private String workspaceId;
    private String createdDate;
    private Long apisAvgLatency;
    private Long requests;
    private Long processedData;
    private Long apiErrorRate;
    private Date lastUpdateTs;

    public String getWorkspaceId() {
        return workspaceId;
    }

    public void setWorkspaceId(String workspaceId) {
        this.workspaceId = workspaceId;
    }

    public String getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(String createdDate) {
        this.createdDate = createdDate;
    }

    public Long getApisAvgLatency() {
        return apisAvgLatency;
    }

    public void setApisAvgLatency(Long apisAvgLatency) {
        this.apisAvgLatency = apisAvgLatency;
    }

    public Long getRequests() {
        return requests;
    }

    public void setRequests(Long requests) {
        this.requests = requests;
    }

    public Long getProcessedData() {
        return processedData;
    }

    public void setProcessedData(Long processedData) {
        this.processedData = processedData;
    }

    public Long getApiErrorRate() {
        return apiErrorRate;
    }

    public void setApiErrorRate(Long apiErrorRate) {
        this.apiErrorRate = apiErrorRate;
    }

    public Date getLastUpdateTs() {
        return lastUpdateTs;
    }

    public void setLastUpdateTs(Date lastUpdateTs) {
        this.lastUpdateTs = lastUpdateTs;
    }
}
