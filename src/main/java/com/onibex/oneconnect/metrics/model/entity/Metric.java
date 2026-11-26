/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Metrics.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.metrics.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@Entity
@Table(name="metric", schema = "metrics")
@IdClass(MetricId.class)
public class Metric {
    @Id
    @NotBlank(message = "workspaceId is mandatory")
    @Column(nullable = false, length = 100, name="workspace_id")
    private String workspaceId;

    @Id
    @NotBlank(message = "created_date is mandatory")
    @Column(name="created_date")
    private String createdDate;


    @Column(name="apis_avg_latency")
    private Long apisAvgLatency;

    @Column(name="requests")
    private Long requests;

    @Column(name="processed_data")
    private Long processedData;

    @Column(name="api_error_rate")
    private Long apiErrorRate;

    @Column(name="last_update_ts")
    private Date lastUpdateTs;

}
