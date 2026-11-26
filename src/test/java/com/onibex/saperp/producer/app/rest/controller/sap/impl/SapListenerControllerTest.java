/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Producer.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.saperp.producer.app.rest.controller.sap.impl;

import com.onibex.saperp.producer.app.rest.controller.sap.ISapListenerController;
import com.onibex.saperp.producer.app.rest.controller.sap.security.SecurityRestUtils;
import com.onibex.saperp.producer.domain.sap.ISapservice;
import com.onibex.saperp.producer.domain.sap.config.SapServiceProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class SapListenerControllerTest {

    @Mock
    private ISapservice service;

    @Mock
    private SecurityRestUtils securityRestUtils;

    @Mock
    private SapServiceProperties properties;

    @InjectMocks
    private SapListenerController controller;

    private InputStream data;

    private String string = "test data";

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        data = new ByteArrayInputStream(StandardCharsets.UTF_8.encode(string).array());
    }

    @Test
    void saveData_WithAuthorizedUser_CallsServiceSaveData() throws IOException {
        // Arrange
        String authorization = "validToken";
        when(securityRestUtils.isAuthorized(authorization, properties.getUser(), properties.getPassword()))
                .thenReturn(true);

        // Act
        controller.saveData(data, authorization);

        // Assert
        verify(service, times(1)).saveData(string);
    }

    @Test
    void saveData_WithUnauthorizedUser_ThrowsUnauthorizedException() {
        // Arrange
        // Arrange
        String authorization = "invalidToken";
        when(securityRestUtils.isAuthorized(authorization, properties.getUser(), properties.getPassword()))
                .thenReturn(false);

        // Act & Assert
        ResponseStatusException exception = org.junit.jupiter.api.Assertions.assertThrows(
                ResponseStatusException.class,
                () -> controller.saveData(data, authorization)
        );
        org.junit.jupiter.api.Assertions.assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
    }

    @Test
    void saveDataSynchronous_WithAuthorizedUser_CallsServiceSaveDataSynchronous() throws IOException {
        // Arrange
        String authorization = "validToken";
        when(securityRestUtils.isAuthorized(authorization, properties.getUser(), properties.getPassword()))
                .thenReturn(true);
        when(service.saveDataSynchronous(string)).thenReturn("response");

        // Act
        String response = controller.saveDataSynchronous(data, authorization);

        // Assert
        verify(service, times(1)).saveDataSynchronous(string);
        org.junit.jupiter.api.Assertions.assertEquals("response", response);
    }

    @Test
    void saveDataSynchronous_WithUnauthorizedUser_ThrowsUnauthorizedException() {
        // Arrange
        String authorization = "invalidToken";
        when(securityRestUtils.isAuthorized(authorization, properties.getUser(), properties.getPassword()))
                .thenReturn(false);

        // Act & Assert
        ResponseStatusException exception = org.junit.jupiter.api.Assertions.assertThrows(
                ResponseStatusException.class,
                () -> controller.saveDataSynchronous(data, authorization)
        );
        org.junit.jupiter.api.Assertions.assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
    }

    @Test
    void saveDataSynchronous_WithNullResponse_ThrowsBadRequestException() {
        // Arrange
        String authorization = "validToken";
        when(securityRestUtils.isAuthorized(authorization, properties.getUser(), properties.getPassword()))
                .thenReturn(true);
        when(service.saveDataSynchronous(string)).thenReturn(null);

        // Act & Assert
        ResponseStatusException exception = org.junit.jupiter.api.Assertions.assertThrows(
                ResponseStatusException.class,
                () -> controller.saveDataSynchronous(data, authorization)
        );
        org.junit.jupiter.api.Assertions.assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }

    @Test
    void validateConnection_ReturnsHttpStatusOk() {
        // Act
        controller.validateConnection();

        // Assert
        verifyNoInteractions(service);
    }

    @Test
    void validateConnectionSynchronous_ReturnsHttpStatusOk() {
        // Act
        controller.validateConnectionSynchronous();

        // Assert
        verifyNoInteractions(service);
    }
}
