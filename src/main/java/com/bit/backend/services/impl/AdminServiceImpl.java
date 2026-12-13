package com.bit.backend.services.impl;

import com.bit.backend.config.SecurityUtils;
import com.bit.backend.dtos.AdminDto;
import com.bit.backend.entities.AdminEntity;
import com.bit.backend.entities.StatusEntity;
import com.bit.backend.entities.User;
import com.bit.backend.exceptions.AppException;
import com.bit.backend.mappers.AdminMapper;
import com.bit.backend.repositories.*;
import com.bit.backend.services.AdminServiceI;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.regex.Pattern;

// Business rules for administrators
@Service
public class AdminServiceImpl implements AdminServiceI {

    // 0771234567 or +94771234567
    private static final Pattern PHONE = Pattern.compile("^(0\\d{9}|\\+94\\d{9})$");

    private final AdminRepository adminRepository;
    private final UserRepository userRepository;
    private final StatusRepository statusRepository;
    private final PrivilegeGroupUserRepository groupUserRepository;
    private final PrivilegeGroupRepository groupRepository;
    private final AdminMapper adminMapper;

    public AdminServiceImpl(AdminRepository adminRepository,
                            UserRepository userRepository,
                            StatusRepository statusRepository,
                            PrivilegeGroupUserRepository groupUserRepository,
                            PrivilegeGroupRepository groupRepository,
                            AdminMapper adminMapper) {
        this.adminRepository = adminRepository;
        this.userRepository = userRepository;
        this.statusRepository = statusRepository;
        this.groupUserRepository = groupUserRepository;
        this.groupRepository = groupRepository;
        this.adminMapper = adminMapper;
    }

    /** Create
     * valid phone, one profile per user, user must be in the Administrators group
     */
    @Override
    @Transactional
    public AdminDto addAdmin(AdminDto dto) {
        validate(dto);
        User user = checkAdminUser(dto.getUserId());
        if (adminRepository.existsByUser_Id(user.getId())) {
            throw new AppException("This user already has an administrator profile", HttpStatus.BAD_REQUEST);
        }
        AdminEntity entity = adminMapper.toEntity(dto);
        entity.setId(null);                                    // always an INSERT
        entity.setAdminCode(null);
        entity.setUser(user);
        entity.setPhone(dto.getPhone().trim());
        entity.setStatus(hasStatus(dto) ? resolveStatus(dto) : statusByName("Active"));

        AdminEntity saved = adminRepository.save(entity);
        saved.setAdminCode(String.format("ADM-%03d", saved.getId()));
        return adminMapper.toDto(adminRepository.save(saved));
    }

    // All administrators, sorted by code
    @Override
    public List<AdminDto> getAllAdmins() {
        return adminMapper.toDtoList(adminRepository.findAll(Sort.by("adminCode")));
    }

    @Override
    public AdminDto getAdminById(long id) {
        return adminMapper.toDto(find(id));
    }

    // The profile of the administrator who is logged in
    @Override
    public AdminDto getMyProfile() {
        Long userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            throw new AppException("Not logged in", HttpStatus.UNAUTHORIZED);
        }
        return adminRepository.findByUser_Id(userId)
                .map(adminMapper::toDto)
                .orElseThrow(() -> new AppException("No administrator profile for this user", HttpStatus.NOT_FOUND));
    }

    /** Update phone and status
     * The login account cannot change
     * The last Active admin stays Active
     */
    @Override
    @Transactional
    public AdminDto updateAdmin(long id, AdminDto dto) {
        validate(dto);
        AdminEntity existing = find(id);
        existing.setPhone(dto.getPhone().trim());
        if (hasStatus(dto)) {
            StatusEntity newStatus = resolveStatus(dto);
            boolean wasActive = isActive(existing);
            boolean becomesActive = "Active".equalsIgnoreCase(newStatus.getName());
            if (wasActive && !becomesActive) {
                requireAnotherActiveAdmin();
            }
            existing.setStatus(newStatus);
        }
        return adminMapper.toDto(adminRepository.save(existing));
    }

    /** Delete
     * not your own or the default admin profile, and not the last Active admin
     */
    @Override
    @Transactional
    public AdminDto deleteAdmin(long id) {
        AdminEntity existing = find(id);
        Long currentId = SecurityUtils.getCurrentUserId();
        if (currentId != null && currentId.equals(existing.getUser().getId())) {
            throw new AppException("You cannot delete your own administrator profile", HttpStatus.BAD_REQUEST);
        }
        if ("admin".equalsIgnoreCase(existing.getUser().getLogin())) {
            throw new AppException("The default admin profile cannot be deleted", HttpStatus.BAD_REQUEST);
        }
        if (isActive(existing)) {
            requireAnotherActiveAdmin();
        }
        AdminDto dto = adminMapper.toDto(existing);            // copy to return
        try {
            adminRepository.delete(existing);
            adminRepository.flush();                           // check the database now
        } catch (DataIntegrityViolationException ex) {
            throw new AppException("This administrator is used by other records and cannot be deleted",
                    HttpStatus.CONFLICT);
        }
        return dto;
    }

    // helpers

    private AdminEntity find(long id) {
        return adminRepository.findById(id)
                .orElseThrow(() -> new AppException("Administrator not found", HttpStatus.NOT_FOUND));
    }

    // The user must exist and belong to the Administrators group
    private User checkAdminUser(Long userId) {
        if (userId == null) {
            throw new AppException("User is required", HttpStatus.BAD_REQUEST);
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException("User not found", HttpStatus.BAD_REQUEST));
        boolean inGroup = groupUserRepository.findFirstByUserId(user.getId().intValue())
                .flatMap(link -> groupRepository.findById((long) link.getAuthGroupId()))
                .map(group -> "Administrators".equalsIgnoreCase(group.getGroupName()))
                .orElse(false);
        if (!inGroup) {
            throw new AppException("The user must belong to the Administrators group", HttpStatus.BAD_REQUEST);
        }
        return user;
    }

    /** At least one administrator must stay Active
     * Called before one is deactivated or deleted
     */
    private void requireAnotherActiveAdmin() {
        if (adminRepository.countByStatus_Name("Active") <= 1) {
            throw new AppException("At least one Active administrator must remain", HttpStatus.BAD_REQUEST);
        }
    }

    private boolean isActive(AdminEntity admin) {
        return "Active".equalsIgnoreCase(admin.getStatus().getName());
    }

    private void validate(AdminDto dto) {
        if (dto.getPhone() == null || !PHONE.matcher(dto.getPhone().trim()).matches()) {
            throw new AppException("Phone must look like 0771234567 or +94771234567", HttpStatus.BAD_REQUEST);
        }
    }

    private boolean hasStatus(AdminDto dto) {
        return dto.getStatus() != null && dto.getStatus().getId() != null;
    }

    private StatusEntity resolveStatus(AdminDto dto) {
        return statusRepository.findById(dto.getStatus().getId())
                .orElseThrow(() -> new AppException("Status not found", HttpStatus.BAD_REQUEST));
    }

    private StatusEntity statusByName(String name) {
        return statusRepository.findByName(name)
                .orElseThrow(() -> new AppException("Status '" + name + "' is missing",
                        HttpStatus.INTERNAL_SERVER_ERROR));
    }
}
