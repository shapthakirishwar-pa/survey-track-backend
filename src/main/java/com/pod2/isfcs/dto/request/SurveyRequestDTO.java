package com.pod2.isfcs.dto.request;

import com.pod2.isfcs.entity.Question;

import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SurveyRequestDTO {
    private String title;
    private String description;

    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private boolean isAnonymous;

    private List<Question> questions;
}
