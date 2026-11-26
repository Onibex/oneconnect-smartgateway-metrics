/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Metrics.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.metrics.domain.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class DashboardMetrics {
    @JsonProperty("workspaceId")
    @JsonAlias({"workspaceId"})
    private String workspaceId;
    @JsonProperty("requests")
    @JsonAlias({"requests"})
    private Long requests;
    @JsonProperty("processedData")
    @JsonAlias({"processedData"})
    private Long processedData;
    @JsonProperty("apiAvgLatency")
    @JsonAlias({"apiAvgLatency"})
    private Long apiAvgLatency;
    @JsonProperty("apiErrorRate")
    @JsonAlias({"apiErrorRate"})
    private Long apiErrorRate;
    @JsonProperty("rowsIngested")
    @JsonAlias({"rowsIngested"})
    private Long rowsIngested;
    @JsonProperty("dashboardTopicMetrics")
    @JsonAlias({"dashboardTopicMetrics"})
    private List<DashboardTopicMetric> dashboardTopicMetrics = new ArrayList<>();
}
