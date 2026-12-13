package com.bit.backend.dtos;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** JSON shape for collection jobs
 * Only priority, scheduledAt and collectorId are read from the client
 */
public class CollectionJobDto {

    private Long id;
    private String jobCode;
    private String sourceType;                 // Request or Report
    private Long requestId;
    private String requestCode;
    private String customerName;
    private BigDecimal estimatedWeightKg;      // load of the request
    private Long reportId;
    private Long zoneId;
    private String zoneName;
    private Long wasteTypeId;                  // primary waste type
    private String wasteTypeName;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String addressText;
    private String priority;                   // Low, Normal, High, Urgent
    private LocalDateTime scheduledAt;         // 2027-03-01T09:00:00
    private LocalDateTime dueAt;               // deadline
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private Long collectorId;                  // used when assigning
    private String collectorName;
    private StatusDto status;

    public CollectionJobDto() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getJobCode() { return jobCode; }
    public void setJobCode(String jobCode) { this.jobCode = jobCode; }
    public String getSourceType() { return sourceType; }
    public void setSourceType(String sourceType) { this.sourceType = sourceType; }
    public Long getRequestId() { return requestId; }
    public void setRequestId(Long requestId) { this.requestId = requestId; }
    public String getRequestCode() { return requestCode; }
    public void setRequestCode(String requestCode) { this.requestCode = requestCode; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public BigDecimal getEstimatedWeightKg() { return estimatedWeightKg; }
    public void setEstimatedWeightKg(BigDecimal estimatedWeightKg) { this.estimatedWeightKg = estimatedWeightKg; }
    public Long getReportId() { return reportId; }
    public void setReportId(Long reportId) { this.reportId = reportId; }
    public Long getZoneId() { return zoneId; }
    public void setZoneId(Long zoneId) { this.zoneId = zoneId; }
    public String getZoneName() { return zoneName; }
    public void setZoneName(String zoneName) { this.zoneName = zoneName; }
    public Long getWasteTypeId() { return wasteTypeId; }
    public void setWasteTypeId(Long wasteTypeId) { this.wasteTypeId = wasteTypeId; }
    public String getWasteTypeName() { return wasteTypeName; }
    public void setWasteTypeName(String wasteTypeName) { this.wasteTypeName = wasteTypeName; }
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
    public Long getCollectorId() { return collectorId; }
    public void setCollectorId(Long collectorId) { this.collectorId = collectorId; }
    public String getCollectorName() { return collectorName; }
    public void setCollectorName(String collectorName) { this.collectorName = collectorName; }
    public StatusDto getStatus() { return status; }
    public void setStatus(StatusDto status) { this.status = status; }
}
