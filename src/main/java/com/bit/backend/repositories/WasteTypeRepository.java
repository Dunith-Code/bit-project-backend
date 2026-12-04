package com.bit.backend.repositories;

import com.bit.backend.entities.WasteTypeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WasteTypeRepository extends JpaRepository<WasteTypeEntity, Long> {

    // Create: is this name already used?
    boolean existsByTypeNameIgnoreCase(String typeName);

    // Update: is this name used by a different row?
    boolean existsByTypeNameIgnoreCaseAndIdNot(String typeName, Long id);
}
