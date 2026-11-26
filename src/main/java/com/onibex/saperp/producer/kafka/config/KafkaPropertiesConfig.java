/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Producer.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.saperp.producer.kafka.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@ConfigurationProperties(prefix = "kafkaproperties")
@Configuration("kafkaproperties-conf")
public class KafkaPropertiesConfig {

    private String bootstrapaddress;

    private Integer topicpartitions;

    private Short topicreplicas;

    private String topicmessagesize;

    private String retentiontime;

    private String maxrequestsize;

    private String securityprotocol;

    private String saslmechanism;

    private String clientdnslookup;

    private String sasluser;

    private String saslpassword;

    private String clientid;

    private String deploymenttype;

    private String cleanuppolicy;

    private String compression;


    public String getBootstrapaddress() {
        return bootstrapaddress;
    }

    public void setBootstrapaddress(String bootstrapaddress) {
        this.bootstrapaddress = bootstrapaddress;
    }

    public Integer getTopicpartitions() {
        return topicpartitions;
    }

    public void setTopicpartitions(Integer topicpartitions) {
        this.topicpartitions = topicpartitions;
    }

    public Short getTopicreplicas() {
        return topicreplicas;
    }

    public void setTopicreplicas(Short topicreplicas) {
        this.topicreplicas = topicreplicas;
    }

    public String getTopicmessagesize() {
        return topicmessagesize;
    }

    public void setTopicmessagesize(String topicmessagesize) {
        this.topicmessagesize = topicmessagesize;
    }

    public String getRetentiontime() {
        return retentiontime;
    }

    public void setRetentiontime(String retentiontime) {
        this.retentiontime = retentiontime;
    }

    public String getMaxrequestsize() {
        return maxrequestsize;
    }

    public void setMaxrequestsize(String maxrequestsize) {
        this.maxrequestsize = maxrequestsize;
    }

    public String getSecurityprotocol() {
        return securityprotocol;
    }

    public void setSecurityprotocol(String securityprotocol) {
        this.securityprotocol = securityprotocol;
    }

    public String getSaslmechanism() {
        return saslmechanism;
    }

    public void setSaslmechanism(String saslmechanism) {
        this.saslmechanism = saslmechanism;
    }

    public String getClientdnslookup() {
        return clientdnslookup;
    }

    public void setClientdnslookup(String clientdnslookup) {
        this.clientdnslookup = clientdnslookup;
    }

    public String getSasluser() {
        return sasluser;
    }

    public void setSasluser(String sasluser) {
        this.sasluser = sasluser;
    }

    public String getSaslpassword() {
        return saslpassword;
    }

    public void setSaslpassword(String saslpassword) {
        this.saslpassword = saslpassword;
    }

    public String getClientid() {return clientid; }

    public void setClientid(String clientid) {this.clientid = clientid; }

    public String getDeploymenttype() {
        return deploymenttype;
    }

    public void setDeploymenttype(String deploymenttype) {
        this.deploymenttype = deploymenttype;
    }

    public String getCleanuppolicy() {
        return cleanuppolicy;
    }

    public void setCleanuppolicy(String cleanuppolicy) {
        this.cleanuppolicy = cleanuppolicy;
    }

    public String getCompression() {
        return compression;
    }

    public void setCompression(String compression) {
        this.compression = compression;
    }
}
