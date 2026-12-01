/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Producer.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.saperp.producer.app.rest.controller.actuator;

import com.onibex.saperp.producer.domain.metrics.dto.ProducerMetric;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class MetricsHelper {
    private static Logger log = LoggerFactory.getLogger(MetricsHelper.class);
    private static volatile long requests = 0;
    private static volatile long errorCounter = 0;
    private static volatile long apiLatencyAccumulator = 0;
    private static volatile long apiAvgLatency = 0;
    private static volatile long processedData = 0;

//    public static MetricsHelper metricsHelper = new MetricsHelper();

    public static synchronized void updateMetric(long apiLatency, long error, long processedData){
        log.debug("updateMetric start: requests={} apiLatencyAccumulator={} apiAvgLatency={}",requests, apiLatencyAccumulator, apiAvgLatency);

        errorCounter+=error;
        MetricsHelper.processedData +=processedData;
        MetricsHelper.apiLatencyAccumulator+=apiLatency;
        //cambio... no realizar procesos en este punto
        //apiAvgLatency = MetricsHelper.apiLatencyAccumulator/++requests;
        apiAvgLatency = MetricsHelper.apiLatencyAccumulator;
        ++requests;

        log.debug("updateMetric end: requests={} apiLatencyAccumulator={} apiAvgLatency={}",requests, apiLatencyAccumulator, apiAvgLatency);
    }

    /**
     * Counts an error for a request that was already counted, e.g. when Kafka rejects
     * a message after the asynchronous endpoint accepted it. It does not add a request.
     */
    public static synchronized void addError(){
        ++errorCounter;
    }

    /**
     *
     * @param producerMetric
     * @return
     */
    public static synchronized ProducerMetric calculateMetric(ProducerMetric producerMetric){
        producerMetric.setRequests(requests);
        producerMetric.setApiErrorRate(errorCounter);
        producerMetric.setApisAvgLatency(requests>=1?apiAvgLatency:0);
        producerMetric.setProcessedData(processedData);
        return producerMetric;
    }

    private static Number checkNullNumberValue(Number number){
        if(number!=null){
            return number;
        }else {
            return 0;
        }
    }

    public static synchronized void synchronizeMetrics(ProducerMetric producerMetric){
        requests+=producerMetric.getRequests();
        errorCounter+=producerMetric.getApiErrorRate();
        processedData+=producerMetric.getProcessedData();
        apiLatencyAccumulator+=producerMetric.getApisAvgLatency();
    }
    public static void resetMetrics(){
        requests=0;
        errorCounter=0;
        apiLatencyAccumulator=0;
        apiAvgLatency=0;
        processedData=0;
    }
}
