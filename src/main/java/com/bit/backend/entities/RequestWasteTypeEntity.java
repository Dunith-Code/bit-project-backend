package com.bit.backend.entities;

import jakarta.persistence.*;

// A waste type listed on a collection request, with a rough bag count
@Entity
@Table(name = "request_waste_type")
public class RequestWasteTypeEntity extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "request_id", nullable = false)
    private CollectionRequestEntity request;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "waste_type_id", nullable = false)
    private WasteTypeEntity wasteType;

    // Rough number of bags (optional)
    @Column(name = "approx_bags")
    private Integer approxBags;

    public RequestWasteTypeEntity() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public CollectionRequestEntity getRequest() { return request; }
    public void setRequest(CollectionRequestEntity request) { this.request = request; }
    public WasteTypeEntity getWasteType() { return wasteType; }
    public void setWasteType(WasteTypeEntity wasteType) { this.wasteType = wasteType; }
    public Integer getApproxBags() { return approxBags; }
    public void setApproxBags(Integer approxBags) { this.approxBags = approxBags; }
}
