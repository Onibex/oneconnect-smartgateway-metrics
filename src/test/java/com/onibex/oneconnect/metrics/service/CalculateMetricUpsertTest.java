/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Metrics.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.metrics.service;

import com.onibex.oneconnect.metrics.domain.dto.ProducerMetric;
import com.onibex.oneconnect.metrics.model.entity.Metric;
import com.onibex.oneconnect.metrics.model.entity.TopicMetric;
import com.onibex.oneconnect.metrics.model.repository.ConnectorsRepository;
import com.onibex.oneconnect.metrics.model.repository.MetricRepository;
import com.onibex.oneconnect.metrics.model.repository.TopicMetricRepository;
import com.onibex.oneconnect.metrics.model.repository.WorkspaceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Modifier;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

/**
 * The upserts must hand the report to the atomic query of the repository (C12) and must not
 * read the row and save it from Java, which is what caused the race.
 * The SQL itself is tested against MariaDB with practica/fixes/probar-metrics-v2.sh.
 */
@ExtendWith(MockitoExtension.class)
class CalculateMetricUpsertTest {

    private static final String WS = "ws-1";
    private static final String DAY = "2026-11-30";

    @Mock private MetricRepository metricRepository;
    @Mock private TopicMetricRepository topicMetricRepository;
    @Mock private ConnectorsRepository connectorsRepository;
    @Mock private WorkspaceRepository workspaceRepository;

    @InjectMocks private CalculateMetric calculateMetric;

    @Test
    void producerMetricUsesAtomicUpsertWithServerTime() {
        ProducerMetric report = new ProducerMetric();
        report.setWorkspaceId(WS);
        report.setCreatedDate(DAY);
        report.setRequests(3L);
        report.setProcessedData(7L);
        report.setApiErrorRate(1L);
        report.setApisAvgLatency(40L);
        report.setLastUpdateTs(new Date(0)); // ignored, as before: the server time is used

        Date before = new Date();
        calculateMetric.upsertMetrics(report);
        Date after = new Date();

        ArgumentCaptor<Date> ts = ArgumentCaptor.forClass(Date.class);
        verify(metricRepository).upsertAddingMetric(eq(WS), eq(DAY), eq(3L), eq(7L), eq(1L), eq(40L), ts.capture());
        assertNotNull(ts.getValue());
        assertFalse(ts.getValue().before(before));
        assertFalse(ts.getValue().after(after));
        verifyNoMoreInteractions(metricRepository);
    }

    @Test
    void metricUsesAtomicUpsertWithReportTime() {
        Date reportTs = new Date(1_700_000_000_000L);
        Metric report = metric(2L, 5L, 0L, 30L, reportTs);

        calculateMetric.upsertMetrics(report);

        verify(metricRepository).upsertAddingMetric(WS, DAY, 2L, 5L, 0L, 30L, reportTs);
        verifyNoMoreInteractions(metricRepository);
    }

    @Test
    void metricWithoutTimeKeepsNullTime() {
        Metric report = metric(1L, 1L, 0L, 10L, null);

        calculateMetric.upsertMetrics(report);

        verify(metricRepository).upsertAddingMetric(eq(WS), eq(DAY), eq(1L), eq(1L), eq(0L), eq(10L), isNull());
        verifyNoMoreInteractions(metricRepository);
    }

    @Test
    void metricListCallsAtomicUpsertOncePerItem() {
        calculateMetric.upsertMetricsList(List.of(metric(1L, 1L, 0L, 10L, null), metric(2L, 2L, 0L, 20L, null)));

        verify(metricRepository, times(2)).upsertAddingMetric(eq(WS), eq(DAY), any(), any(), any(), any(), any());
        verifyNoMoreInteractions(metricRepository);
    }

    @Test
    void topicMetricUsesAtomicUpsert() {
        Date reportTs = new Date(1_700_000_000_000L);
        TopicMetric report = topicMetric("topic-a", 4L, 1L, reportTs);

        calculateMetric.upsertTopicMetrics(report);

        verify(topicMetricRepository).upsertAddingTopicMetric(WS, DAY, "topic-a", 4L, 1L, reportTs);
        verifyNoMoreInteractions(topicMetricRepository);
    }

    @Test
    void topicMetricListCallsAtomicUpsertOncePerItem() {
        calculateMetric.upsertTopicMetricsList(List.of(
                topicMetric("topic-a", 1L, 0L, null),
                topicMetric("topic-b", 2L, 0L, null)));

        verify(topicMetricRepository).upsertAddingTopicMetric(WS, DAY, "topic-a", 1L, 0L, null);
        verify(topicMetricRepository).upsertAddingTopicMetric(WS, DAY, "topic-b", 2L, 0L, null);
        verifyNoMoreInteractions(topicMetricRepository);
    }

    @Test
    void producerUpsertIsNoLongerSynchronized() throws NoSuchMethodException {
        int modifiers = CalculateMetric.class.getMethod("upsertMetrics", ProducerMetric.class).getModifiers();
        assertFalse(Modifier.isSynchronized(modifiers));
    }

    private static Metric metric(Long requests, Long processed, Long errors, Long latency, Date ts) {
        Metric m = new Metric();
        m.setWorkspaceId(WS);
        m.setCreatedDate(DAY);
        m.setRequests(requests);
        m.setProcessedData(processed);
        m.setApiErrorRate(errors);
        m.setApisAvgLatency(latency);
        m.setLastUpdateTs(ts);
        return m;
    }

    private static TopicMetric topicMetric(String topic, Long processed, Long errors, Date ts) {
        TopicMetric t = new TopicMetric();
        t.setWorkspaceId(WS);
        t.setCreatedDate(DAY);
        t.setTopicName(topic);
        t.setMessageProcessed(processed);
        t.setMessageErrors(errors);
        t.setLastUpdateDateTs(ts);
        return t;
    }
}
