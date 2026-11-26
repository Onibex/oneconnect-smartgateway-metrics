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
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Entity
@Data
@NoArgsConstructor
@Table(name="topic_metric", schema = "metrics")
@IdClass(TopicMetricId.class)
public class TopicMetric {
    @Id
    @Column(nullable = false, length = 100, name="topic_name")
    private String topicName;
    @Column(name="message_processed")
    private Long messageProcessed = 0L;
    @Column(name="message_errors")
    private Long messageErrors;
    @Id
    @Column(nullable = false, name="created_date")
    private String createdDate;
    @Id
    @Column(nullable = false, length = 100, name="workspace_id")
    private String workspaceId;
    @Column(name="last_update_ts")
    private Date lastUpdateDateTs;
}
