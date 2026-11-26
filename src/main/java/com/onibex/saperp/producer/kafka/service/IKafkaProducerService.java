/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Producer.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.saperp.producer.kafka.service;


import org.apache.kafka.clients.producer.RecordMetadata;

import java.util.concurrent.Future;

public interface IKafkaProducerService {
    Future<RecordMetadata> sendMessage(String topicName, String key, String value);
    Future<RecordMetadata> sendMessage(String topicName, String value);
    void sendMessageAsync(String topicName, String value);
    void sendMessageAsync(String topicName, String key, String value);
}
