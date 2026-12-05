package com.bit.backend.repositories;

import com.bit.backend.entities.ServiceZoneEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Sort;

import java.util.List;

public interface ServiceZoneRepository extends JpaRepository<ServiceZoneEntity, Long> {

    // Create - is this name already used?
    boolean existsByZoneNameIgnoreCase(String zoneName);

    // Update - is this name used by a different zone?
    boolean existsByZoneNameIgnoreCaseAndIdNot(String zoneName, Long id);

    // Zones status
    List<ServiceZoneEntity> findByStatus_Name(String statusName, Sort sort);
}
