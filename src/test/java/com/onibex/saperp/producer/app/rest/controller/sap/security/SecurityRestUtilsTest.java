/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Producer.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.saperp.producer.app.rest.controller.sap.security;

import org.junit.jupiter.api.Test;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class SecurityRestUtilsTest {

    @Test
    void isAuthorized_WithValidCredentials_ReturnsTrue() {
        // Arrange
        String authorization = "Basic " +
                Base64.getEncoder().encodeToString("admin:password".getBytes());

        String user = "admin";
        String password = "password";
        SecurityRestUtils securityRestUtils = new SecurityRestUtils();

        // Act
        boolean result = securityRestUtils.isAuthorized(authorization, user, password);

        // Assert
        assertTrue(result);
    }

    @Test
    void isAuthorized_WithInvalidCredentials_ReturnsFalse() {
        // Arrange
        String authorization = "Basic " +
                Base64.getEncoder().encodeToString("admin:password".getBytes());

        String user = "admin";
        String password = "wrongpassword";
        SecurityRestUtils securityRestUtils = new SecurityRestUtils();

        // Act
        boolean result = securityRestUtils.isAuthorized(authorization, user, password);

        // Assert
        assertFalse(result);
    }

    @Test
    void isAuthorized_WithEmptyUserAndValidPassword_ReturnsFalse() {
        // Arrange
        String authorization = "Basic " +
                Base64.getEncoder().encodeToString(":password".getBytes());

        String user = "admin";
        String password = "password";
        SecurityRestUtils securityRestUtils = new SecurityRestUtils();

        // Act
        boolean result = securityRestUtils.isAuthorized(authorization, user, password);

        // Assert
        assertFalse(result);
    }
}
