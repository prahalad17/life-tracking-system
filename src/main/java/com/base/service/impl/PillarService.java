package com.base.service.impl;

import com.base.dto.request.LifePillarRequest;
import com.base.dto.request.PillarMetricEntryRequest;
import com.base.dto.request.PillarMetricRequest;
import com.base.dto.response.LifePillarResponse;
import com.base.dto.response.PillarMetricEntryResponse;
import com.base.dto.response.PillarMetricResponse;
import com.base.entity.LifePillar;
import com.base.entity.PillarMetricDefinition;
import com.base.entity.PillarMetricEntry;
import com.base.enums.PillarMetricDataType;
import com.base.enums.RecordStatus;
import com.base.exception.DataConflictException;
import com.base.exception.ResourceNotFoundException;
import com.base.repository.LifePillarRepository;
import com.base.repository.PillarMetricDefinitionRepository;
import com.base.repository.PillarMetricEntryRepository;
import com.base.security.UserContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class PillarService {
    private final LifePillarRepository pillars;
    private final PillarMetricDefinitionRepository metrics;
    private final PillarMetricEntryRepository entries;
    private final UserContext users;

    public PillarService(LifePillarRepository pillars, PillarMetricDefinitionRepository metrics,
                         PillarMetricEntryRepository entries, UserContext users) {
        this.pillars = pillars;
        this.metrics = metrics;
        this.entries = entries;
        this.users = users;
    }

    @Transactional
    public LifePillarResponse create(LifePillarRequest request) {
        LifePillar pillar = pillars.save(new LifePillar(users.userId(), request.code(), request.name(), request.description(), request.icon(), request.displayOrder(), request.active()));
        return LifePillarResponse.from(pillar);
    }

    @Transactional(readOnly = true)
    public List<LifePillarResponse> list() {
        return pillars.findByUserIdOrderByDisplayOrderAscNameAsc(users.userId()).stream().map(LifePillarResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public LifePillar ownedPillar(UUID id) {
        return pillars.findByIdAndUserId(id, users.userId()).orElseThrow(() -> new ResourceNotFoundException("Life pillar not found"));
    }

    @Transactional(readOnly = true)
    public LifePillarResponse get(UUID id) { return LifePillarResponse.from(ownedPillar(id)); }

    @Transactional
    public LifePillarResponse update(UUID id, LifePillarRequest request) {
        LifePillar pillar = ownedPillar(id);
        DayEntryService.checkVersion(pillar.getVersion(), request.version());
        pillar.updateDetails(request.code(), request.name(), request.description(), request.icon(), request.displayOrder(), request.active());
        pillars.flush();
        return LifePillarResponse.from(pillar);
    }

    @Transactional
    public PillarMetricResponse createMetric(UUID pillarId, PillarMetricRequest request) {
        LifePillar pillar = ownedPillar(pillarId);
        if (!pillar.isActive()) throw new IllegalArgumentException("Metrics cannot be added under an inactive pillar");
        PillarMetricDefinition metric = metrics.save(new PillarMetricDefinition(users.userId(), pillar, request.name(), request.description(), request.unit(), request.dataType(), request.displayOrder(), request.active()));
        return PillarMetricResponse.from(metric);
    }

    @Transactional(readOnly = true)
    public List<PillarMetricResponse> listMetrics(UUID pillarId) {
        ownedPillar(pillarId);
        return metrics.findByUserIdAndPillar_IdOrderByDisplayOrderAscNameAsc(users.userId(), pillarId)
                .stream().map(PillarMetricResponse::from).toList();
    }

    @Transactional
    public PillarMetricResponse updateMetric(UUID metricId, PillarMetricRequest request) {
        PillarMetricDefinition metric = ownedMetric(metricId);
        DayEntryService.checkVersion(metric.getVersion(), request.version());
        if (metric.getDataType() != request.dataType() && entries.existsByUserIdAndMetric_Id(users.userId(), metricId)) {
            throw new DataConflictException("A metric data type cannot change after measurement history exists");
        }
        metric.updateDetails(metric.getPillar(), request.name(), request.description(), request.unit(), request.dataType(), request.displayOrder(), request.active());
        metrics.flush();
        return PillarMetricResponse.from(metric);
    }

    @Transactional
    public PillarMetricEntryResponse createEntry(UUID metricId, PillarMetricEntryRequest request) {
        PillarMetricDefinition metric = ownedMetric(metricId);
        if (!metric.isActive()) throw new IllegalArgumentException("Measurements cannot be added to a disabled metric");
        validateValue(metric.getDataType(), request.value());
        PillarMetricEntry entry = entries.save(new PillarMetricEntry(users.userId(), metric, request.value(), request.recordedAt(), request.notes()));
        return PillarMetricEntryResponse.from(entry);
    }

    @Transactional(readOnly = true)
    public PillarMetricEntryResponse latestEntry(UUID metricId) {
        ownedMetric(metricId);
        return entries.findFirstByUserIdAndMetric_IdAndRecordStatusOrderByRecordedAtDesc(users.userId(), metricId, RecordStatus.ACTIVE)
                .map(PillarMetricEntryResponse::from).orElseThrow(() -> new ResourceNotFoundException("Metric entry not found"));
    }

    @Transactional(readOnly = true)
    public Page<PillarMetricEntryResponse> history(UUID metricId, Instant from, Instant to, Pageable pageable) {
        ownedMetric(metricId);
        if ((from == null) != (to == null)) throw new IllegalArgumentException("from and to must be supplied together");
        if (from != null && to.isBefore(from)) throw new IllegalArgumentException("to must not precede from");
        Page<PillarMetricEntry> page = from == null
                ? entries.findByUserIdAndMetric_IdAndRecordStatusOrderByRecordedAtDesc(users.userId(), metricId, RecordStatus.ACTIVE, pageable)
                : entries.findByUserIdAndMetric_IdAndRecordStatusAndRecordedAtBetween(users.userId(), metricId, RecordStatus.ACTIVE, from, to, pageable);
        return page.map(PillarMetricEntryResponse::from);
    }

    @Transactional
    public PillarMetricEntryResponse updateEntry(UUID entryId, PillarMetricEntryRequest request) {
        PillarMetricEntry entry = entries.findByIdAndUserIdAndRecordStatus(entryId, users.userId(), RecordStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("Metric entry not found"));
        DayEntryService.checkVersion(entry.getVersion(), request.version());
        validateValue(entry.getMetric().getDataType(), request.value());
        entry.updateDetails(entry.getMetric(), request.value(), request.recordedAt(), request.notes());
        entries.flush();
        return PillarMetricEntryResponse.from(entry);
    }

    @Transactional
    public void deleteEntry(UUID entryId) {
        PillarMetricEntry entry = entries.findByIdAndUserIdAndRecordStatus(entryId, users.userId(), RecordStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("Metric entry not found"));
        entry.deactivate();
        entries.flush();
    }

    @Transactional(readOnly = true)
    public PillarMetricDefinition ownedMetric(UUID id) {
        return metrics.findByIdAndUserId(id, users.userId()).orElseThrow(() -> new ResourceNotFoundException("Pillar metric not found"));
    }

    private static void validateValue(PillarMetricDataType type, BigDecimal value) {
        if (type == PillarMetricDataType.INTEGER && value.stripTrailingZeros().scale() > 0) {
            throw new IllegalArgumentException("INTEGER metrics require a whole-number value");
        }
    }
}
