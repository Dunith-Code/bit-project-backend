package com.bit.backend.services.impl;

import com.bit.backend.config.SecurityUtils;
import com.bit.backend.dtos.CollectionRequestDto;
import com.bit.backend.entities.CollectionRequestEntity;
import com.bit.backend.entities.CustomerEntity;
import com.bit.backend.entities.ServiceZoneEntity;
import com.bit.backend.entities.StatusEntity;
import com.bit.backend.exceptions.AppException;
import com.bit.backend.mappers.CollectionRequestMapper;
import com.bit.backend.repositories.CollectionRequestRepository;
import com.bit.backend.repositories.CustomerRepository;
import com.bit.backend.repositories.ServiceZoneRepository;
import com.bit.backend.repositories.StatusRepository;
import com.bit.backend.services.CollectionRequestServiceI;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;

/** Business rules for collection requests. */
@Service
public class CollectionRequestServiceImpl implements CollectionRequestServiceI {

    private static final List<String> PRIORITIES = List.of("Low", "Normal", "High", "Urgent");
    private static final ZoneId SRI_LANKA = ZoneId.of("Asia/Colombo");
    private static final BigDecimal MAX_WEIGHT = new BigDecimal("50000");
    private static final Sort BY_DATE = Sort.by("preferredDate").and(Sort.by("id"));

    private final CollectionRequestRepository requestRepository;
    private final CustomerRepository customerRepository;
    private final ServiceZoneRepository zoneRepository;
    private final StatusRepository statusRepository;
    private final CollectionRequestMapper requestMapper;

    public CollectionRequestServiceImpl(CollectionRequestRepository requestRepository,
                                        CustomerRepository customerRepository,
                                        ServiceZoneRepository zoneRepository,
                                        StatusRepository statusRepository,
                                        CollectionRequestMapper requestMapper) {
        this.requestRepository = requestRepository;
        this.customerRepository = customerRepository;
        this.zoneRepository = zoneRepository;
        this.statusRepository = statusRepository;
        this.requestMapper = requestMapper;
    }

    /** Create
     * only house owners and restaurants, valid data, zone and address defaults
     * Starts New
     */
    @Override
    @Transactional
    public CollectionRequestDto addRequest(CollectionRequestDto dto) {
        CustomerEntity customer = resolveCustomer(dto.getCustomerId());
        checkCanBook(customer);
        validate(dto);

        CollectionRequestEntity entity = requestMapper.toEntity(dto);
        entity.setId(null);                                    // always an INSERT
        entity.setRequestCode(null);
        entity.setCustomer(customer);
        entity.setRequestType("HouseOwner".equals(customer.getProfileType()) ? "House" : "Restaurant");
        entity.setZone(resolveZone(dto.getZoneId(), customer.getZone()));
        applyFields(entity, dto, customer.getAddress());
        entity.setStatus(statusByName("New"));

        CollectionRequestEntity saved = requestRepository.save(entity);
        saved.setRequestCode(String.format("REQ-%03d", saved.getId()));
        return requestMapper.toDto(requestRepository.save(saved));
    }

    // All requests by pickup date, optionally only one status
    @Override
    public List<CollectionRequestDto> getAllRequests(String statusName) {
        List<CollectionRequestEntity> list = (statusName == null || statusName.isBlank())
                ? requestRepository.findAll(BY_DATE)
                : requestRepository.findByStatus_Name(statusName.trim(), BY_DATE);
        return requestMapper.toDtoList(list);
    }

    // Requests of the logged-in customer
    @Override
    public List<CollectionRequestDto> getMyRequests() {
        CustomerEntity customer = resolveCustomer(null);
        return requestMapper.toDtoList(requestRepository.findByCustomer_Id(customer.getId(), BY_DATE));
    }

    @Override
    public CollectionRequestDto getRequestById(long id) {
        return requestMapper.toDto(find(id));
    }

