package com.bit.backend.entities;

import jakarta.persistence.*;

/** Administrator profile (Module 5)
 * one per user in the Administrators group
 */
@Entity
@Table(name = "admin")
public class AdminEntity extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "admin_code")
    private String adminCode;

    // the login account of this administrator (one-to-one)
    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "phone", nullable = false)
    private String phone;

    // active or inactive
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "status_id", nullable = false)
    private StatusEntity status;

    public AdminEntity() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getAdminCode() { return adminCode; }
    public void setAdminCode(String adminCode) { this.adminCode = adminCode; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public StatusEntity getStatus() { return status; }
    public void setStatus(StatusEntity status) { this.status = status; }
}
