package com.bit.backend.repositories;

import com.bit.backend.entities.CollectionJobEntity;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CollectionJobRepository extends JpaRepository <CollectionJobEntity, Long> {

    // does this request already have a job?
    boolean existsByRequest_Id(Long requestId);

    // jobs filtered by status already have a job?
    List<CollectionJobEntity> findByStatus_Name(String statusName, Sort sort);
    List<CollectionJobEntity> findByCollector_Id(Long collectorId, Sort sort);
    List<CollectionJobEntity> findByStatus_NameAndCollector_Id(String statusName, Long collectorId, Sort sort);
}
