/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Producer.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.saperp.producer.app.rest.controller.actuator;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

public class MetricsInterceptor {
}

//@Component
////@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
//public class MetricsInterceptor implements HandlerInterceptor {
//
//    private static Logger log = LoggerFactory.getLogger(MetricsInterceptor.class);
//
//    @Value("${sapproperties.client}")
//    private String client;
//
//    @Value("${sapproperties.url.prefix}")
//    private String urlPrefix;
//
//    private long startTime=0l;
//    private long endTime=0l;
//
//    @Override
//    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
//        log.info("preHandle intercepted!!!");
//        String url = request.getRequestURL().toString();
//        if(url.contains(urlPrefix)){
//            log.info("preHandle calculate!!!");
//            startTime = System.currentTimeMillis();
//        }else {
//            log.info("preHandle skip!!!");
//        }
//
//        return true;
//    }
//
//    @Override
//    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, @Nullable ModelAndView modelAndView) throws Exception {
//        log.info("postHandle intercepted!!!");
//    }
//
//    @Override
//    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, @Nullable Exception ex) throws Exception {
//        log.info("afterCompletion intercepted!!!");
//        String url = request.getRequestURL().toString();
//        if(url.contains(urlPrefix)){
//            log.info("afterCompletion calculate!!!");
//            endTime = System.currentTimeMillis();
//            long latency = endTime - startTime;
//            new MetricsHelper().updateMetric(latency);
//        }else {
//            log.info("afterCompletion skip!!!");
//        }
//
//    }
//
//}
