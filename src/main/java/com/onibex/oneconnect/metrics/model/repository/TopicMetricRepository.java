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
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.rest.core.annotation.RestResource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

public interface TopicMetricRepository extends CrudRepository<TopicMetric, Integer> {

    List<TopicMetric> findByWorkspaceIdEquals(String workspace);


    List<TopicMetric> findByWorkspaceIdAndCreatedDateEquals(String workspace, String createdDate);

    List<TopicMetric> findByWorkspaceIdAndCreatedDateAndTopicNameEquals(String workspace, String createdDate, String topicName);

    /**
     * Adds a report to the daily row of a topic in one atomic statement, so concurrent reports
     * cannot overwrite each other (same race as in MetricRepository.upsertAddingMetric).
     * Same rules as before: message_processed and message_errors are added;
     * last_update_ts takes the value of the report.
     * Not exported by Spring Data REST: it writes.
     */
    @RestResource(exported = false)
    @Modifying
    @Transactional
    @Query(value = "INSERT INTO topic_metric (workspace_id, created_date, topic_name, " +
            "message_processed, message_errors, last_update_ts) " +
            "VALUES (:workspaceId, :createdDate, :topicName, " +
            ":messageProcessed, :messageErrors, :lastUpdateTs) " +
            "ON DUPLICATE KEY UPDATE " +
            "message_processed = message_processed + VALUES(message_processed), " +
            "message_errors = message_errors + VALUES(message_errors), " +
            "last_update_ts = VALUES(last_update_ts)",
            nativeQuery = true)
    int upsertAddingTopicMetric(
            @Param("workspaceId") String workspaceId,
            @Param("createdDate") String createdDate,
            @Param("topicName") String topicName,
            @Param("messageProcessed") Long messageProcessed,
            @Param("messageErrors") Long messageErrors,
            @Param("lastUpdateTs") Date lastUpdateTs);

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
