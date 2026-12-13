package com.bit.backend.entities;

import jakarta.persistence.*;
import org.springframework.data.domain.Auditable;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// the unit of work a collector does (Module 13)
@Entity
@Table(name = "collection_job")
public class CollectionJobEntity extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "job_code")
    private String jobCode;

    // Request or Report
    @Column(name = "source_type", nullable = false)
    private String sourceType;

    // set when the job comes from a collection request
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "request_id")
    private CollectionRequestEntity request;

    // set when the job comes from a garbage report (foreign key added in Module 10)
    @Column(name = "report_id")
    private Long reportId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "zone_id", nullable = false)
    private ServiceZoneEntity zone;

    // Primary (most hazardous) waste type
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "waste_type_id", nullable = false)
    private WasteTypeEntity wasteType;

    @Column(name = "latitude", precision = 10, scale = 7)
    private BigDecimal latitude;

    @Column(name = "longitude", precision = 10, scale = 7)
    private BigDecimal longitude;

    @Column(name = "address_text")
    private String addressText;

    // Low, Normal, High or Urgent
    @Column(name = "priority", nullable = false)
    private String priority;

    @Column(name = "scheduled_at", nullable = false)
    private LocalDateTime scheduledAt;

    // Deadline: scheduledAt plus a window by priority
    @Column(name = "due_at", nullable = false)
    private LocalDateTime dueAt;

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    // Empty until a collector accepts or the admin assigns
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "collector_id")
    private CollectorEntity collector;

    // Open, Offered, Accepted, In Progress, Completed, Cancelled or Overdue
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "status_id", nullable = false)
    private StatusEntity status;

    public CollectionJobEntity() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getJobCode() { return jobCode; }
    public void setJobCode(String jobCode) { this.jobCode = jobCode; }
    public String getSourceType() { return sourceType; }
    public void setSourceType(String sourceType) { this.sourceType = sourceType; }
    public CollectionRequestEntity getRequest() { return request; }
    public void setRequest(CollectionRequestEntity request) { this.request = request; }
    public Long getReportId() { return reportId; }
    public void setReportId(Long reportId) { this.reportId = reportId; }
    public ServiceZoneEntity getZone() { return zone; }
    public void setZone(ServiceZoneEntity zone) { this.zone = zone; }
    public WasteTypeEntity getWasteType() { return wasteType; }
    public void setWasteType(WasteTypeEntity wasteType) { this.wasteType = wasteType; }
    public BigDecimal getLatitude() { return latitude; }
    public void setLatitude(BigDecimal latitude) { this.latitude = latitude; }
    public BigDecimal getLongitude() { return longitude; }
    public void setLongitude(BigDecimal longitude) { this.longitude = longitude; }
    public String getAddressText() { return addressText; }
    public void setAddressText(String addressText) { this.addressText = addressText; }
    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }
    public LocalDateTime getScheduledAt() { return scheduledAt; }
    public void setScheduledAt(LocalDateTime scheduledAt) { this.scheduledAt = scheduledAt; }
    public LocalDateTime getDueAt() { return dueAt; }
    public void setDueAt(LocalDateTime dueAt) { this.dueAt = dueAt; }
    public LocalDateTime getStartedAt() { return startedAt; }
    public void setStartedAt(LocalDateTime startedAt) { this.startedAt = startedAt; }
    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }
    public CollectorEntity getCollector() { return collector; }
    public void setCollector(CollectorEntity collector) { this.collector = collector; }
    public StatusEntity getStatus() { return status; }
    public void setStatus(StatusEntity status) { this.status = status; }

}
