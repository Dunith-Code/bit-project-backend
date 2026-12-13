package com.bit.backend.repositories;

import com.bit.backend.entities.CollectorEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CollectorRepository extends JpaRepository<CollectorEntity, Long> {

    // Does this user already have a collector profile?
    boolean existsByUser_Id(Long userId);

    Optional<CollectorEntity> findByUser_Id(Long userId);
}
