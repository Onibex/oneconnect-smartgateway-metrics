/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Metrics.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.metrics.domain.dto;

import lombok.Data;

import java.util.Date;

@Data
public class ProducerMetric {

    private String workspaceId;
    private String createdDate;
    private Long apisAvgLatency;
    private Long requests;
    private Long processedData;
    private Long apiErrorRate;
    private Date lastUpdateTs;


}
