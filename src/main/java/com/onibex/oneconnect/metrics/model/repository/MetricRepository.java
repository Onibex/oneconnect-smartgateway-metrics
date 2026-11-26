/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Metrics.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.metrics.model.repository;

import com.onibex.oneconnect.metrics.model.entity.Metric;
import com.onibex.oneconnect.metrics.model.entity.MetricId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

public interface MetricRepository extends JpaRepository<Metric, MetricId> {

    Metric findMetricByWorkspaceIdAndCreatedDate(
            @Param("workspaceId")String workspaceId,
            @Param("createdDate")String createdDate);


    interface DashboardMetricsProjection {
        String getWorkspaceId();
        Long getRequests();
        Long getProcessedData();
        Long getApiErrorRate();
        Double getApiAvgLatency();
    }


    @Query("SELECT m.workspaceId AS workspaceId, " +
            "SUM(m.requests) AS requests, " +
            "SUM(m.processedData) AS processedData, " +
            "SUM(m.apiErrorRate) AS apiErrorRate, " +
            "SUM(m.apisAvgLatency)/SUM(m.requests) AS apiAvgLatency " +
            "FROM Metric m " +
            "WHERE m.workspaceId = :workspaceId " +
            "GROUP BY m.workspaceId")
    DashboardMetricsProjection getMetricsSummaryByWorkspaceId(@Param("workspaceId") String workspaceId);


    @Query("SELECT m.workspaceId AS workspaceId, " +
            "SUM(m.processedData) AS processedData " +
            "FROM Metric m " +
            "WHERE m.workspaceId = :workspaceId " +
            "GROUP BY m.workspaceId")
    DashboardMetricsProjection getProcessedDataSummaryByWorkspaceId(@Param("workspaceId") String workspaceId);


    interface DashboardMetricsDateRange {
        String getWorkspaceId();
        Long getRequests();
        Long getProcessedData();
        Long getApiErrorRate();
        Long getNumberRows();
    }


    @Query("SELECT m.workspaceId AS workspaceId, " +
            "SUM(m.requests) AS requests, " +
            "SUM(m.processedData) AS processedData, " +
            "SUM(m.apiErrorRate) AS apiErrorRate, " +
            "COUNT(1) as numberRows " +
            "FROM Metric m " +
            "WHERE m.workspaceId = :workspaceId AND " +
            "m.lastUpdateTs BETWEEN :initDate AND :endDate " +
            "GROUP BY m.workspaceId")
    DashboardMetricsDateRange findAllByWorkspaceIdAndLastUpdateTsBetween(
            @Param("workspaceId") String workspaceId,
            @Param("initDate") @DateTimeFormat(pattern = "yyyy-MM-dd") Date initDate,
            @Param("endDate") @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate
    );


    @Query("SELECT m FROM Metric m " +
            "WHERE m.workspaceId = :workspaceId AND " +
            "m.lastUpdateTs BETWEEN :initDate AND :endDate")
    List<Metric> getAllByWorkspaceIdAndLastUpdateTsBetween(
            @Param("workspaceId") String workspaceId,
            @Param("initDate") @DateTimeFormat(pattern = "yyyy-MM-dd") Date initDate,
            @Param("endDate") @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate
    );

}
