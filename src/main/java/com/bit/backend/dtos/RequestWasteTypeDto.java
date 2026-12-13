package com.bit.backend.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;

/** JSON shape for a request's waste type
 * Send wasteTypeId and approxBags when adding
 */
public class RequestWasteTypeDto {

    private Long id;
    private Long requestId;
    private Long wasteTypeId;
    private Integer approxBags;                 // rough number of bags, 1 to 1000

    // Returned only, for display
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String typeName;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String hazardLevel;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private boolean requiresSpecialLicense;

    public RequestWasteTypeDto() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getRequestId() { return requestId; }
    public void setRequestId(Long requestId) { this.requestId = requestId; }
    public Long getWasteTypeId() { return wasteTypeId; }
    public void setWasteTypeId(Long wasteTypeId) { this.wasteTypeId = wasteTypeId; }
    public Integer getApproxBags() { return approxBags; }
    public void setApproxBags(Integer approxBags) { this.approxBags = approxBags; }
    public String getTypeName() { return typeName; }
    public void setTypeName(String typeName) { this.typeName = typeName; }
    public String getHazardLevel() { return hazardLevel; }
    public void setHazardLevel(String hazardLevel) { this.hazardLevel = hazardLevel; }
    public boolean isRequiresSpecialLicense() { return requiresSpecialLicense; }
    public void setRequiresSpecialLicense(boolean requiresSpecialLicense) { this.requiresSpecialLicense = requiresSpecialLicense; }
}
