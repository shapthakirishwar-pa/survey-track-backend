package com.pod2.isfcs.dto.response;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.pod2.isfcs.entity.Answer;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ResponseDTO {
    private Long responseId;
    private SurveyDTO survey;
    private UserDTO user;
    private LocalDateTime submittedDate;

    @JsonManagedReference
    private List<Answer> answers;
}
