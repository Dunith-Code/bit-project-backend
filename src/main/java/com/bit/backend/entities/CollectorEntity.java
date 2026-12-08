package com.bit.backend.entities;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

// Collector profile (Module 7): one profile per user
@Entity
@Table(name = "collector")
public class CollectorEntity extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "collector_code")
    private String collectorCode;

    // The login account of this collector (one-to-one)
    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "full_name", nullable = false)
    private String fullName;

    @Column(name = "phone", nullable = false)
    private String phone;

    @Column(name = "company_name")
    private String companyName;

    @Column(name = "vehicle_type")
    private String vehicleType;

    @Column(name = "vehicle_number")
    private String vehicleNumber;

    @Column(name = "max_capacity_kg", precision = 10, scale = 2)
    private BigDecimal maxCapacityKg;

    @Column(name = "rating", precision = 3, scale = 2)
    private BigDecimal rating;

    // true when the collector holds a licence for hazardous or medical waste
    @Column(name = "special_license", nullable = false)
    private boolean specialLicense = false;

    // Pending, Active, Busy, Inactive or Rejected
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "status_id", nullable = false)
    private StatusEntity status;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "collector_waste_type",
            joinColumns = @JoinColumn(name = "collector_id"),
            inverseJoinColumns = @JoinColumn(name = "waste_type_id")
    )
    private Set<WasteTypeEntity> wasteTypes = new HashSet<>();

    public CollectorEntity() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCollectorCode() { return collectorCode; }
    public void setCollectorCode(String collectorCode) { this.collectorCode = collectorCode; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public String getVehicleType() { return vehicleType; }
    public void setVehicleType(String vehicleType) { this.vehicleType = vehicleType; }
    public String getVehicleNumber() { return vehicleNumber; }
    public void setVehicleNumber(String vehicleNumber) { this.vehicleNumber = vehicleNumber; }
    public BigDecimal getMaxCapacityKg() { return maxCapacityKg; }
    public void setMaxCapacityKg(BigDecimal maxCapacityKg) { this.maxCapacityKg = maxCapacityKg; }
    public BigDecimal getRating() { return rating; }
    public void setRating(BigDecimal rating) { this.rating = rating; }
    public StatusEntity getStatus() { return status; }
    public void setStatus(StatusEntity status) { this.status = status; }

    // ADDED GETTER AND SETTER FOR LICENSE
    public boolean isSpecialLicense() { return specialLicense; }
    public void setSpecialLicense(boolean specialLicense) { this.specialLicense = specialLicense; }

    // ADDED GETTER AND SETTER FOR WASTE TYPES
    public Set<WasteTypeEntity> getWasteTypes() { return wasteTypes; }
    public void setWasteTypes(Set<WasteTypeEntity> wasteTypes) { this.wasteTypes = wasteTypes; }
}
