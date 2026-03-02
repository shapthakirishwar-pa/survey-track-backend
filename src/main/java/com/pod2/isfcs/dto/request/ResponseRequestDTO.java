package com.pod2.isfcs.dto.request;

import lombok.Data;

import java.util.List;

@Data
public class ResponseRequestDTO {
    private List<AnswerRequestDTO> answers;
    private Boolean isAnonymous;
}
