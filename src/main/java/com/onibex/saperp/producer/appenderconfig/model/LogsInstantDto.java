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

public class LogsInstantDto {
    @JsonProperty("epochSecond")
    @JsonAlias("epochSecond")
    private long epochSecond;
    @JsonProperty("nanoOfSecond")
    @JsonAlias("nanoOfSecond")
    private long nanoOfSecond;

    public long getEpochSecond() {
        return epochSecond;
    }

    public void setEpochSecond(long epochSecond) {
        this.epochSecond = epochSecond;
    }

    public long getNanoOfSecond() {
        return nanoOfSecond;
    }

    public void setNanoOfSecond(long nanoOfSecond) {
        this.nanoOfSecond = nanoOfSecond;
    }
}
