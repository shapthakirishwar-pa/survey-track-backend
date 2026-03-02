package com.pod2.isfcs.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.pod2.isfcs.entity.Question;
import com.pod2.isfcs.entity.Response;
import com.pod2.isfcs.helper.enums.SurveyStatus;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;


@Data
public class SurveyDTO {
    private Long surveyId;
    private String title;
    private String description;
    private UserDTO createdBy;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private boolean isAnonymous;
    private SurveyStatus status;

    @JsonManagedReference
    private List<Question> questions;

    @JsonIgnore
    private List<Response> responses;
}
