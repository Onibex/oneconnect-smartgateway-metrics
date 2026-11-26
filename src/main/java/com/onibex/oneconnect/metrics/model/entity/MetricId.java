/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Metrics.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.metrics.model.entity;

import lombok.Data;

import java.util.Objects;

@Data
public class MetricId {
    private String workspaceId;
    private String createdDate;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MetricId metricId = (MetricId) o;
        return Objects.equals(workspaceId, metricId.workspaceId) &&
                Objects.equals(createdDate, metricId.createdDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(workspaceId, createdDate);
    }
}
