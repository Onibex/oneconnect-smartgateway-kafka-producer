/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Producer.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.saperp.producer.app.rest.controller.sap.security;

import org.springframework.stereotype.Service;
import java.util.Base64;

@Service
public class SecurityRestUtils {

    public boolean isAuthorized(String authorization, String user, String password) {
        String encodedCredentials = authorization.substring(6).trim();
        String decodedCredentials = new String(Base64.getDecoder().decode(encodedCredentials));
        String[] credentials = decodedCredentials.split(":");
        String requestUser = credentials[0];
        String requestPassword = credentials[1];

        return requestUser.equals(user) && requestPassword.equals(password);
    }

}
