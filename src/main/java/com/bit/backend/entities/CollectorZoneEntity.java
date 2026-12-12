package com.bit.backend.entities;

import jakarta.persistence.*;

/* Link row
* one collector covers one service zone (many-to-many)
*/
@Entity
@Table(name = "collector_zone")
public class CollectorZoneEntity extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "collector_id", nullable = false)
    private CollectorEntity collector;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "zone_id", nullable = false)
    private ServiceZoneEntity zone;

    public CollectorZoneEntity() {}


    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public CollectorEntity getCollector() { return collector; }
    public void setCollector(CollectorEntity collector) { this.collector = collector; }
    public ServiceZoneEntity getZone() { return zone; }
    public void setZone(ServiceZoneEntity zone) { this.zone = zone; }

}
