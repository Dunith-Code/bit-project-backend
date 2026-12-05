package com.bit.backend.services.impl;

import com.bit.backend.config.SecurityUtils;
import com.bit.backend.dtos.UserManageDto;
import com.bit.backend.entities.PrivilegeGroupUser;
import com.bit.backend.entities.User;
import com.bit.backend.exceptions.AppException;
import com.bit.backend.mappers.UserManageMapper;
import com.bit.backend.repositories.PrivilegeGroupRepository;
import com.bit.backend.repositories.PrivilegeGroupUserRepository;
import com.bit.backend.repositories.UserRepository;
import com.bit.backend.services.UserManagementServiceI;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Business rules for users
 *      required fields, unique login, BCrypt password,
 *      one role (privilege group) per user, and a safe delete
 */
@Service
public class UserManagementService implements UserManagementServiceI {

    private final UserRepository userRepository;
    private final PrivilegeGroupUserRepository groupUserRepository;
    private final PrivilegeGroupRepository groupRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserManageMapper userMapper;

    public UserManagementService(UserRepository userRepository,
                                 PrivilegeGroupUserRepository groupUserRepository,
                                 PrivilegeGroupRepository groupRepository,
                                 PasswordEncoder passwordEncoder,
                                 UserManageMapper userMapper) {
        this.userRepository = userRepository;
        this.groupUserRepository = groupUserRepository;
        this.groupRepository = groupRepository;
        this.passwordEncoder = passwordEncoder;
        this.userMapper = userMapper;
    }

    // all users with their role name and no password
    @Override
    public List<UserManageDto> getAllUsers() {
        return userRepository.findAll().stream().map(this::toDtoWithGroup).toList();
    }

    @Override
    public UserManageDto getUserById(long id) {
        return toDtoWithGroup(find(id));
    }

    // Create - required fields, unique login, password of 6+ characters, optional role
    @Override
    @Transactional
    public UserManageDto createUser(UserManageDto dto) {
        validate(dto, true);
        String login = dto.getLogin().trim();
        if (userRepository.existsByLogin(login)) {
            throw new AppException("Login already exists", HttpStatus.BAD_REQUEST);
        }
        checkGroupExists(dto.getGroupId());

        User user = userMapper.toEntity(dto);
        user.setFirstName(dto.getFirstName().trim());
        user.setLastName(dto.getLastName().trim());
        user.setLogin(login);
        user.setPassword(passwordEncoder.encode(dto.getPassword()));    // never store plain text
        User saved = userRepository.save(user);

        if (dto.getGroupId() != null) {
            assignGroup(saved.getId(), dto.getGroupId());
        }
        return toDtoWithGroup(saved);
    }

    /** Update
     * password changes only when a new one is sent,
     * role changes only when groupId is sent
     */
    @Override
    @Transactional
    public UserManageDto updateUser(long id, UserManageDto dto) {
        validate(dto, false);
        User existing = find(id);
        String login = dto.getLogin().trim();
        if (userRepository.existsByLoginAndIdNot(login, id)) {
            throw new AppException("Login already exists", HttpStatus.BAD_REQUEST);
        }
        checkGroupExists(dto.getGroupId());

        existing.setFirstName(dto.getFirstName().trim());
        existing.setLastName(dto.getLastName().trim());
        existing.setLogin(login);
        if (!isBlank(dto.getPassword())) {
            existing.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
        User saved = userRepository.save(existing);

        if (dto.getGroupId() != null) {
            assignGroup(saved.getId(), dto.getGroupId());
        }
        return toDtoWithGroup(saved);
    }

    /** Delete
     * not yourself, not the default admin
     * group links are removed first
     */
    @Override
    @Transactional
    public UserManageDto deleteUser(long id) {
        User existing = find(id);
        Long currentId = SecurityUtils.getCurrentUserId();
        if (currentId != null && currentId == id) {
            throw new AppException("You cannot delete your own account", HttpStatus.BAD_REQUEST);
        }
        if ("admin".equalsIgnoreCase(existing.getLogin())) {
            throw new AppException("The default admin account cannot be selected", HttpStatus.BAD_REQUEST);
        }
        UserManageDto dto = toDtoWithGroup(existing);
        try {
            groupUserRepository.deleteByUserId((int) id);
            userRepository.delete(existing);
            userRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new AppException("This user is linked to other records and cannot be  deleted", HttpStatus.BAD_REQUEST);
        }
        return dto;
    }

    // helpers
    private User find(long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new AppException("User not found", HttpStatus.NOT_FOUND));
    }

    // Names and login are required, password is required on create and 6+ characters when given
    private void validate(UserManageDto dto, boolean passwordRequired) {
        if (isBlank(dto.getFirstName()) || isBlank(dto.getLastName()) || isBlank(dto.getLogin())) {
            throw new AppException("First name, last name and login are required", HttpStatus.BAD_REQUEST);
        }
        boolean hasPassword = !isBlank(dto.getPassword());
        if ((passwordRequired && !hasPassword) || (hasPassword && dto.getPassword().length() < 6)) {
            throw new AppException("Password is required and must be at least 6 characters",
                    HttpStatus.BAD_REQUEST);
        }
    }

    // A given groupId must be an existing privilege group
    private void checkGroupExists(Long groupId) {
        if (groupId != null && !groupRepository.existsById(groupId)) {
            throw new AppException("Privilege group not found", HttpStatus.BAD_REQUEST);
        }
    }

    // One role per user: replace any old group link with the new one
    private void assignGroup(long userId, long groupId) {
        groupUserRepository.deleteByUserId((int) userId);
        PrivilegeGroupUser link = new PrivilegeGroupUser();
        link.setAuthGroupId((int) groupId);
        link.setUserId((int) userId);
        groupUserRepository.save(link);
    }

    // Entity --- DTO, then fill the user's group id and name
    private UserManageDto toDtoWithGroup(User user) {
        UserManageDto dto = userMapper.toDto(user);
        groupUserRepository.findFirstByUserId(user.getId().intValue()).ifPresent(link -> {
            dto.setGroupId((long) link.getAuthGroupId());
            groupRepository.findById((long) link.getAuthGroupId())
                    .ifPresent(group -> dto.setGroupName(group.getGroupName()));
        });
        return dto;
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}

