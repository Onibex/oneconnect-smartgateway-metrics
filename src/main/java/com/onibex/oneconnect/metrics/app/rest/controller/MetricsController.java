/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Metrics.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.metrics.app.rest.controller;

import com.onibex.oneconnect.metrics.domain.dto.*;
import com.onibex.oneconnect.metrics.model.entity.Metric;
import com.onibex.oneconnect.metrics.model.entity.TopicMetric;
import com.onibex.oneconnect.metrics.service.CalculateMetric;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.text.ParseException;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping(value = {"controller"}, produces = {"application/json"})
public class MetricsController {
    Logger log = LoggerFactory.getLogger(MetricsController.class);

    private CalculateMetric calculateMetric;

    @Autowired
    MetricsController(CalculateMetric calculateMetric){
        this.calculateMetric=calculateMetric;
    }
    @ResponseStatus(HttpStatus.OK)
    @RequestMapping(method = {RequestMethod.GET},
            value = {"/validate"})
    public void validateConnection() {
        log.info("-->Checked the connection");
    }

    @ResponseStatus(HttpStatus.OK)
    @RequestMapping(method = {RequestMethod.GET},
            value = {"/workspaceId/{workspaceId}"},
            produces = {"application/json", "text/plain"})
    public DashboardMetrics getMetricsByWorkspaceId(@PathVariable String workspaceId) {
        log.debug("-->getActualMetricsByWorkspaceId");
        DashboardMetrics dashboardMetrics = this.calculateMetric.getTotalDashboardMetrics(workspaceId);
        return dashboardMetrics;
    }

    @ResponseStatus(HttpStatus.OK)
    @RequestMapping(method = {RequestMethod.GET},
            value = {"/workspaceId/{workspaceId}/today"},
            produces = {"application/json", "text/plain"})
    public DashboardMetrics getActualMetricsByWorkspaceId(@PathVariable String workspaceId) {
        log.debug("-->getActualMetricsByWorkspaceId");
        DashboardMetrics dashboardMetrics = this.calculateMetric.getActualMetrics(workspaceId);
        return dashboardMetrics;
    }

    @ResponseStatus(HttpStatus.OK)
    @RequestMapping(method = {RequestMethod.GET},
            value = {"/workspaceId/{workspaceId}/date/{date}"},
            produces = {"application/json", "text/plain"})
    public DashboardMetrics getActualMetricsByWorkspaceId(@PathVariable String workspaceId, @PathVariable String date) {
        log.debug("-->getActualMetricsByWorkspaceId");
        DashboardMetrics dashboardMetrics = this.calculateMetric.getMetricsByWorkspaceAndDate(workspaceId, date);
        return dashboardMetrics;
    }

    @ResponseStatus(HttpStatus.OK)
    @RequestMapping(method = {RequestMethod.POST},
            value = {"/upsertCalculateTopicMetric"},
            produces = {"application/json", "text/plain"})
    public void upsertCalculateTopicMetric(@RequestBody TopicMetric topicMetric) {
        log.debug("-->upsertCalculateTopicMetric");
        this.calculateMetric.upsertTopicMetrics(topicMetric);
    }

    @ResponseStatus(HttpStatus.OK)
    @RequestMapping(method = {RequestMethod.POST},
            value = {"/upsertCalculateTopicMetricList"},
            produces = {"application/json", "text/plain"})
    public void upsertCalculateTopicMetric(@RequestBody List<TopicMetric> topicMetricList) {
        log.debug("-->upsertCalculateTopicMetric");
        this.calculateMetric.upsertTopicMetricsList(topicMetricList);
    }

    @ResponseStatus(HttpStatus.OK)
    @RequestMapping(method = {RequestMethod.POST},
            value = {"/upsertCalculateMetric"},
            produces = {"application/json", "text/plain"})
    public void upsertCalculateMetric(@RequestBody Metric metric) {
        log.debug("-->upsertCalculateMetric");
        this.calculateMetric.upsertMetrics(metric);
    }

    @ResponseStatus(HttpStatus.OK)
    @RequestMapping(method = {RequestMethod.POST},
            value = {"/upsertCalculateMetricList"},
            produces = {"application/json", "text/plain"})
    public void upsertCalculateMetricMap(@RequestBody List<Metric> metric) {
        log.debug("-->upsertCalculateMetricMap");
        this.calculateMetric.upsertMetricsList(metric);
    }

    @ResponseStatus(HttpStatus.OK)
    @RequestMapping(method = {RequestMethod.GET},
            value = {"/workspaceIdAndDate/{workspaceId}"},
            produces = {"application/json", "text/plain"})
    public DashboardMetricsRangeDate getMetricsByWorkspaceIdAndDateRange(
            @PathVariable String workspaceId,
            @RequestParam("initDate") String initDate,
            @RequestParam("endDate") String endDate) throws ParseException {
        log.debug("-->getMetricsByWorkspaceIdAndDateRange");
        return  this.calculateMetric.getMetricsByWorkspaceIdAndDateRange(workspaceId, initDate, endDate);
    }


