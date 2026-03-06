package com.pod2.isfcs.dto.request;


import com.pod2.isfcs.helper.enums.Department;
import com.pod2.isfcs.helper.enums.Role;
import com.pod2.isfcs.helper.enums.UserStatus;
import lombok.Data;

@Data
public class UpdateUserProfileDTO {
    private Role role;
    private UserStatus status;
    private Department department;

    private String oldPassword;
    private String newPassword;
    private String confirmPassword;
}
