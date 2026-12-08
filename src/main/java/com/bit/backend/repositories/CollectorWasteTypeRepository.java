package com.bit.backend.repositories;

import com.bit.backend.entities.CollectorWasteTypeEntity;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CollectorWasteTypeRepository extends JpaRepository<CollectorWasteTypeEntity, Long> {

    // All waste types of one collector
    List<CollectorWasteTypeEntity> findByCollector_Id(Long collectorId, Sort sort);

    // Is this waste type already linked to this collector?
    boolean existsByCollector_IdAndWasteType_Id(Long collectorId, Long wasteTypeId);

    // The link row, used for removing it
    Optional<CollectorWasteTypeEntity> findByCollector_IdAndWasteType_Id(Long collectorId, Long wasteTypeId);
}
