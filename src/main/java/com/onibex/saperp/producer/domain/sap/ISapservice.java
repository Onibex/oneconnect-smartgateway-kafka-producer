/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Producer.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.saperp.producer.domain.sap;


public interface ISapservice {
    /**
     * Queues the message for the workspace topic without waiting for Kafka.
     * @return true if it was queued; false if the JSON was malformed and it went to the error topic.
     */
    boolean saveData(String data);
    String saveDataSynchronous(String data);
}
