package com.bit.backend.repositories;

import com.bit.backend.entities.CustomerEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerRepository extends JpaRepository<CustomerEntity, Long> {

    // Does this user already have a customer profile?
    boolean existsByUser_Id(Long userId);

    // The profile of one user (used for "my profile")
    Optional<CustomerEntity> findByUser_Id(Long userId);
}
