package com.bit.backend.dtos;

public class WasteTypeDto {
    private Long id;
    private String typeName;
    private String description;
    private String hazardLevel;         // Low, Medium, High
    private boolean requiresSpecialLicense;

    public WasteTypeDto() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTypeName() { return typeName; }
    public void setTypeName(String typeName) { this.typeName = typeName; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getHazardLevel() { return hazardLevel; }
    public void setHazardLevel(String hazardLevel) { this.hazardLevel = hazardLevel; }
    public boolean isRequiresSpecialLicense() { return requiresSpecialLicense; }
    public void setRequiresSpecialLicense(boolean requiresSpecialLicense) { this.requiresSpecialLicense = requiresSpecialLicense; }
}
