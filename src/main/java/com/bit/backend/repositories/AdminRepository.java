package com.bit.backend.repositories;

import com.bit.backend.entities.AdminEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AdminRepository extends JpaRepository<AdminEntity, Long> {

    // does this user already have an admin profile?
    boolean existsByUser_Id(Long userId);

    // the profile of one user (used for my profile)
    Optional<AdminEntity> findByUser_Id(Long userId);

    // how many administrators have this status? (used for the last-Active rule)
    long countByStatus_Name(String statusName);

}
