/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Metrics.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.metrics.model.repository;

import com.onibex.oneconnect.metrics.model.entity.TopicMetric;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

public interface TopicMetricRepository extends CrudRepository<TopicMetric, Integer> {

    List<TopicMetric> findByWorkspaceIdEquals(String workspace);


    List<TopicMetric> findByWorkspaceIdAndCreatedDateEquals(String workspace, String createdDate);

    List<TopicMetric> findByWorkspaceIdAndCreatedDateAndTopicNameEquals(String workspace, String createdDate, String topicName);

    interface DashboardTopicMetricProjection{
        String getTopicName();
        Long getProcessed();
        Long getErrors();
        Date getLastUpdate();
    }

    interface DashboardTopicMetric {
        String getWorkspaceId();
        String getTopicName();
        Long getProcessed();
        Long getErrors();
        Date getLastUpdate();
    }

    @Query("SELECT tm.topicName as topicName, " +
            "SUM(tm.messageProcessed) as processed, " +
            "SUM(tm.messageErrors) as errors, " +
            "MAX(tm.lastUpdateDateTs) as lastUpdate " +
            "FROM TopicMetric tm " +
            "WHERE tm.workspaceId = :workspaceId " +
            "GROUP BY tm.topicName")
    List<DashboardTopicMetricProjection> getMetricsSummaryByWorkspaceId(@Param("workspaceId") String workspaceId);

    @Query("SELECT tm.workspaceId as workspaceId, " +
            "SUM(tm.messageProcessed) as processed, " +
            "SUM(tm.messageErrors) as errors, " +
            "MAX(tm.lastUpdateDateTs) as lastUpdate, " +
            "tm.topicName as topicName " +
            "FROM TopicMetric tm " +
            "WHERE tm.workspaceId = :workspaceId AND " +
            "tm.lastUpdateDateTs BETWEEN :initDate AND :endDate " +
            "GROUP BY tm.workspaceId, tm.topicName")
    List<DashboardTopicMetric> getAllByWorkspaceIdAndLastUpdateTsBetween(
            @Param("workspaceId") String workspaceId,
            @Param("initDate") @DateTimeFormat(pattern = "yyyy-MM-dd") Date initDate,
            @Param("endDate") @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate
    );

    List<TopicMetric> findAllByLastUpdateDateTsBetween(
            @Param("initDate") @DateTimeFormat(pattern = "yyyy-MM-dd") Date initDate,
            @Param("endDate") @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate
    );

    @Query("SELECT tm.workspaceId as workspaceId, " +
            "SUM(tm.messageProcessed) as processed, " +
            "SUM(tm.messageErrors) as errors, " +
            "MAX(tm.lastUpdateDateTs) as lastUpdate, " +
            "MAX(tm.topicName) as topicName " +
            "FROM TopicMetric tm " +
            "WHERE tm.workspaceId = :workspaceId AND " +
            "tm.topicName = :topicName  AND " +
            "tm.lastUpdateDateTs BETWEEN :initDate AND :endDate " +
            "GROUP BY tm.workspaceId")
    DashboardTopicMetric getAllByWorkspaceIdAndTopicNameAndLastUpdateTsBetween(
            @Param("workspaceId") String workspaceId,
            @Param("topicName") String topicName,
            @Param("initDate") @DateTimeFormat(pattern = "yyyy-MM-dd") Date initDate,
            @Param("endDate") @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate
    );

    @Query("SELECT tm FROM TopicMetric tm " +
            "WHERE tm.workspaceId = :workspaceId " +
            "AND tm.topicName = :topicName " +
            "AND tm.lastUpdateDateTs BETWEEN :initDate AND :endDate")
    List<TopicMetric> findAllByWorkspaceIdAndTopicNameAndLastUpdateDateTsBetween(
            @Param("workspaceId") String workspaceId,
            @Param("topicName") String topicName,
            @Param("initDate") @DateTimeFormat(pattern = "yyyy-MM-dd") Date initDate,
            @Param("endDate") @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate
    );


}
