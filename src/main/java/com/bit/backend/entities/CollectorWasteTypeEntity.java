package com.bit.backend.entities;

import jakarta.persistence.*;

/** Link row
 * one collector handles one waste type (many-to-many)
 */
@Entity
@Table(name = "collector_waste_type")
public class CollectorWasteTypeEntity extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "collector_id", nullable = false)
    private CollectorEntity collector;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "waste_type_id", nullable = false)
    private WasteTypeEntity wasteType;

    public CollectorWasteTypeEntity() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public CollectorEntity getCollector() { return collector; }
    public void setCollector(CollectorEntity collector) { this.collector = collector; }
    public WasteTypeEntity getWasteType() { return wasteType; }
    public void setWasteType(WasteTypeEntity wasteType) { this.wasteType = wasteType; }
}
