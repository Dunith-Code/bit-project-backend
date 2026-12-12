package com.bit.backend.services.impl;

import com.bit.backend.config.SecurityUtils;
import com.bit.backend.dtos.CustomerDto;
import com.bit.backend.entities.CustomerEntity;
import com.bit.backend.entities.ServiceZoneEntity;
import com.bit.backend.entities.StatusEntity;
import com.bit.backend.entities.User;
import com.bit.backend.exceptions.AppException;
import com.bit.backend.mappers.CustomerMapper;
import com.bit.backend.repositories.CustomerRepository;
import com.bit.backend.repositories.PrivilegeGroupRepository;
import com.bit.backend.repositories.PrivilegeGroupUserRepository;
import com.bit.backend.repositories.ServiceZoneRepository;
import com.bit.backend.repositories.StatusRepository;
import com.bit.backend.repositories.UserRepository;
import com.bit.backend.services.CustomerServiceI;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.regex.Pattern;

// Business rules for customers
@Service
public class CustomerServiceImpl implements CustomerServiceI {
    private static final List<String> PROFILE_TYPES = List.of("Citizen", "HouseOwner", "Restaurant");
    // 0771234567 or +94771234567
    private static final Pattern PHONE = Pattern.compile("^(0\\d{9}|\\+94\\d{9})$");
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;
    private final ServiceZoneRepository zoneRepository;
    private final StatusRepository statusRepository;
    private final PrivilegeGroupUserRepository groupUserRepository;
    private final PrivilegeGroupRepository groupRepository;
    private final CustomerMapper customerMapper;

    public CustomerServiceImpl(CustomerRepository customerRepository,
                               UserRepository userRepository,
                               ServiceZoneRepository zoneRepository,
                               StatusRepository statusRepository,
                               PrivilegeGroupUserRepository groupUserRepository,
                               PrivilegeGroupRepository groupRepository,
                               CustomerMapper customerMapper) {
        this.customerRepository = customerRepository;
        this.userRepository = userRepository;
        this.zoneRepository = zoneRepository;
        this.statusRepository = statusRepository;
        this.groupUserRepository = groupUserRepository;
        this.groupRepository = groupRepository;
        this.customerMapper = customerMapper;
    }

    /** Create
     * valid data, one profile per user, user in the matching group, zone and address rules
     */
    @Override
    @Transactional
    public CustomerDto addCustomer(CustomerDto dto) {
        validate(dto);
        String type = normalizeProfileType(dto.getProfileType());
        User user = checkUser(dto.getUserId(), type);
        if (customerRepository.existsByUser_Id(user.getId())) {
            throw new AppException("This user already has a customer profile", HttpStatus.BAD_REQUEST);
        }
        ServiceZoneEntity zone = resolveZone(dto.getZoneId());
        requireBusinessFields(type, dto.getAddress(), zone);

        CustomerEntity entity = customerMapper.toEntity(dto);
        entity.setId(null);                                    // always an INSERT
        entity.setCustomerCode(null);
        entity.setEcoPoints(0);                                // starts at zero
        entity.setUser(user);
        entity.setProfileType(type);
        entity.setZone(zone);
        applyFields(entity, dto);
        entity.setStatus(hasStatus(dto) ? resolveStatus(dto) : statusByName("Active"));

        CustomerEntity saved = customerRepository.save(entity);
        saved.setCustomerCode(String.format("CUS-%03d", saved.getId()));
        return customerMapper.toDto(customerRepository.save(saved));
    }

    /** All customers
     * sorted by name
     */
    @Override
    public List<CustomerDto> getAllCustomers() {
        return customerMapper.toDtoList(customerRepository.findAll(Sort.by("fullName")));
    }

    @Override
    public CustomerDto getCustomerById(long id) {
        return customerMapper.toDto(find(id));
    }

