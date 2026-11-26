/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Metrics.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.metrics.model.repository;

import com.onibex.oneconnect.metrics.domain.dto.ConnectorMetric;
import com.onibex.oneconnect.metrics.model.entity.LogsConnector;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

public interface ConnectorsRepository extends JpaRepository<LogsConnector, Long> {

    @Query("SELECT " +
            "lc.connectorName, " +
            "COUNT(lc.connectorName) AS restart_connector, " +
            "lc.taskState, " +
            "MAX(lc.timeStamp) AS time_stamp " +
            "FROM LogsConnector lc " +
            "WHERE lc.connectorName LIKE %:search% " +
            "AND lc.timeStamp BETWEEN :startDate AND :endDate " +
            "GROUP BY lc.connectorName, lc.taskState")
    List<Object[]> findBySearchAndTimeStamp(
            @Param("search") String search,
            @Param("startDate") @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
            @Param("endDate") @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate);


}
