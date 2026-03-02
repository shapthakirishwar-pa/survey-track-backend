package com.pod2.isfcs.dto.response;

import com.pod2.isfcs.helper.enums.Department;
import com.pod2.isfcs.helper.enums.Role;
import com.pod2.isfcs.helper.enums.UserStatus;
import lombok.Data;


@Data
public class UserDTO {
    private Long id;
    private String name;
    private Role role;
    private String email;
    private Department department;
    private UserStatus status;
}
