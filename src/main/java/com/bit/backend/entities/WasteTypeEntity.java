package com.bit.backend.entities;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

/** Waste type management */
@Entity@Table(name = "waste_type")
public class WasteTypeEntity extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "type_name", nullable = false, unique = true)
    private String typeName;

    @Column(name = "description")
    private String description;

    // Low, Medium, or High
    @Column(name = "hazard_level", nullable = false)
    private String hazardLevel;

    // true when only licensed collectors may handle this waste
    @Column(name = "requires_special_license", nullable = false)
    private boolean requiresSpecialLicense;

    // INVERSE RELATIONSHIP
    @ManyToMany(mappedBy = "wasteTypes", fetch = FetchType.LAZY)
    private Set<CollectorEntity> collectors = new HashSet<>();

    public WasteTypeEntity() {}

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

    // ADDED GETTER AND SETTER FOR COLLECTORS
    public Set<CollectorEntity> getCollectors() { return collectors; }
    public void setCollectors(Set<CollectorEntity> collectors) { this.collectors = collectors; }
}
