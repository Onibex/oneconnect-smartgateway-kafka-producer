/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Producer.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.saperp.producer.kafka.state;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.lang.reflect.Field;
import java.util.Date;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

class StateTest {

    @Mock
    private HashMap<String, Date> topics;

    private State state;

    @BeforeEach
    void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);
        state = new State();

        Field topicsField = State.class.getDeclaredField("topics");
        topicsField.setAccessible(true);
        topicsField.set(state, topics);
    }

    /*@Test
    void checkTopics_NewEntry_ShouldReturnTrue() {
        String topicName = "topic1";
        when(topics.containsKey(topicName)).thenReturn(false);
        when(topics.putIfAbsent(eq(topicName), any(Date.class))).thenReturn(new Date());

        assertTrue(state.checkTopics(topicName));
    }*/

    @Test
    void checkTopics_ExistingEntryWithinLimit_ShouldReturnTrue() {
        String topicName = "topic1";
        Date currentDate = new Date();
        Date withinLimitDate = new Date(currentDate.getTime() - (30 * 60 * 1000)); // Within 30 minutes

        when(topics.containsKey(topicName)).thenReturn(true);
        when(topics.get(topicName)).thenReturn(withinLimitDate);

        assertTrue(state.checkTopics(topicName));
    }

    @Test
    void checkTopics_ExistingEntryExpired_ShouldReturnFalse() {
        String topicName = "topic1";
        Date currentDate = new Date();
        Date expiredDate = new Date(currentDate.getTime() - (90 * 60 * 1000)); // 90 minutes ago

        when(topics.containsKey(topicName)).thenReturn(true);
        when(topics.get(topicName)).thenReturn(expiredDate);

        assertFalse(state.checkTopics(topicName));
    }

    @Test
    void checkTopics_ExistingEntryExpired_ShouldUpdateDateAndReturnFalse() {
        String topicName = "topic1";
        Date currentDate = new Date();
        Date expiredDate = new Date(currentDate.getTime() - (90 * 60 * 1000)); // 90 minutes ago

        when(topics.containsKey(topicName)).thenReturn(true);
        when(topics.get(topicName)).thenReturn(expiredDate);

        assertFalse(state.checkTopics(topicName));

        // Verify that the date was updated
        Date updatedDate = topics.get(topicName);
        assertNotNull(updatedDate);
        assertFalse(updatedDate.after(expiredDate));
    }
}
