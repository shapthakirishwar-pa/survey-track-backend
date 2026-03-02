package com.pod2.isfcs.service;

import com.pod2.isfcs.dto.response.SurveyDTO;
import com.pod2.isfcs.dto.response.PaginationResponse;
import com.pod2.isfcs.dto.request.SurveyDeclineRequestDTO;
import com.pod2.isfcs.dto.request.SurveyRequestDTO;
import com.pod2.isfcs.entity.Question;
import com.pod2.isfcs.entity.Survey;
import com.pod2.isfcs.entity.User;
import com.pod2.isfcs.security.SecurityUser;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface SurveyService {
    Survey createSurvey(SurveyRequestDTO dto, SecurityUser currentUser);
    SurveyDTO updateSurvey(SurveyRequestDTO dto, Long surveyId, User currentUser);
    void deleteSurvey(Long surveyId, Long userId);
    SurveyDTO getSurveyById(Long surveyId);
    List<SurveyDTO> getAllActiveSurveys();
    List<SurveyDTO> getMySurveys(Long userId);
    void submitSurvey(Long surveyId);
    void publishSurvey(Long surveyId);
    void rejectSurvey(Long surveyId, SurveyDeclineRequestDTO request);
    SurveyDTO closeSurvey(Long surveyId);


    SurveyDTO updateSurveyQuestions(Long surveyId, List<Question> newQuestions, User currentUser);

    // Pagination-enabled methods
    PaginationResponse<SurveyDTO> getAllActiveSurveysPaginated(Pageable pageable);
    PaginationResponse<SurveyDTO> getMySurveysPaginated(Long userId, Pageable pageable);
}
