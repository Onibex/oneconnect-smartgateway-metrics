/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Metrics.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.metrics.service;

import com.onibex.oneconnect.metrics.domain.dto.*;
import com.onibex.oneconnect.metrics.model.entity.Metric;
import com.onibex.oneconnect.metrics.model.entity.TopicMetric;
import com.onibex.oneconnect.metrics.model.repository.ConnectorsRepository;
import com.onibex.oneconnect.metrics.model.repository.MetricRepository;
import com.onibex.oneconnect.metrics.model.repository.TopicMetricRepository;
import com.onibex.oneconnect.metrics.model.repository.WorkspaceRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class CalculateMetric {


    MetricRepository metricRepository;

    TopicMetricRepository topicMetricRepository;
    ConnectorsRepository connectorsRepository;
    WorkspaceRepository workspaceRepository;

    private Logger log = LoggerFactory.getLogger(CalculateMetric.class);
    private static final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

    @Autowired
    public CalculateMetric(MetricRepository metricRepository,
                           TopicMetricRepository topicMetricRepository,
                           ConnectorsRepository connectorsRepository,
                           WorkspaceRepository workspaceRepository){
        this.metricRepository = metricRepository;
        this.topicMetricRepository = topicMetricRepository;
        this.connectorsRepository = connectorsRepository;
        this.workspaceRepository = workspaceRepository;
    }

    public DashboardMetrics getTotalDashboardMetrics(String workspaceId){
        DashboardMetrics dashboardMetrics = new DashboardMetrics();
        MetricRepository.DashboardMetricsProjection dashboardMetricsDB =
                this.metricRepository.getMetricsSummaryByWorkspaceId(workspaceId);

        List<TopicMetricRepository.DashboardTopicMetricProjection> dashboardTopicMetricListDB =
                this.topicMetricRepository.getMetricsSummaryByWorkspaceId(workspaceId);

        if(dashboardMetricsDB!=null){
            dashboardMetrics.setWorkspaceId(workspaceId);
            dashboardMetrics.setRequests(dashboardMetricsDB.getRequests());
            dashboardMetrics.setApiErrorRate(dashboardMetricsDB.getApiErrorRate());
            dashboardMetrics.setProcessedData(dashboardMetricsDB.getProcessedData());
            if(dashboardMetricsDB.getApiAvgLatency()!=null){
                dashboardMetrics.setApiAvgLatency(dashboardMetricsDB.getApiAvgLatency().longValue());
            }

            Long totalTopicRequest = 0L;
            if(dashboardTopicMetricListDB!=null){
                for(TopicMetricRepository.DashboardTopicMetricProjection dashboardTopicMetricProjection: dashboardTopicMetricListDB){
                    DashboardTopicMetric dashboardTopicMetric = new DashboardTopicMetric();
                    dashboardTopicMetric.setTopicName(dashboardTopicMetricProjection.getTopicName());
                    dashboardTopicMetric.setProcessed(dashboardTopicMetricProjection.getProcessed());
                    dashboardTopicMetric.setErrors(dashboardTopicMetricProjection.getErrors());
                    dashboardTopicMetric.setLastUpdate(dashboardTopicMetricProjection.getLastUpdate());
                    if(dashboardTopicMetricProjection.getProcessed()!=null){
                        totalTopicRequest+= dashboardTopicMetricProjection.getProcessed();
                    }
                    dashboardMetrics.getDashboardTopicMetrics().add(dashboardTopicMetric);
                }
            }

            dashboardMetrics.setRowsIngested(totalTopicRequest);
        }

        return dashboardMetrics;
    }

    public DashboardMetrics getActualMetrics(String workspaceId){
        DashboardMetrics dashboardMetrics;
        LocalDate today = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        String todayString = today.format(formatter);
        dashboardMetrics = getMetricsByWorkspaceAndDate(workspaceId, todayString);
        return dashboardMetrics;
    }

    public DashboardMetrics getMetricsByWorkspaceAndDate(String workspaceId, String dateSting){
        DashboardMetrics dashboardMetrics = new DashboardMetrics();

        Metric metric = metricRepository.findMetricByWorkspaceIdAndCreatedDate(workspaceId, dateSting);
        List<TopicMetric> topicMetrics = topicMetricRepository.findByWorkspaceIdAndCreatedDateEquals(workspaceId, dateSting);
        populateDashboardMetric(dashboardMetrics, metric);

        for(TopicMetric topicMetric: topicMetrics){
            DashboardTopicMetric dashboardTopicMetric = new DashboardTopicMetric();
            dashboardTopicMetric.setTopicName(topicMetric.getTopicName());
            dashboardTopicMetric.setProcessed(topicMetric.getMessageProcessed());
            dashboardTopicMetric.setErrors(topicMetric.getMessageErrors());
            dashboardTopicMetric.setLastUpdate(topicMetric.getLastUpdateDateTs());
            dashboardMetrics.getDashboardTopicMetrics().add(dashboardTopicMetric);
        }
        return dashboardMetrics;
    }

    public void upsertMetrics(Metric metric){
        Metric metricDB = metricRepository
                .findMetricByWorkspaceIdAndCreatedDate(metric.getWorkspaceId(),
                        metric.getCreatedDate());

        if(metricDB!=null){
            long requests= metricDB.getRequests()+metric.getRequests();
            long processed = metricDB.getProcessedData()
                    +metric.getProcessedData();
            long errors = metricDB.getApiErrorRate()
                    +metric.getApiErrorRate();

            metric.setRequests(requests);
            metric.setProcessedData(processed);
            metric.setApiErrorRate(errors);

            long latency = metricDB.getApisAvgLatency();
            if(metric.getRequests()>=1){
                //cambio... no realizar divisiones
                //latency = (metricDB.getApisAvgLatency()+ metric.getApisAvgLatency())/2;
                latency = (metricDB.getApisAvgLatency()+metric.getApisAvgLatency());
            }
            metric.setApisAvgLatency(latency);
        }

        metricRepository.save(metric);
    }

    public void upsertMetricsList(List<Metric> metricList){
        for(Metric metric: metricList){
            upsertMetrics(metric);
        }
    }

    public void upsertTopicMetricsList(List<TopicMetric> topicMetricList){
        for(TopicMetric topicMetric: topicMetricList) {
            upsertTopicMetrics(topicMetric);
        }
    }
    public void upsertTopicMetrics(TopicMetric topicMetric){
        List<TopicMetric> topicMetricDBList = topicMetricRepository
                .findByWorkspaceIdAndCreatedDateAndTopicNameEquals(topicMetric.getWorkspaceId(),
                        topicMetric.getCreatedDate(),
                        topicMetric.getTopicName());

        if(topicMetricDBList!=null && !topicMetricDBList.isEmpty()){
            long processed = topicMetricDBList.get(0).getMessageProcessed()
                    +topicMetric.getMessageProcessed();
            long errors = topicMetricDBList.get(0).getMessageErrors()
                    +topicMetric.getMessageErrors();
            topicMetric.setMessageProcessed(processed);
            topicMetric.setMessageErrors(errors);
        }

        topicMetricRepository.save(topicMetric);
    }
    private void populateDashboardMetric(DashboardMetrics dashboardMetrics, final Metric metric){
        dashboardMetrics.setRequests(metric.getRequests());
        dashboardMetrics.setProcessedData(metric.getProcessedData());
        dashboardMetrics.setApiAvgLatency(metric.getApisAvgLatency());
        dashboardMetrics.setApiErrorRate(metric.getApiErrorRate());
    }


    public DashboardMetricsRangeDate getMetricsByWorkspaceIdAndDateRange(String workspaceId, String initDate, String endDate) throws ParseException {
        DashboardMetricsRangeDate dashboardMetrics = new DashboardMetricsRangeDate();

        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        MetricRepository.DashboardMetricsDateRange dashboardMetricsDateRange = metricRepository.findAllByWorkspaceIdAndLastUpdateTsBetween(
                workspaceId,
                format.parse(initDate+ " 00:00:00"),
                format.parse(endDate + " 23:59:59"));


        dashboardMetrics.setWorkspaceId(dashboardMetricsDateRange.getWorkspaceId());
        dashboardMetrics.setRequests(dashboardMetricsDateRange.getRequests());
        dashboardMetrics.setProcessedData(dashboardMetricsDateRange.getProcessedData());
        dashboardMetrics.setApiErrorRate(dashboardMetricsDateRange.getApiErrorRate());
        dashboardMetrics.setNumberRows(dashboardMetricsDateRange.getNumberRows());

        return dashboardMetrics;
    }

    public DashboardTopicMetrics getMetricsByWorkspaceIdAndDateAndTopicName(
            String workspaceId,
            String initDate,
            String endDate) throws ParseException {
        DashboardTopicMetrics dashboardMetrics = new DashboardTopicMetrics();

        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        List<TopicMetricRepository.DashboardTopicMetric> dashboardMetricsDateTopics = topicMetricRepository.getAllByWorkspaceIdAndLastUpdateTsBetween(
                workspaceId,
                format.parse(initDate+ " 00:00:00"),
                format.parse(endDate + " 23:59:59"));

        for(TopicMetricRepository.DashboardTopicMetric dashboardMetricsDateTopic : dashboardMetricsDateTopics ){
            DashboardTopicMetric dashboardTopicMetric = new DashboardTopicMetric();
            dashboardTopicMetric.setWorkspaceId(dashboardMetricsDateTopic.getWorkspaceId());
            dashboardTopicMetric.setTopicName(dashboardMetricsDateTopic.getTopicName());
            dashboardTopicMetric.setProcessed(dashboardMetricsDateTopic.getProcessed());
            dashboardTopicMetric.setErrors(dashboardMetricsDateTopic.getErrors());
            dashboardTopicMetric.setLastUpdate(dashboardMetricsDateTopic.getLastUpdate());
            dashboardMetrics.getDashboardTopicMetrics().add(dashboardTopicMetric);
        }

        return dashboardMetrics;
    }

    public DashboardTopicMetrics getAllByLastUpdate(String initDate, String endDate) throws ParseException {
        DashboardTopicMetrics dashboardMetrics = new DashboardTopicMetrics();

        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        List<TopicMetric> topicMetrics = topicMetricRepository.findAllByLastUpdateDateTsBetween(
                format.parse(initDate+ " 00:00:00"),
                format.parse(endDate + " 23:59:59")
        );

        for(TopicMetric topicMetric: topicMetrics){
            DashboardTopicMetric dashboardTopicMetric = new DashboardTopicMetric();
            dashboardTopicMetric.setTopicName(topicMetric.getTopicName());
            dashboardTopicMetric.setProcessed(topicMetric.getMessageProcessed());
            dashboardTopicMetric.setErrors(topicMetric.getMessageErrors());
            dashboardTopicMetric.setLastUpdate(topicMetric.getLastUpdateDateTs());
            dashboardMetrics.getDashboardTopicMetrics().add(dashboardTopicMetric);
        }
        return dashboardMetrics;
    }

    public Long getTotalProccessData(String workspaceId){
        DashboardMetrics dashboardMetrics = new DashboardMetrics();
        MetricRepository.DashboardMetricsProjection dashboardMetricsDB =
                this.metricRepository.getProcessedDataSummaryByWorkspaceId(workspaceId);


        if(dashboardMetricsDB!=null){
            dashboardMetrics.setProcessedData(dashboardMetricsDB.getProcessedData());
        }
        return dashboardMetrics.getProcessedData();
    }

    public DashboardTopicMetric getMetricsByWorkspaceIdAndDateAndTopicName(String workspaceId,String topicName, String initDate, String endDate) throws ParseException {
        DashboardTopicMetric dashboardMetrics = new DashboardTopicMetric();

        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        TopicMetricRepository.DashboardTopicMetric dashboardMetricsDateTopic = topicMetricRepository.getAllByWorkspaceIdAndTopicNameAndLastUpdateTsBetween(
                workspaceId,
                topicName,
                format.parse(initDate+ " 00:00:00"),
                format.parse(endDate + " 23:59:59"));

        dashboardMetrics.setWorkspaceId(dashboardMetricsDateTopic.getWorkspaceId());
        dashboardMetrics.setTopicName(dashboardMetricsDateTopic.getTopicName());
        dashboardMetrics.setProcessed(dashboardMetricsDateTopic.getProcessed());
        dashboardMetrics.setErrors(dashboardMetricsDateTopic.getErrors());
        dashboardMetrics.setLastUpdate(dashboardMetricsDateTopic.getLastUpdate());

        return dashboardMetrics;
    }

    public DashboardMetricsDto allMetricsByWorkspaceIdAndDateRange(String workspaceId, String initDate, String endDate) throws ParseException {
        DashboardMetricsDto dashboardMetricIn = new DashboardMetricsDto();

        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        List<Metric> metricsRange = metricRepository.getAllByWorkspaceIdAndLastUpdateTsBetween(
                workspaceId,
                format.parse(initDate+ " 00:00:00"),
                format.parse(endDate + " 23:59:59")
        );

        for(Metric metric: metricsRange){
            DashboardMetricsResponse dashboardMetric = new DashboardMetricsResponse();
            dashboardMetric.setRequests(metric.getRequests());
            dashboardMetric.setProcessedData(metric.getProcessedData());
            dashboardMetric.setApiErrorRate(metric.getApiErrorRate());
            dashboardMetric.setLastUpdateTs(metric.getLastUpdateTs());
            dashboardMetric.setWorkspaceId(metric.getWorkspaceId());
            dashboardMetricIn.getDashboardMetrics().add(dashboardMetric);
        }
        return dashboardMetricIn;
    }

    public DashboardTopicMetricsDto allByWorkspaceIdTopicNameAndDateRange(String workspaceId, String topicName, String initDate, String endDate) throws ParseException {
        DashboardTopicMetricsDto dashboardMetrics = new DashboardTopicMetricsDto();

        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        List<TopicMetric> topicMetricsRange = topicMetricRepository.findAllByWorkspaceIdAndTopicNameAndLastUpdateDateTsBetween(
                workspaceId,
                topicName,
                format.parse(initDate+ " 00:00:00"),
                format.parse(endDate + " 23:59:59")
        );

        for(TopicMetric topicMetric: topicMetricsRange){
            DashboardTopicMetricsResponse dashboardTopicMetric = new DashboardTopicMetricsResponse();
            dashboardTopicMetric.setTopicName(topicMetric.getTopicName());
            dashboardTopicMetric.setWorkspaceId(topicMetric.getWorkspaceId());
            dashboardTopicMetric.setProcessed(topicMetric.getMessageProcessed());
            dashboardTopicMetric.setLastUpdate(topicMetric.getLastUpdateDateTs());
            dashboardMetrics.getDashboardTopicMetricsRows().add(dashboardTopicMetric);
        }
        return dashboardMetrics;
    }

    @Transactional
    public synchronized void upsertMetrics(ProducerMetric metric){
        Metric metricDB = metricRepository
                .findMetricByWorkspaceIdAndCreatedDate(metric.getWorkspaceId(),
                        metric.getCreatedDate());

        if(metricDB!=null){
            long requests= metricDB.getRequests()+metric.getRequests();
            long processed = metricDB.getProcessedData()
                    +metric.getProcessedData();
            long errors = metricDB.getApiErrorRate()
                    +metric.getApiErrorRate();

            metric.setRequests(requests);
            metric.setProcessedData(processed);
            metric.setApiErrorRate(errors);

            long latency = metricDB.getApisAvgLatency();
            if(metric.getRequests()>=1){
                //cambio... no realizar divisiones
                //latency = (metricDB.getApisAvgLatency()+ metric.getApisAvgLatency())/2;
                latency = (metricDB.getApisAvgLatency()+metric.getApisAvgLatency());
            }
            metric.setApisAvgLatency(latency);
        }

        Metric metricDBPersist = new Metric();
        metricDBPersist.setWorkspaceId(metric.getWorkspaceId());
        metricDBPersist.setCreatedDate(metric.getCreatedDate());
        metricDBPersist.setRequests(metric.getRequests());
        metricDBPersist.setProcessedData(metric.getProcessedData());
        metricDBPersist.setApiErrorRate(metric.getApiErrorRate());
        metricDBPersist.setApisAvgLatency(metric.getApisAvgLatency());

        metricDBPersist.setLastUpdateTs(new Date());

        metricRepository.saveAndFlush(metricDBPersist);
    }


    public List<ConnectorMetric> getConnectorMetrics(String workspaceId, Date startDate, Date endDate) {

        String topicNamePart = workspaceRepository.findByWorkspaceId(workspaceId);

        List<Object[]> results = connectorsRepository.findBySearchAndTimeStamp(topicNamePart, startDate, endDate);

        List<ConnectorMetric> metrics = new ArrayList<>();

        for (Object[] result : results) {
            if (result.length == 4) {
                ConnectorMetric metric = new ConnectorMetric();
                metric.setConnectorName((String) result[0]);
                metric.setRestartConnector(((Number) result[1]).longValue());
                metric.setTaskState((String) result[2]);

                metric.setTimeStamp((Date) result[3]);

                metrics.add(metric);
            }
        }
        return metrics;
    }


}