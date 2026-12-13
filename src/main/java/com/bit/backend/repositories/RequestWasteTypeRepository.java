package com.bit.backend.repositories;

import com.bit.backend.entities.RequestWasteTypeEntity;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RequestWasteTypeRepository extends JpaRepository<RequestWasteTypeEntity, Long> {

    // all waste types of one request
    List<RequestWasteTypeEntity> findByRequest_Id(Long requestId, Sort sort);

    // is this waste type already on this request?
    boolean existsByRequest_IdAndWasteType_Id(Long requestId, Long wasteTypeId);

    // the row, used for updating and removing
    Optional<RequestWasteTypeEntity> findByRequest_IdAndWasteType_Id(Long requestId, Long wasteTypeId);

    // Does the request have at least one waste type? (used when a job is created)
    boolean existsByRequest_Id(Long requestId);
}
