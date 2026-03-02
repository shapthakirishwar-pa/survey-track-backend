package com.pod2.isfcs.dto.request;

import lombok.Data;

@Data
public class AnswerRequestDTO {
    private Long questionId;
    private String value;
}