    @ResponseStatus(HttpStatus.OK)
    @RequestMapping(method = {RequestMethod.GET},
            value = {"/workspaceIdAndDateSummary/{workspaceId}"},
            produces = {"application/json", "text/plain"})
    public DashboardTopicMetrics getMetricsByWorkspaceIdAndDate(
            @PathVariable String workspaceId,
            @RequestParam("initDate") String initDate,
            @RequestParam("endDate") String endDate) throws ParseException {
        log.debug("-->getMetricsByWorkspaceIdAndDateAndTopicName");
        return  this.calculateMetric.getMetricsByWorkspaceIdAndDateAndTopicName(workspaceId, initDate, endDate);
    }

    @ResponseStatus(HttpStatus.OK)
    @RequestMapping(method = {RequestMethod.GET},
            value = {"/rangeDate"},
            produces = {"application/json", "text/plain"})
    public DashboardTopicMetrics getAllByLastUpdate(
            @RequestParam("initDate") String initDate,
            @RequestParam("endDate") String endDate) throws ParseException {
        log.debug("-->getAllByLastUpdate");
        return  this.calculateMetric.getAllByLastUpdate(initDate, endDate);
    }
    @ResponseStatus(HttpStatus.OK)
    @RequestMapping(method = {RequestMethod.POST},
            value = {"/updateMetrics"},
            produces = {"application/json", "text/plain"})
    public void updateMetrics(@RequestBody ProducerMetric metric) {
        log.debug("-->updateMetrics");
        this.calculateMetric.upsertMetrics(metric);
    }


    @ResponseStatus(HttpStatus.OK)
    @RequestMapping(method = {RequestMethod.GET},
            value = {"/AllProccessData/{workspaceId}"},
            produces = {"application/json", "text/plain"})
    public Long getAllProccessDataByWorkspaceId(@PathVariable String workspaceId) {
        log.debug("-->getAllProccessDataByWorkspaceId");
        Long dashboardMetrics = this.calculateMetric.getTotalProccessData(workspaceId);
        return dashboardMetrics;
    }


    @ResponseStatus(HttpStatus.OK)
    @RequestMapping(method = {RequestMethod.GET},
            value = {"/workspaceIdAndDateAndTopicNameSummary/{workspaceId}"},
            produces = {"application/json", "text/plain"})
    public DashboardTopicMetric getMetricsByWorkspaceIdAndDateAndTopicName(
            @PathVariable String workspaceId,
            @RequestParam("topicName") String topicName,
            @RequestParam("initDate") String initDate,
            @RequestParam("endDate") String endDate) throws ParseException {
        log.info("-->getMetricsByWorkspaceIdAndDateAndTopicName");
        return  this.calculateMetric.getMetricsByWorkspaceIdAndDateAndTopicName(workspaceId, topicName, initDate, endDate);
    }

    @ResponseStatus(HttpStatus.OK)
    @RequestMapping(method = {RequestMethod.GET},
            value = {"/workspaceIdAndDateEveryOne/{workspaceId}"},
            produces = {"application/json", "text/plain"})
    public DashboardMetricsDto allMetricsByWorkspaceIdAndDateRange(
            @PathVariable String workspaceId,
            @RequestParam("initDate") String initDate,
            @RequestParam("endDate") String endDate) throws ParseException {
        log.info("-->allMetricsByWorkspaceIdAndDateRange");
        return  this.calculateMetric.allMetricsByWorkspaceIdAndDateRange(workspaceId, initDate, endDate);
    }


    @ResponseStatus(HttpStatus.OK)
    @RequestMapping(method = {RequestMethod.GET},
            value = {"/workspaceIdAndTopicNameDateEveryOne/{workspaceId}"},
            produces = {"application/json", "text/plain"})
    public DashboardTopicMetricsDto allByWorkspaceIdTopicNameAndDateRange(
            @PathVariable String workspaceId,
            @RequestParam String topicName,
            @RequestParam("initDate") String initDate,
            @RequestParam("endDate") String endDate) throws ParseException {
        log.info("-->allByWorkspaceIdTopicNameAndDateRange");
        return  this.calculateMetric.allByWorkspaceIdTopicNameAndDateRange(workspaceId, topicName,initDate, endDate);
    }

    @GetMapping("/connector-metrics")
    public ResponseEntity<?> getConnectorMetrics(
            @RequestParam String workspaceId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate) {
        List<ConnectorMetric> metrics = calculateMetric.getConnectorMetrics(workspaceId, startDate, endDate);

        if(metrics!= null){
            return ResponseEntity.ok(metrics);
        } else {
            return new ResponseEntity<String>("Not Found", HttpStatus.NOT_FOUND);
        }
    }
}