package com.pod2.isfcs.service;

import com.pod2.isfcs.entity.Question;
import com.pod2.isfcs.entity.Survey;
import com.pod2.isfcs.entity.User;
import com.pod2.isfcs.dto.response.PaginationResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface QuestionService {
    Survey addQuestion(Long surveyId, Question question);
    Question updateQuestion(Long questionId, Question questions, User currentUser);

    @Transactional
    void deleteQuestion(Long questionId);

    List<Question> getQuestionsBySurvey(Long surveyId);
    Question getQuestionById(Long surveyId, Long questionId);

    // Pagination-enabled method
    PaginationResponse<Question> getQuestionsBySurveyPaginated(Long surveyId, Pageable pageable);
}
