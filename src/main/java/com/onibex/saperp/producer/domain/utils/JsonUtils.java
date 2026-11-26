/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Producer.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.saperp.producer.domain.utils;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import com.google.gson.stream.MalformedJsonException;
import org.springframework.stereotype.Component;

@Component
public class JsonUtils {

    public JsonObject convertStringToJson(String rawString) throws MalformedJsonException {
        if(!validateJson(rawString)){
            throw new MalformedJsonException("Json non valid");
        }
            Gson gson = new Gson();
        return gson.fromJson(rawString, JsonObject.class);
    }

    public boolean validateJson(String rawString) {
        try {
            JsonParser.parseString(rawString);
        } catch (JsonSyntaxException e) {
            return false;
        }
        return true;
    }

}
