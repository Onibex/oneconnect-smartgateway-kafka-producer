/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Producer.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.saperp.producer.domain.utils;

import com.google.gson.JsonObject;
import com.google.gson.stream.MalformedJsonException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JsonUtilsTest {

    private JsonUtils jsonUtils;

    @BeforeEach
    void setUp() {
        jsonUtils = new JsonUtils();
    }

    @Test
    void convertStringToJson_WithValidJsonString_ReturnsJsonObject() {
        // Arrange
        String Json = "{name:Cesar, age:23 , city:Celaya}";

        // Act
        JsonObject jsonObject = null;
        try {
            jsonObject = jsonUtils.convertStringToJson(Json);
        } catch (MalformedJsonException e) {
            fail("Should not throw an exception");
        }

        // Assert
        assertNotNull(jsonObject);
        assertTrue(jsonObject.has("name"));
        assertTrue(jsonObject.has("age"));
        assertTrue(jsonObject.has("city"));
    }

    @Test
    void convertStringToJson_WithMalformedJsonString_ThrowsMalformedJsonException() {
        // Arrange
        String Json = "{name:Cesar, age:23 , city:Celaya";

        // Act and Assert
        assertThrows(MalformedJsonException.class, () -> jsonUtils.convertStringToJson(Json));
    }

    @Test
    void validateJson_WithValidJsonString_ReturnsTrue() {
        // Arrange
        String Json = "{name:Cesar, age:23 , city:Celaya}";
        // Act
        boolean isValid = jsonUtils.validateJson(Json);
        // Assert
        assertTrue(isValid);
    }

    @Test
    void validateJson_WithMalformedJsonString_ReturnsFalse() {
        // Arrange
        String Json = "{name:Cesar, age:23 , city:Celaya";
        // Act
        boolean isValid = jsonUtils.validateJson(Json);
        // Assert
        assertFalse(isValid);
    }
}
