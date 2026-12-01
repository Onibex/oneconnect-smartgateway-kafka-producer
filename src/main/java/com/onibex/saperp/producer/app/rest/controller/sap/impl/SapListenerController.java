/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Producer.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.saperp.producer.app.rest.controller.sap.impl;

import com.onibex.saperp.producer.app.rest.controller.actuator.MetricsHelper;
import com.onibex.saperp.producer.app.rest.controller.sap.ISapListenerController;
import com.onibex.saperp.producer.app.rest.controller.sap.security.SecurityRestUtils;
import com.onibex.saperp.producer.domain.sap.ISapservice;

import com.onibex.saperp.producer.domain.sap.config.SapServiceProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping(value = {"${sapproperties.url.prefix}"}, produces = {"application/json"})
public class SapListenerController implements ISapListenerController {

    Logger log = LoggerFactory.getLogger(SapListenerController.class);

    private final ISapservice service;
    private final SecurityRestUtils securityRestUtils;
    private final SapServiceProperties properties;


    @Autowired
    public SapListenerController(ISapservice service, SecurityRestUtils securityRestUtils, SapServiceProperties properties) {
        this.service = service;
        this.securityRestUtils = securityRestUtils;
        this.properties = properties;
    }

    @ResponseStatus(HttpStatus.CREATED)
    @RequestMapping(method = {RequestMethod.POST},
            value = {"/${oneconnect.workspace.id}"},
            produces = {"application/json"})
    public void saveData(InputStream data, @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) throws IOException {
        log.debug("-->Request has been  received, Starting to process");
        String response = null;
        long startTime = System.currentTimeMillis();
        if (this.securityRestUtils.isAuthorized(authorization, properties.getUser(), properties.getPassword())) {
            byte[] body = data.readAllBytes();
            // Latency = time to accept the request (read and queue it), Kafka is not awaited.
            // A malformed JSON goes to the error topic and still answers 201, but counts as an error.
            boolean queued = this.service.saveData(new String(body, StandardCharsets.UTF_8));
            MetricsHelper.updateMetric(System.currentTimeMillis()-startTime, queued ? 0 : 1, body.length);
        } else {
            MetricsHelper.updateMetric(System.currentTimeMillis()-startTime, 1, 0);
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
    }


    @ResponseStatus(HttpStatus.CREATED)
    @RequestMapping(method = {RequestMethod.POST},
            value = {"/${oneconnect.workspace.id}"+"/synchronous"},
            produces = {"application/json"})
    public String saveDataSynchronous(InputStream data, @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) throws IOException {
        log.debug("-->Request has been  received, Starting to process");
        String response = null;
        long startTime = System.currentTimeMillis();
        long dataSize = 0;

        if (this.securityRestUtils.isAuthorized(authorization, properties.getUser(), properties.getPassword())) {
            String processData = new String(data.readAllBytes(), StandardCharsets.UTF_8);
            response = this.service.saveDataSynchronous(processData);
            if(data!=null){
                dataSize=processData.getBytes().length;
            }
            long endTime = System.currentTimeMillis();
            new MetricsHelper().updateMetric(endTime-startTime,0, dataSize);
        } else {
            log.error("-->Authentication error. Incorrect username and/or password.");
            long endTime = System.currentTimeMillis();
            new MetricsHelper().updateMetric(endTime-startTime,1, dataSize);
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        if (response == null) {
            long endTime = System.currentTimeMillis();
            new MetricsHelper().updateMetric(endTime-startTime,1, dataSize);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        return response;
    }

    @ResponseStatus(HttpStatus.OK)
    @RequestMapping(method = {RequestMethod.GET},
            value = {"/${oneconnect.workspace.id}"},
            produces = {"application/json"})
    public void validateConnection() {
        log.debug("-->checked the connection");
        return;
    }

    @ResponseStatus(HttpStatus.OK)
    @RequestMapping(method = {RequestMethod.GET},
            value = {"/${oneconnect.workspace.id}"+"/synchronous"},
            produces = {"application/json"})
    public void validateConnectionSynchronous() {
        log.debug("-->checked the connection");
        return;
    }

}
