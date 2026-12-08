package com.bit.backend.services.impl;

import com.bit.backend.dtos.CollectorDto;
import com.bit.backend.entities.CollectorEntity;
import com.bit.backend.entities.StatusEntity;
import com.bit.backend.entities.User;
import com.bit.backend.exceptions.AppException;
import com.bit.backend.mappers.CollectorMapper;
import com.bit.backend.repositories.CollectorRepository;
import com.bit.backend.repositories.PrivilegeGroupRepository;
import com.bit.backend.repositories.PrivilegeGroupUserRepository;
import com.bit.backend.repositories.StatusRepository;
import com.bit.backend.repositories.UserRepository;
import com.bit.backend.services.CollectorServiceI;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.regex.Pattern;

// Business rules for collectors
@Service
public class CollectorServiceImpl implements CollectorServiceI {

    private static final List<String> VEHICLE_TYPES = List.of("Bike", "Three-wheeler", "Van", "Truck");
    // 0771234567 or +94771234567
    private static final Pattern PHONE = Pattern.compile("^(0\\d{9}|\\+94\\d{9})$");

    private final CollectorRepository collectorRepository;
    private final UserRepository userRepository;
    private final StatusRepository statusRepository;
    private final PrivilegeGroupUserRepository groupUserRepository;
    private final PrivilegeGroupRepository groupRepository;
    private final CollectorMapper collectorMapper;

    public CollectorServiceImpl(CollectorRepository collectorRepository,
                                UserRepository userRepository,
                                StatusRepository statusRepository,
                                PrivilegeGroupUserRepository groupUserRepository,
                                PrivilegeGroupRepository groupRepository,
                                CollectorMapper collectorMapper) {
        this.collectorRepository = collectorRepository;
        this.userRepository = userRepository;
        this.statusRepository = statusRepository;
        this.groupUserRepository = groupUserRepository;
        this.groupRepository = groupRepository;
        this.collectorMapper = collectorMapper;
    }

    /** Create: valid data, one profile per user, user must be in the Collector group
     * Starts Pending
     */
    @Override
    @Transactional
    public CollectorDto addCollector(CollectorDto dto) {
        validate(dto);
        User user = checkCollectorUser(dto.getUserId());
        if (collectorRepository.existsByUser_Id(user.getId())) {
            throw new AppException("This user already has a collector profile", HttpStatus.BAD_REQUEST);
        }
        CollectorEntity entity = collectorMapper.toEntity(dto);
        entity.setId(null);                                    // always an INSERT
        entity.setCollectorCode(null);
        entity.setUser(user);
        applyFields(entity, dto);

        // New collectors wait for admin approval unless a status is given
        entity.setStatus(hasStatus(dto) ? resolveStatus(dto) : statusByName("Pending"));

        CollectorEntity saved = collectorRepository.save(entity);
        saved.setCollectorCode(String.format("COL-%03d", saved.getId()));
        return collectorMapper.toDto(collectorRepository.save(saved));
    }

    // All collectors, sorted by name
    @Override
    public List<CollectorDto> getAllCollectors() {
        return collectorMapper.toDtoList(collectorRepository.findAll(Sort.by("fullName")));
    }

    @Override
    public CollectorDto getCollectorById(long id) {
        return collectorMapper.toDto(find(id));
    }

    /** Update details
     * The login account cannot be changed,
     * status changes only if sent
     */
    @Override
    @Transactional
    public CollectorDto updateCollector(long id, CollectorDto dto) {
        validate(dto);
        CollectorEntity existing = find(id);
        applyFields(existing, dto);
        if (hasStatus(dto)) {
            existing.setStatus(resolveStatus(dto));
        }
        return collectorMapper.toDto(collectorRepository.save(existing));
    }

    // Delete: refused if offers or jobs still use this collector
    @Override
    @Transactional
    public CollectorDto deleteCollector(long id) {
        CollectorEntity existing = find(id);
        CollectorDto dto = collectorMapper.toDto(existing);    // copy to return
        try {
            collectorRepository.delete(existing);
            collectorRepository.flush();                       // check the database now
        } catch (DataIntegrityViolationException ex) {
            throw new AppException("This collector is used by other records and cannot be deleted",
                    HttpStatus.CONFLICT);
        }
        return dto;
    }

    // Admin approves a Pending collector
    @Override
    @Transactional
    public CollectorDto approveCollector(long id) {
        return moveFromPending(id, "Active");
    }

    // Admin rejects a Pending collector
    @Override
    @Transactional
    public CollectorDto rejectCollector(long id) {
        return moveFromPending(id, "Rejected");
    }

    // helpers

