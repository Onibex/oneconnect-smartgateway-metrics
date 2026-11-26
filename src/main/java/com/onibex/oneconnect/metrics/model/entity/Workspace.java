/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Metrics.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.metrics.model.entity;

import com.onibex.oneconnect.metrics.domain.dto.WorkspaceRequest;
import jakarta.persistence.*;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "workspace",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"topicPrefix", "companyEmail"})},
        schema="builder")
public class Workspace {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.RANDOM)
    private String workspaceId;

    @Column(nullable = false)
    private String topicPrefix;

    private Integer partitionNumber;

    private Integer replicas;

    private Long retention;

    private String kafkaAddress;

    private String companyEmail;

    private String environment;

    public Workspace() {
    }

    public Workspace(WorkspaceRequest workspaceRequest) {
        this.topicPrefix = workspaceRequest.getTopicPrefix();
        this.companyEmail = workspaceRequest.getCompanyEmail();
        this.partitionNumber = workspaceRequest.getPartition();
        this.replicas = workspaceRequest.getReplicas();
        this.retention = workspaceRequest.getRetention();
        this.kafkaAddress = workspaceRequest.getKafkaAddress();
        this.environment = workspaceRequest.getSapEnvironment();
    }

    public String getWorkspaceId() {
        return workspaceId;
    }

    public void setWorkspaceId(String workspaceId) {
        this.workspaceId = workspaceId;
    }

    public String getTopicPrefix() {
        return topicPrefix;
    }

    public void setTopicPrefix(String topicPrefix) {
        this.topicPrefix = topicPrefix;
    }

    public Integer getPartitionNumber() {
        return partitionNumber;
    }

    public void setPartitionNumber(Integer partitionNumber) {
        this.partitionNumber = partitionNumber;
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

    public String getEnvironment() {
        return environment;
    }

    public void setEnvironment(String environment) {
        this.environment = environment;
    }
}
