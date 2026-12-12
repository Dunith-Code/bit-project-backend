package com.bit.backend.repositories;

import com.bit.backend.entities.CollectorZoneEntity;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CollectorZoneRepository extends JpaRepository<CollectorZoneEntity, Long> {

    // all zones of one collector
    List<CollectorZoneEntity> findByCollector_Id(Long collectorId, Sort sort);

    // is this zone already linked to this collector
    boolean existsByCollector_IdAndZone_Id(Long collectorId, Long zoneId);

    // link row, used for removing it
    Optional<CollectorZoneEntity> findByCollector_IdAndZone_Id(Long collectorId, Long zoneId);
}
