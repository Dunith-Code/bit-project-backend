package com.bit.backend.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;

/** JSON shape for a collector's waste type
 * Only wasteTypeId is needed when adding
 */
public class CollectorWasteTypeDto {

    private Long id;
    private Long collectorId;
    private Long wasteTypeId;

    // Returned only, for display
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String typeName;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String hazardLevel;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private boolean requiresSpecialLicense;

    public CollectorWasteTypeDto() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getCollectorId() { return collectorId; }
    public void setCollectorId(Long collectorId) { this.collectorId = collectorId; }
    public Long getWasteTypeId() { return wasteTypeId; }
    public void setWasteTypeId(Long wasteTypeId) { this.wasteTypeId = wasteTypeId; }
    public String getTypeName() { return typeName; }
    public void setTypeName(String typeName) { this.typeName = typeName; }
    public String getHazardLevel() { return hazardLevel; }
    public void setHazardLevel(String hazardLevel) { this.hazardLevel = hazardLevel; }
    public boolean isRequiresSpecialLicense() { return requiresSpecialLicense; }
    public void setRequiresSpecialLicense(boolean requiresSpecialLicense) { this.requiresSpecialLicense = requiresSpecialLicense; }
}
