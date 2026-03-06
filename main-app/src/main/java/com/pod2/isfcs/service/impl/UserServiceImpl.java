package com.pod2.isfcs.service.impl;

import com.pod2.isfcs.dto.request.UpdateUserProfileDTO;
import com.pod2.isfcs.dto.response.UserDTO;
import com.pod2.isfcs.dto.request.RegisterRequestDTO;
import com.pod2.isfcs.entity.User;
import com.pod2.isfcs.helper.enums.Department;
import com.pod2.isfcs.helper.enums.Role;
import com.pod2.isfcs.helper.enums.UserStatus;
import com.pod2.isfcs.helper.exception.AccessDeniedException;
import com.pod2.isfcs.repository.UserRepository;
import com.pod2.isfcs.mapper.UserMapper;
import com.pod2.isfcs.service.UserService;
import com.pod2.isfcs.util.ServiceUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public User createUser(RegisterRequestDTO request) {
        log.debug("User creation attempt for email: {}", request.getEmail());

        if (request.getEmail() == null || request.getEmail().isBlank()) {
            log.error("User creation failed - Email is required");
            throw new RuntimeException("Email is required");
        }

        if (request.getPassword() == null || request.getPassword().isBlank()) {
            log.error("User creation failed - Password is required");
            throw new RuntimeException("Password is required");
        }

        if (request.getName() == null || request.getName().isBlank()) {
            log.error("User creation failed - Name is required");
            throw new RuntimeException("Name is required");
        }

        if (request.getDepartment() == null || request.getDepartment().isBlank()) {
            log.error("User creation failed - Department is required");
            throw new RuntimeException("Department is required");
        }

        // Check if email already registered
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            log.warn("User creation failed for email: {} - Email is already registered", request.getEmail());
            throw new RuntimeException("Error: Email is already registered!");
        }

        // Validate and convert department
        Department department = Department.valueOf(request.getDepartment().toUpperCase());

        // Validate and convert role
        Role assignedRole = Role.EMPLOYEE;
        if (request.getRole() != null && !request.getRole().isBlank()) {
            assignedRole = Role.valueOf(request.getRole().toUpperCase());
        }

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .department(department)
                .role(assignedRole)
                .build();

        User savedUser = userRepository.save(user);
        log.info("User created successfully - Email: {}, Role: {}, Department: {}",
                savedUser.getEmail(), savedUser.getRole(), savedUser.getDepartment());

        return savedUser;
    }

    @Override
    @Transactional
    public UserDTO updateUser(Long userId, UpdateUserProfileDTO profileDTO) {
        log.debug("Password change attempt for user ID: {}", userId);

        // Validate password confirmation
        if (!(profileDTO.getConfirmPassword().equals(profileDTO.getNewPassword()))) {
            log.warn("Password change failed for user ID: {} - Passwords do not match", userId);
            throw new RuntimeException("New password and confirmation password do not match");
        }

        User user = ServiceUtil.getUser(userId, userRepository);

        // Validate old password using password encoder
        if (!passwordEncoder.matches(profileDTO.getOldPassword(), user.getPassword())) {
            log.warn("Password change failed for user ID: {} - Old password is incorrect", userId);
            throw new RuntimeException("Old password is incorrect");
        }

        // Update password and save to database
        user.setPassword(passwordEncoder.encode(profileDTO.getNewPassword()));
        User savedUser = userRepository.save(user);

        log.info("Password changed successfully for user: {}", user.getEmail());
        return UserMapper.mapper.toUserDto(savedUser);
    }

    @Override
    @Transactional
    public void deactivateUser(Long userId) {
        log.debug("User deactivation attempt for user ID: {}", userId);

        User user = ServiceUtil.getUser(userId, userRepository);
        if (user.getStatus() != UserStatus.INACTIVE) {
            user.setStatus(UserStatus.INACTIVE);
            userRepository.save(user);
            log.info("User deactivated successfully - Email: {}", user.getEmail());
        } else {
            log.debug("User {} is already inactive", user.getEmail());
        }
    }

    @Override
    public UserDTO getUserById(Long userId) {
        return UserMapper.mapper.toUserDto(ServiceUtil.getUser(userId, userRepository));
    }

    @Override
    public List<UserDTO> getUsers(User currentUser) {
        if (currentUser.getRole().equals(Role.MANAGER))
            return UserMapper.mapper.toUserDtoList(
                    userRepository.findByDepartment(currentUser.getDepartment()).stream()
                            .filter(u -> u.getStatus() == UserStatus.ACTIVE)
                            .toList()
            );

        return UserMapper.mapper.toUserDtoList(userRepository.findAll().stream()
                .filter(u -> u.getStatus() == UserStatus.ACTIVE)
                .toList()
        );
    }

    @Override
    public List<UserDTO> getUsersByRole(Role role) {
        return UserMapper.mapper.toUserDtoList(userRepository.findByRole(role));
    }

    @Override
    public List<UserDTO> getUsersByDepartment(Department department) {
        return UserMapper.mapper.toUserDtoList(userRepository.findByDepartment(department));
    }

    @Override
    @Transactional
    public void updateUserStatus(Long userId, UserStatus status) {
        log.debug("User status update attempt for user ID: {} to status: {}", userId, status);

        User user = ServiceUtil.getUser(userId, userRepository);
        user.setStatus(status);
        userRepository.save(user);

        log.info("User status updated successfully - Email: {}, New Status: {}", user.getEmail(), status);
    }

    @Override
    @Transactional
    public void updateUserRole(Long userId, Role role) {
        log.debug("Role update attempt for user ID: {} to role: {}", userId, role);

        User user = ServiceUtil.getUser(userId, userRepository);
        user.setRole(role);
        userRepository.save(user);

        log.info("User role updated successfully - Email: {}, New Role: {}", user.getEmail(), role);
    }

    @Override
    public String resetPassword(Long userId) {
        return "";
    }

    @Override
    @Transactional
    public void deleteUser(Long userId) {
        log.debug("User deletion attempt for user ID: {}", userId);

        User user = ServiceUtil.getUser(userId, userRepository);
        userRepository.deleteById(userId);

        log.info("User deleted successfully - Email: {}", user.getEmail());
    }

    @Override
    @Transactional
    public void updateUserDepartment(Long userId, Department newDept, User currentUser) {
        log.debug("Department update attempt for user ID: {} to department: {} by user: {}",
                userId, newDept, currentUser.getEmail());

        User target = ServiceUtil.getUser(userId, userRepository);

        if (!currentUser.getRole().equals(Role.ADMIN) && !currentUser.getRole().equals(Role.MANAGER)) {
            log.warn("Department update denied for user ID: {} - Insufficient permissions for user: {}",
                    userId, currentUser.getEmail());
            throw new AccessDeniedException("You do not have permission to change departments.");
        } else if (currentUser.getRole().equals(Role.MANAGER)
                && !target.getDepartment().equals(currentUser.getDepartment())
        ) {
            log.warn("Department update denied for user ID: {} - Manager can only move employees from their own department, user: {}",
                    userId, currentUser.getEmail());
            throw new AccessDeniedException("Managers can only move employees currently in their own department.");
        }

        target.setDepartment(newDept);
        userRepository.save(target);

        log.info("User department updated successfully - Email: {}, Old Department: {}, New Department: {}",
                target.getEmail(), target.getDepartment(), newDept);
    }
}
