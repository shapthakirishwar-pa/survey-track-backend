package com.pod2.isfcs.service;

import com.pod2.isfcs.dto.request.UpdateUserProfileDTO;
import com.pod2.isfcs.dto.response.UserDTO;
import com.pod2.isfcs.dto.request.RegisterRequestDTO;
import com.pod2.isfcs.entity.User;
import com.pod2.isfcs.helper.enums.Department;
import com.pod2.isfcs.helper.enums.Role;
import com.pod2.isfcs.helper.enums.UserStatus;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface UserService {
    User createUser(RegisterRequestDTO request);
    UserDTO getUserById(Long userId);
    List<UserDTO> getUsers(User currentUser);

    @Transactional
    void updateUserStatus(Long userId, UserStatus status);

    @Transactional
    void updateUserRole(Long userId, Role role);

    @Transactional
    void updateUserDepartment(Long userId, Department newDept, User currentUser);

    String resetPassword(Long userId);

    @Transactional
    void deleteUser(Long userId);


    UserDTO updateUser(Long userId, UpdateUserProfileDTO profileDTO);

    @Transactional
    void deactivateUser(Long userId);

    List<UserDTO> getUsersByRole(Role role);
    List<UserDTO> getUsersByDepartment(Department department);

}
