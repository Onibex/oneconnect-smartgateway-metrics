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
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.rest.core.annotation.RestResource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

public interface MetricRepository extends JpaRepository<Metric, MetricId> {

    Metric findMetricByWorkspaceIdAndCreatedDate(
            @Param("workspaceId")String workspaceId,
            @Param("createdDate")String createdDate);

    /**
     * Adds a report to the daily row of a workspace in one atomic statement, so concurrent
     * reports cannot overwrite each other (before, the service read the row, added in Java and
     * saved it, and two requests at the same time lost an update or failed with error 1020).
     * Same rules as before: requests, processed_data and api_error_rate are added;
     * apis_avg_latency is added only if the new total of requests is at least 1;
     * last_update_ts takes the value of the report.
     * apis_avg_latency must stay the first assignment, so it still sees the old requests.
     * Not exported by Spring Data REST: it writes.
     */
    @RestResource(exported = false)
    @Modifying
    @Transactional
    @Query(value = "INSERT INTO metric (workspace_id, created_date, requests, processed_data, " +
            "api_error_rate, apis_avg_latency, last_update_ts) " +
            "VALUES (:workspaceId, :createdDate, :requests, :processedData, " +
            ":apiErrorRate, :apisAvgLatency, :lastUpdateTs) " +
            "ON DUPLICATE KEY UPDATE " +
            "apis_avg_latency = IF(requests + VALUES(requests) >= 1, " +
            "apis_avg_latency + VALUES(apis_avg_latency), apis_avg_latency), " +
            "requests = requests + VALUES(requests), " +
            "processed_data = processed_data + VALUES(processed_data), " +
            "api_error_rate = api_error_rate + VALUES(api_error_rate), " +
            "last_update_ts = VALUES(last_update_ts)",
            nativeQuery = true)
    int upsertAddingMetric(
            @Param("workspaceId") String workspaceId,
            @Param("createdDate") String createdDate,
            @Param("requests") Long requests,
            @Param("processedData") Long processedData,
            @Param("apiErrorRate") Long apiErrorRate,
            @Param("apisAvgLatency") Long apisAvgLatency,
            @Param("lastUpdateTs") Date lastUpdateTs);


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
