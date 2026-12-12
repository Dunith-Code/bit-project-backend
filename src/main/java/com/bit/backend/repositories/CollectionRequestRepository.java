package com.bit.backend.repositories;

import com.bit.backend.entities.CollectionRequestEntity;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CollectionRequestRepository extends JpaRepository<CollectionRequestEntity, Long> {

    // Requests of one customer
    List<CollectionRequestEntity> findByCustomer_Id(Long customerId, Sort sort);

    // Requests with a given status name (for example "New")
    List<CollectionRequestEntity> findByStatus_Name(String statusName, Sort sort);
}