    private CollectorDto moveFromPending(long id, String newStatus) {
        CollectorEntity existing = find(id);
        if (!"Pending".equalsIgnoreCase(existing.getStatus().getName())) {
            throw new AppException("Only a Pending collector can be approved or rejected",
                    HttpStatus.BAD_REQUEST);
        }
        existing.setStatus(statusByName(newStatus));
        return collectorMapper.toDto(collectorRepository.save(existing));
    }

    private CollectorEntity find(long id) {
        return collectorRepository.findById(id)
                .orElseThrow(() -> new AppException("Collector not found", HttpStatus.NOT_FOUND));
    }

    // The user must exist and belong to the Collector group
    private User checkCollectorUser(Long userId) {
        if (userId == null) {
            throw new AppException("User is required", HttpStatus.BAD_REQUEST);
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException("User not found", HttpStatus.BAD_REQUEST));
        boolean inCollectorGroup = groupUserRepository.findFirstByUserId(user.getId().intValue())
                .flatMap(link -> groupRepository.findById((long) link.getAuthGroupId()))
                .map(group -> "Collector".equalsIgnoreCase(group.getGroupName()))
                .orElse(false);
        if (!inCollectorGroup) {
            throw new AppException("The user must belong to the Collector group", HttpStatus.BAD_REQUEST);
        }
        return user;
    }

    // Copy the editable fields (trimmed, vehicle type normalised)
    private void applyFields(CollectorEntity entity, CollectorDto dto) {
        entity.setFullName(dto.getFullName().trim());
        entity.setPhone(dto.getPhone().trim());
        entity.setCompanyName(dto.getCompanyName());
        entity.setVehicleType(normalizeVehicleType(dto.getVehicleType()));
        entity.setVehicleNumber(dto.getVehicleNumber());
        entity.setMaxCapacityKg(dto.getMaxCapacityKg());
        entity.setRating(dto.getRating());
        entity.setSpecialLicense(dto.isSpecialLicense());
    }

    private void validate(CollectorDto dto) {
        if (dto.getFullName() == null || dto.getFullName().isBlank()) {
            throw new AppException("Full name is required", HttpStatus.BAD_REQUEST);
        }
        if (dto.getFullName().trim().length() > 150) {
            throw new AppException("Full name must be 150 characters or less", HttpStatus.BAD_REQUEST);
        }
        if (dto.getPhone() == null || !PHONE.matcher(dto.getPhone().trim()).matches()) {
            throw new AppException("Phone must look like 0771234567 or +94771234567", HttpStatus.BAD_REQUEST);
        }
        if (dto.getCompanyName() != null && dto.getCompanyName().length() > 150) {
            throw new AppException("Company name must be 150 characters or less", HttpStatus.BAD_REQUEST);
        }
        if (dto.getVehicleNumber() != null && dto.getVehicleNumber().length() > 30) {
            throw new AppException("Vehicle number must be 30 characters or less", HttpStatus.BAD_REQUEST);
        }
        if (dto.getMaxCapacityKg() == null || dto.getMaxCapacityKg().compareTo(BigDecimal.ZERO) <= 0) {
            throw new AppException("Maximum capacity (kg) is required and must be greater than 0",
                    HttpStatus.BAD_REQUEST);
        }
        if (dto.getRating() != null && (dto.getRating().compareTo(BigDecimal.ZERO) < 0
                || dto.getRating().compareTo(new BigDecimal("5")) > 0)) {
            throw new AppException("Rating must be between 0 and 5", HttpStatus.BAD_REQUEST);
        }
        normalizeVehicleType(dto.getVehicleType());            // throws if not allowed
    }

    /** Bike, Three-wheeler, Van or Truck (any case),
     * empty means not set
     */
    private String normalizeVehicleType(String type) {
        if (type == null || type.isBlank()) {
            return null;
        }
        return VEHICLE_TYPES.stream()
                .filter(v -> v.equalsIgnoreCase(type.trim()))
                .findFirst()
                .orElseThrow(() -> new AppException(
                        "Vehicle type must be Bike, Three-wheeler, Van or Truck", HttpStatus.BAD_REQUEST));
    }

    private boolean hasStatus(CollectorDto dto) {
        return dto.getStatus() != null && dto.getStatus().getId() != null;
    }

    private StatusEntity resolveStatus(CollectorDto dto) {
        return statusRepository.findById(dto.getStatus().getId())
                .orElseThrow(() -> new AppException("Status not found", HttpStatus.BAD_REQUEST));
    }

    private StatusEntity statusByName(String name) {
        return statusRepository.findByName(name)
                .orElseThrow(() -> new AppException("Status '" + name + "' is missing. Run the collector SQL.",
                        HttpStatus.INTERNAL_SERVER_ERROR));
    }

}
