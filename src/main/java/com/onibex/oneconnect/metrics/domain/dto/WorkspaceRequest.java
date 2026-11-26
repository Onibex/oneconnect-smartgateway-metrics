/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Metrics.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.metrics.domain.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

public class WorkspaceRequest {
    private String topicPrefix;
    private Integer partition;
    private Integer replicas;
    private Long retention;
    @NotNull(message = "kafka address must not be null")
    private String kafkaAddress;
    @NotNull(message = "company email must not be null")
    private String companyEmail;
    private String sapEnvironment;
    private String oneConnectPassword;
    private String oneConnectUser;
    private String connectionKey;
    private String connectionSecret;
    private String schemaRegistryUrl;
    private String schemaRegistryPassword;
    private String deploymentType;
    private String securityProtocol;

    public WorkspaceRequest() {
    }

    public String getTopicPrefix() {
        return topicPrefix;
    }

    public void setTopicPrefix(String topicPrefix) {
        this.topicPrefix = topicPrefix;
    }


    public Integer getPartition() {
        return partition;
    }

    public void setPartition(Integer partition) {
        this.partition = partition;
    }

    public Integer getReplicas() {
        return replicas;
    }

    public void setReplicas(Integer replicas) {
        this.replicas = replicas;
    }

    public Long getRetention() {
        return retention;
    }

    public void setRetention(Long retention) {
        this.retention = retention;
    }

    public String getKafkaAddress() {
        return kafkaAddress;
    }

    public void setKafkaAddress(String kafkaAddress) {
        this.kafkaAddress = kafkaAddress;
    }

    public String getCompanyEmail() {
        return companyEmail;
    }

    public void setCompanyEmail(String companyEmail) {
        this.companyEmail = companyEmail;
    }

    public String getSapEnvironment() {
        return sapEnvironment;
    }

    public void setSapEnvironment(String sapEnvironment) {
        this.sapEnvironment = sapEnvironment;
    }

    public String getOneConnectPassword() {
        return oneConnectPassword;
    }

    public void setOneConnectPassword(String oneConnectPassword) {
        this.oneConnectPassword = oneConnectPassword;
    }

    public String getOneConnectUser() {
        return oneConnectUser;
    }

    public void setOneConnectUser(String oneConnectUser) {
        this.oneConnectUser = oneConnectUser;
    }

    public String getConnectionKey() {
        return connectionKey;
    }

    public void setConnectionKey(String connectionKey) {
        this.connectionKey = connectionKey;
    }

    public String getConnectionSecret() {
        return connectionSecret;
    }

    public void setConnectionSecret(String connectionSecret) {
        this.connectionSecret = connectionSecret;
    }

    public String getSchemaRegistryUrl() {
        return schemaRegistryUrl;
    }

    public void setSchemaRegistryUrl(String schemaRegistryUrl) {
        this.schemaRegistryUrl = schemaRegistryUrl;
    }

    public String getSchemaRegistryPassword() {
        return schemaRegistryPassword;
    }

    public void setSchemaRegistryPassword(String schemaRegistryPassword) {
        this.schemaRegistryPassword = schemaRegistryPassword;
    }

    public String getDeploymentType() {
        return deploymentType;
    }

    public void setDeploymentType(String deploymentType) {
        this.deploymentType = deploymentType;
    }

    public String getSecurityProtocol() {
        return securityProtocol;
    }

    public void setSecurityProtocol(String securityProtocol) {
        this.securityProtocol = securityProtocol;
    }
}