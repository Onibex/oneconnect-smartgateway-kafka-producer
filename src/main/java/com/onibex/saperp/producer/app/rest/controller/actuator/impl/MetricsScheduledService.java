/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Producer.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.saperp.producer.app.rest.controller.actuator.impl;

import com.onibex.saperp.producer.app.rest.controller.actuator.MetricsHelper;
import com.onibex.saperp.producer.domain.metrics.dto.ProducerMetric;
import com.onibex.saperp.producer.kafka.config.enums.FlagEnum;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;

@Service
public class MetricsScheduledService {

    Logger log = LoggerFactory.getLogger(MetricsScheduledService.class);

    @Value("${oneconnect.metrics.url}")
    private String apiUrl;
    @Value("${oneconnect.workspace.id}")
    private String workspaceId;
    @Value("${oneconnect.softsecuritytoken}")
    private String softSecurityToken;
    @Value("${oneconnect.flag.metrics}")
    private String flagMetrics;

    @Scheduled(cron = "${oneconnect.scheduler.cron}")
    public void executeService() {

        if(flagMetrics.equals(FlagEnum.ENABLE.name())){
            RestTemplate restTemplate = new RestTemplate();
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(this.softSecurityToken);
            LocalDate today = LocalDate.now();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            String todayString = today.format(formatter);

            Calendar todayCalendar = Calendar.getInstance();

            ProducerMetric producerMetric = new ProducerMetric();
            try {


                producerMetric.setWorkspaceId(workspaceId);
                producerMetric.setCreatedDate(todayString);
                producerMetric.setLastUpdateTs(todayCalendar.getTime());
                producerMetric = MetricsHelper.calculateMetric(producerMetric);
                MetricsHelper.resetMetrics();


                HttpEntity<ProducerMetric> body = new HttpEntity<>(producerMetric, headers);


                ResponseEntity response
                        = restTemplate.postForEntity(apiUrl, body, ProducerMetric.class);


                if(response.getStatusCode().value()>=200 && response.getStatusCode().value()<205){
                    log.debug("ok");
                } else {
                    log.warn("Disconnected from metrics");
                    MetricsHelper.synchronizeMetrics(producerMetric);
                }

            }catch (Exception e){
                log.warn("Disconnected from metrics");
                MetricsHelper.synchronizeMetrics(producerMetric);
                e.printStackTrace();
            }
        } else{
            log.debug("Send metrics is disable");
        }
    }
}
