/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Producer.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.saperp.producer.kafka.state;

import org.apache.commons.lang3.time.DateUtils;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.HashMap;

@Component
public class State {

    private HashMap<String, Date> topics = new HashMap();

    private Boolean checkMemoryMap(HashMap<String, Date> map, String entry){
        Boolean response = false;
            if(map.containsKey(entry)){
                if(checkDate(map.get(entry))){
                    response = true;
                }else{
                    response = false;
                    map.replace(entry,new Date());
                }
            }else{
                map.put(entry,new Date());
            }
        return response;
    }


    public Boolean checkTopics(String topicName){
        return checkMemoryMap(topics,topicName);
    }

    private boolean checkDate(Date date) {
        Date limitDate = DateUtils.addHours(date, 1);
        Date currentDate = new Date();
        if(currentDate.after(limitDate)){
            return false;
        }else{
            return true;
        }
    }

}
