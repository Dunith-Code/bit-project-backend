package com.bit.backend.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;

/** JSON shape for a collector's zone
 * Only zoneId is needed when adding
 */
public class CollectorZoneDto {
    private Long id;
    private Long collectorId;
    private Long zoneId;

    // returned only, for display
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String zoneCode;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String zoneName;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String city;

    public CollectorZoneDto() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getCollectorId() { return collectorId; }
    public void setCollectorId(Long collectorId) { this.collectorId = collectorId; }
    public Long getZoneId() { return zoneId; }
    public void setZoneId(Long zoneId) { this.zoneId = zoneId; }
    public String getZoneCode() { return zoneCode; }
    public void setZoneCode(String zoneCode) { this.zoneCode = zoneCode; }
    public String getZoneName() { return zoneName; }
    public void setZoneName(String zoneName) { this.zoneName = zoneName; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
}