    /** Update
     * only a New request can be edited,
     * the customer cannot change
     */
    @Override
    @Transactional
    public CollectionRequestDto updateRequest(long id, CollectionRequestDto dto) {
        CollectionRequestEntity existing = find(id);
        if (!"New".equalsIgnoreCase(existing.getStatus().getName())) {
            throw new AppException("Only New requests can be edited", HttpStatus.BAD_REQUEST);
        }
        validate(dto);
        existing.setZone(resolveZone(dto.getZoneId(), existing.getZone()));
        applyFields(existing, dto, existing.getCustomer().getAddress());
        return requestMapper.toDto(requestRepository.save(existing));
    }

    /** Cancel
     * allowed while the request is New or Scheduled
     */
    @Override
    @Transactional
    public CollectionRequestDto cancelRequest(long id) {
        CollectionRequestEntity existing = find(id);
        String status = existing.getStatus().getName();
        if (!"New".equalsIgnoreCase(status) && !"Scheduled".equalsIgnoreCase(status)) {
            throw new AppException("Only New or Scheduled requests can be cancelled", HttpStatus.BAD_REQUEST);
        }
        existing.setStatus(statusByName("Cancelled"));
        return requestMapper.toDto(requestRepository.save(existing));
    }

    /** Delete
     * only New or Cancelled requests,
     * refused if other records use it
     */
    @Override
    @Transactional
    public CollectionRequestDto deleteRequest(long id) {
        CollectionRequestEntity existing = find(id);
        String status = existing.getStatus().getName();
        if (!"New".equalsIgnoreCase(status) && !"Cancelled".equalsIgnoreCase(status)) {
            throw new AppException("Only New or Cancelled requests can be deleted", HttpStatus.BAD_REQUEST);
        }
        CollectionRequestDto dto = requestMapper.toDto(existing);   // copy to return
        try {
            requestRepository.delete(existing);
            requestRepository.flush();                              // check the database now
        } catch (DataIntegrityViolationException ex) {
            throw new AppException("This request is used by other records and cannot be deleted",
                    HttpStatus.CONFLICT);
        }
        return dto;
    }

    // helpers

    private CollectionRequestEntity find(long id) {
        return requestRepository.findById(id)
                .orElseThrow(() -> new AppException("Request not found", HttpStatus.NOT_FOUND));
    }

