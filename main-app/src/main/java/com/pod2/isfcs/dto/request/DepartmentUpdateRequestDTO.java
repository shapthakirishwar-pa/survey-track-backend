package com.pod2.isfcs.dto.request;

import com.pod2.isfcs.helper.enums.Department;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DepartmentUpdateRequestDTO {
    @NotNull
    private Department department;
}