    // The profile of the user who is logged in
    @Override
    public CustomerDto getMyProfile() {
        Long userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            throw new AppException("Not logged in", HttpStatus.UNAUTHORIZED);
        }
        return customerRepository.findByUser_Id(userId)
                .map(customerMapper::toDto)
                .orElseThrow(() -> new AppException("No customer profile for this user", HttpStatus.NOT_FOUND));
    }

    /** Update
     * login account and profile type are fixed,
     * eco points are never changed here
     */
    @Override
    @Transactional
    public CustomerDto updateCustomer(long id, CustomerDto dto) {
        validate(dto);
        CustomerEntity existing = find(id);
        ServiceZoneEntity zone = dto.getZoneId() != null ? resolveZone(dto.getZoneId()) : existing.getZone();
        requireBusinessFields(existing.getProfileType(), dto.getAddress(), zone);

        applyFields(existing, dto);
        existing.setZone(zone);
        if (hasStatus(dto)) {
            existing.setStatus(resolveStatus(dto));
        }
        return customerMapper.toDto(customerRepository.save(existing));
    }

    /** Delete
     * refused if requests,
     * reports or other records still use this customer
     */
    @Override
    @Transactional
    public CustomerDto deleteCustomer(long id) {
        CustomerEntity existing = find(id);
        CustomerDto dto = customerMapper.toDto(existing);      // copy to return
        try {
            customerRepository.delete(existing);
            customerRepository.flush();                        // check the database now
        } catch (DataIntegrityViolationException ex) {
            throw new AppException("This customer is used by other records and cannot be deleted",
                    HttpStatus.CONFLICT);
        }
        return dto;
    }

    // helpers

    private CustomerEntity find(long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new AppException("Customer not found", HttpStatus.NOT_FOUND));
    }

    // The user must exist and belong to the group that matches the profile type
    private User checkUser(Long userId, String profileType) {
        if (userId == null) {
            throw new AppException("User is required", HttpStatus.BAD_REQUEST);
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException("User not found", HttpStatus.BAD_REQUEST));
        String neededGroup = groupNameFor(profileType);
        boolean inGroup = groupUserRepository.findFirstByUserId(user.getId().intValue())
                .flatMap(link -> groupRepository.findById((long) link.getAuthGroupId()))
                .map(group -> neededGroup.equalsIgnoreCase(group.getGroupName()))
                .orElse(false);
        if (!inGroup) {
            throw new AppException("The user must belong to the " + neededGroup + " group",
                    HttpStatus.BAD_REQUEST);
        }
        return user;
    }

    /** HouseOwner uses the group "House Owner",
     * the others use their own name
     */
    private String groupNameFor(String profileType) {
        return "HouseOwner".equals(profileType) ? "House Owner" : profileType;
    }

    // Copy the editable fields (trimmed)
    private void applyFields(CustomerEntity entity, CustomerDto dto) {
        entity.setFullName(dto.getFullName().trim());
        entity.setPhone(dto.getPhone().trim());
        entity.setEmail(isBlank(dto.getEmail()) ? null : dto.getEmail().trim());
        entity.setAddress(isBlank(dto.getAddress()) ? null : dto.getAddress().trim());
    }

    private void validate(CustomerDto dto) {
        if (isBlank(dto.getFullName())) {
            throw new AppException("Full name is required", HttpStatus.BAD_REQUEST);
        }
        if (dto.getFullName().trim().length() > 150) {
            throw new AppException("Full name must be 150 characters or less", HttpStatus.BAD_REQUEST);
        }
        if (dto.getPhone() == null || !PHONE.matcher(dto.getPhone().trim()).matches()) {
            throw new AppException("Phone must look like 0771234567 or +94771234567", HttpStatus.BAD_REQUEST);
        }
        if (!isBlank(dto.getEmail())) {
            if (dto.getEmail().trim().length() > 100 || !EMAIL.matcher(dto.getEmail().trim()).matches()) {
                throw new AppException("Email is not valid", HttpStatus.BAD_REQUEST);
            }
        }
        if (dto.getAddress() != null && dto.getAddress().length() > 255) {
            throw new AppException("Address must be 255 characters or less", HttpStatus.BAD_REQUEST);
        }
    }

    // Citizen, HouseOwner or Restaurant (any case)
    private String normalizeProfileType(String type) {
        if (isBlank(type)) {
            throw new AppException("Profile type is required", HttpStatus.BAD_REQUEST);
        }
        return PROFILE_TYPES.stream()
                .filter(p -> p.equalsIgnoreCase(type.trim()))
                .findFirst()
                .orElseThrow(() -> new AppException(
                        "Profile type must be Citizen, HouseOwner or Restaurant", HttpStatus.BAD_REQUEST));
    }

    // House owners and restaurants need an address and a zone for pickups
    private void requireBusinessFields(String profileType, String address, ServiceZoneEntity zone) {
        if (!"Citizen".equals(profileType) && (isBlank(address) || zone == null)) {
            throw new AppException("Address and zone are required for house owners and restaurants",
                    HttpStatus.BAD_REQUEST);
        }
    }

    /** Optional zone
     * if given it must exist and be Active
     */
    private ServiceZoneEntity resolveZone(Long zoneId) {
        if (zoneId == null) {
            return null;
        }
        ServiceZoneEntity zone = zoneRepository.findById(zoneId)
                .orElseThrow(() -> new AppException("Zone not found", HttpStatus.BAD_REQUEST));
        if (!"Active".equalsIgnoreCase(zone.getStatus().getName())) {
            throw new AppException("Only Active zones can be used", HttpStatus.BAD_REQUEST);
        }
        return zone;
    }

    private boolean hasStatus(CustomerDto dto) {
        return dto.getStatus() != null && dto.getStatus().getId() != null;
    }

    private StatusEntity resolveStatus(CustomerDto dto) {
        return statusRepository.findById(dto.getStatus().getId())
                .orElseThrow(() -> new AppException("Status not found", HttpStatus.BAD_REQUEST));
    }

    private StatusEntity statusByName(String name) {
        return statusRepository.findByName(name)
                .orElseThrow(() -> new AppException("Status '" + name + "' is missing",
                        HttpStatus.INTERNAL_SERVER_ERROR));
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
