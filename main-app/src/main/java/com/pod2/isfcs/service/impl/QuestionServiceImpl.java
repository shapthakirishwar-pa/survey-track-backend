package com.pod2.isfcs.service.impl;

import com.pod2.isfcs.entity.*;
import com.pod2.isfcs.helper.enums.SurveyStatus;
import com.pod2.isfcs.helper.exception.AccessDeniedException;
import com.pod2.isfcs.repository.QuestionRepository;
import com.pod2.isfcs.repository.SurveyRepository;
import com.pod2.isfcs.service.QuestionService;
import com.pod2.isfcs.dto.response.PaginationResponse;
import com.pod2.isfcs.util.ServiceUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class QuestionServiceImpl implements QuestionService {
    private final SurveyRepository surveyRepository;
    private final QuestionRepository questionRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Question> getQuestionsBySurvey(Long surveyId) {
        log.debug("Fetching questions for survey ID: {}", surveyId);

        List<Question> questions = questionRepository.findBySurvey_SurveyId(surveyId);
        log.info("Retrieved {} questions for survey ID: {}", questions.size(), surveyId);

        return questions;
    }

    @Override
    @Transactional(readOnly = true)
    public Question getQuestionById(Long surveyId, Long questionId) {
        log.debug("Fetching question ID: {} from survey ID: {}", questionId, surveyId);

        Question question = ServiceUtil.getQuestion(questionId, questionRepository);
        log.info("Retrieved question - ID: {}, Text: {}, Survey ID: {}",
                questionId, question.getText(), surveyId);

        return question;
    }

    @Override
    @Transactional
    public Survey addQuestion(Long surveyId, Question question) {
        log.debug("Adding question to survey ID: {}", surveyId);

        if (question == null || question.getText() == null || question.getText().isBlank()) {
            log.error("Question addition failed for survey ID: {} - Question text is required", surveyId);
            throw new RuntimeException("Question text is required");
        }

        Survey survey = ServiceUtil.getSurvey(surveyId, surveyRepository);

        if (survey.getStatus().equals(SurveyStatus.ACTIVE)) {
            log.warn("Question addition denied for survey ID: {} - Survey is ACTIVE", surveyId);
            throw new RuntimeException("Cannot add questions to an active survey");
        }

        question.setSurvey(survey);
        survey.addQuestion(question);

        Survey savedSurvey = surveyRepository.save(survey);
        log.info("Question added successfully to survey ID: {} - Question text: {}",
                surveyId, question.getText());

        return savedSurvey;
    }

    @Override
    @Transactional
    public Question updateQuestion(Long questionId, Question questions, User currentUser) {
        log.debug("Question update attempt for question ID: {}", questionId);

        Question existing = ServiceUtil.getQuestion(questionId, questionRepository);
        Survey survey = existing.getSurvey();

        if (!survey.getCreatedBy().getId().equals(currentUser.getId())) {
            log.warn("Question update denied for question ID: {} - User: {} does not own the survey",
                    questionId, currentUser.getEmail());
            throw new AccessDeniedException();
        }

        if (survey.getStatus().equals(SurveyStatus.ACTIVE)) {
            log.warn("Question update denied for question ID: {} - Survey is ACTIVE", questionId);
            throw new RuntimeException("Survey can't be modified after publishing");
        }

        existing.setText(questions.getText());
        existing.update(questions);
        existing.validate();

        Question savedQuestion = questionRepository.save(existing);
        log.info("Question updated successfully - ID: {}, Text: {}, Updated by: {}",
                questionId, existing.getText(), currentUser.getEmail());

        return savedQuestion;
    }

    @Override
    @Transactional
    public void deleteQuestion(Long questionId) {
        log.debug("Question deletion attempt for question ID: {}", questionId);

        Question question = ServiceUtil.getQuestion(questionId, questionRepository);
        questionRepository.deleteById(questionId);

        log.info("Question deleted successfully - ID: {}, Text: {}", questionId, question.getText());
    }

    @Override
    @Transactional(readOnly = true)
    public PaginationResponse<Question> getQuestionsBySurveyPaginated(Long surveyId, Pageable pageable) {
        log.debug("Fetching questions for survey ID: {} with pagination - Page: {}, Size: {}",
                surveyId, pageable.getPageNumber(), pageable.getPageSize());

        ServiceUtil.getSurvey(surveyId, surveyRepository);
        Page<Question> questionPage = questionRepository.findBySurvey_SurveyId(surveyId, pageable);

        PaginationResponse<Question> response = PaginationResponse.<Question>builder()
                .content(questionPage.getContent())
                .currentPage(questionPage.getNumber())
                .pageSize(questionPage.getSize())
                .totalElements(questionPage.getTotalElements())
                .totalPages(questionPage.getTotalPages())
                .hasNextPage(questionPage.hasNext())
                .hasPreviousPage(questionPage.hasPrevious())
                .isFirst(questionPage.isFirst())
                .isLast(questionPage.isLast())
                .build();

        log.info("Retrieved {} questions for survey ID: {} - Page {}/{}",
                questionPage.getContent().size(), surveyId, questionPage.getNumber() + 1, questionPage.getTotalPages());

        return response;
    }
}