    /** A given customer id, or the profile of the logged-in user */
    private CustomerEntity resolveCustomer(Long customerId) {
        if (customerId != null) {
            return customerRepository.findById(customerId)
                    .orElseThrow(() -> new AppException("Customer not found", HttpStatus.BAD_REQUEST));
        }
        Long userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            throw new AppException("Not logged in", HttpStatus.UNAUTHORIZED);
        }
        return customerRepository.findByUser_Id(userId)
                .orElseThrow(() -> new AppException("No customer profile for this user", HttpStatus.NOT_FOUND));
    }

    /** Only active house owners and restaurants can book a pickup */
    private void checkCanBook(CustomerEntity customer) {
        if ("Citizen".equals(customer.getProfileType())) {
            throw new AppException("Only house owners and restaurants can book collections",
                    HttpStatus.BAD_REQUEST);
        }
        if (!"Active".equalsIgnoreCase(customer.getStatus().getName())) {
            throw new AppException("The customer is not Active", HttpStatus.BAD_REQUEST);
        }
    }

    /** A given zone, or the fallback zone
     * It must exist and be Active
     */
    private ServiceZoneEntity resolveZone(Long zoneId, ServiceZoneEntity fallback) {
        ServiceZoneEntity zone = fallback;
        if (zoneId != null) {
            zone = zoneRepository.findById(zoneId)
                    .orElseThrow(() -> new AppException("Zone not found", HttpStatus.BAD_REQUEST));
        }
        if (zone == null) {
            throw new AppException("Zone is required", HttpStatus.BAD_REQUEST);
        }
        if (!"Active".equalsIgnoreCase(zone.getStatus().getName())) {
            throw new AppException("Only Active zones can be used", HttpStatus.BAD_REQUEST);
        }
        return zone;
    }

    /** Copy the editable fields,
     * empty address falls back to the customer's address
     */
    private void applyFields(CollectionRequestEntity entity, CollectionRequestDto dto, String defaultAddress) {
        String address = isBlank(dto.getPickupAddress()) ? defaultAddress : dto.getPickupAddress().trim();
        if (isBlank(address)) {
            throw new AppException("Pickup address is required", HttpStatus.BAD_REQUEST);
        }
        entity.setPickupAddress(address);
        entity.setLatitude(dto.getLatitude());
        entity.setLongitude(dto.getLongitude());
        entity.setPreferredDate(dto.getPreferredDate());
        entity.setPreferredTimeFrom(dto.getPreferredTimeFrom());
        entity.setPreferredTimeTo(dto.getPreferredTimeTo());
        entity.setEstimatedWeightKg(dto.getEstimatedWeightKg());
        entity.setNotes(isBlank(dto.getNotes()) ? null : dto.getNotes().trim());
        entity.setPriority(normalizePriority(dto.getPriority()));
    }

    private void validate(CollectionRequestDto dto) {
        if (dto.getPickupAddress() != null && dto.getPickupAddress().length() > 255) {
            throw new AppException("Pickup address must be 255 characters or less", HttpStatus.BAD_REQUEST);
        }
        if (dto.getNotes() != null && dto.getNotes().length() > 1000) {
            throw new AppException("Notes must be 1000 characters or less", HttpStatus.BAD_REQUEST);
        }
        // Date: required and not in the past
        if (dto.getPreferredDate() == null) {
            throw new AppException("Preferred date is required", HttpStatus.BAD_REQUEST);
        }
        if (dto.getPreferredDate().isBefore(LocalDate.now(SRI_LANKA))) {
            throw new AppException("Preferred date cannot be in the past", HttpStatus.BAD_REQUEST);
        }
        // Time window: both or neither, start before end
        LocalTime from = dto.getPreferredTimeFrom();
        LocalTime to = dto.getPreferredTimeTo();
        if ((from == null) != (to == null)) {
            throw new AppException("Give both the start and end time, or neither", HttpStatus.BAD_REQUEST);
        }
        if (from != null && !from.isBefore(to)) {
            throw new AppException("Start time must be before end time", HttpStatus.BAD_REQUEST);
        }
        // Map pin: both or neither, valid range
        BigDecimal lat = dto.getLatitude();
        BigDecimal lng = dto.getLongitude();
        if ((lat == null) != (lng == null)) {
            throw new AppException("Give both latitude and longitude, or neither", HttpStatus.BAD_REQUEST);
        }
        if (lat != null && (lat.abs().compareTo(new BigDecimal("90")) > 0
                || lng.abs().compareTo(new BigDecimal("180")) > 0)) {
            throw new AppException("Latitude must be between -90 and 90 and longitude between -180 and 180",
                    HttpStatus.BAD_REQUEST);
        }
        // Weight: needed for the collector capacity rule
        BigDecimal weight = dto.getEstimatedWeightKg();
        if (weight == null || weight.compareTo(BigDecimal.ZERO) <= 0 || weight.compareTo(MAX_WEIGHT) > 0) {
            throw new AppException("Estimated weight (kg) is required and must be between 0 and 50000",
                    HttpStatus.BAD_REQUEST);
        }
        normalizePriority(dto.getPriority());                  // throws if not allowed
    }

    /** Low, Normal, High or Urgent (any case),
     * empty means Normal
     */
    private String normalizePriority(String priority) {
        if (isBlank(priority)) {
            return "Normal";
        }
        return PRIORITIES.stream()
                .filter(p -> p.equalsIgnoreCase(priority.trim()))
                .findFirst()
                .orElseThrow(() -> new AppException(
                        "Priority must be Low, Normal, High or Urgent", HttpStatus.BAD_REQUEST));
    }

    private StatusEntity statusByName(String name) {
        return statusRepository.findByName(name)
                .orElseThrow(() -> new AppException("Status '" + name + "' is missing. Run the request SQL.",
                        HttpStatus.INTERNAL_SERVER_ERROR));
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

}
