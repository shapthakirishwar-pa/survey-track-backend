package com.pod2.isfcs.service.impl;

import com.pod2.isfcs.repository.ParticipationTrackerRepository;
import com.pod2.isfcs.repository.QuestionRepository;
import com.pod2.isfcs.repository.ResponseRepository;
import com.pod2.isfcs.repository.SurveyRepository;
import com.pod2.isfcs.dto.response.ResponseDTO;
import com.pod2.isfcs.dto.response.PaginationResponse;
import com.pod2.isfcs.dto.request.AnswerRequestDTO;
import com.pod2.isfcs.dto.request.ResponseRequestDTO;
import com.pod2.isfcs.entity.*;
import com.pod2.isfcs.helper.enums.SurveyStatus;
import com.pod2.isfcs.helper.exception.DuplicateSubmissionException;
import com.pod2.isfcs.helper.exception.SurveyExpiredException;
import com.pod2.isfcs.mapper.ResponseMapper;
import com.pod2.isfcs.service.AnswerService;
import com.pod2.isfcs.service.ResponseService;
import com.pod2.isfcs.util.ServiceUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ResponseServiceImpl implements ResponseService {
    private final ResponseRepository responseRepository;
    private final ParticipationTrackerRepository trackerRepository;
    private final QuestionRepository questionRepository;
    private final AnswerService answerService;
    private final SurveyRepository surveyRepository;

    @Override
    @Transactional
    public ResponseDTO submitResponse(Long surveyId, ResponseRequestDTO request, User currentUser) {
        log.debug("Response submission attempt for survey ID: {}, User: {}",
                surveyId, currentUser != null ? currentUser.getEmail() : "anonymous");

        // Validate input
        if (request == null || request.getAnswers() == null || request.getAnswers().isEmpty()) {
            log.error("Response submission failed for survey ID: {} - No answers provided", surveyId);
            throw new RuntimeException("Response must contain at least one answer");
        }

        Survey survey = ServiceUtil.getSurvey(surveyId, surveyRepository);
        validateSurveyAccess(survey, currentUser);

        Response response = Response.builder()
                .survey(survey)
                .user(survey.isAnonymous() ? null : currentUser)
                .answers(new ArrayList<>())
                .build();

        for (AnswerRequestDTO ansReq : request.getAnswers()) {
            if (ansReq == null || ansReq.getQuestionId() == null) {
                log.error("Response submission failed for survey ID: {} - Invalid answer request", surveyId);
                throw new RuntimeException("All answers must have a valid question ID");
            }

            Question question = questionRepository.findById(ansReq.getQuestionId())
                    .orElseThrow(() -> {
                        log.error("Response submission failed - Question ID: {} not found", ansReq.getQuestionId());
                        return new RuntimeException("Question not found: " + ansReq.getQuestionId());
                    });

            if (!question.getSurvey().getSurveyId().equals(surveyId)) {
                log.error("Response submission failed for survey ID: {} - Question: {} does not belong to this survey",
                        surveyId, ansReq.getQuestionId());
                throw new RuntimeException("Question does not belong to this survey");
            }

            Answer answer = Answer.builder()
                    .response(response)
                    .question(question)
                    .answerValue(ansReq.getValue())
                    .build();

            answerService.validateAnswer(answer, question);
            response.getAnswers().add(answer);
        }

        Response savedResponse = responseRepository.save(response);
        trackUserParticipation(survey, currentUser);

        log.info("Response submitted successfully for survey ID: {}, Total answers: {}, User: {}",
                surveyId, response.getAnswers().size(),
                currentUser != null ? currentUser.getEmail() : "anonymous");

        return ResponseMapper.mapper.toResponseDto(savedResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isSubmissionValid(Response response) {
        log.debug("Validating response submission for response ID: {}", response.getResponseId());

        boolean isValid = surveyRepository.findById(response.getSurvey().getSurveyId())
                .map(s -> s.getStatus() == SurveyStatus.ACTIVE)
                .orElse(false);

        log.debug("Response submission validation result: {} for response ID: {}", isValid, response.getResponseId());
        return isValid;
    }

    @Override
    @Transactional
    public void deleteResponse(Long responseId) {
        log.debug("Response deletion attempt for response ID: {}", responseId);

        Response response = ServiceUtil.getResponse(responseId, responseRepository);
        responseRepository.deleteById(responseId);

        log.info("Response deleted successfully - ID: {}, Survey ID: {}",
                responseId, response.getSurvey().getSurveyId());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ResponseDTO> getResponsesBySurveyId(Long surveyId) {
        log.debug("Fetching responses for survey ID: {}", surveyId);

        ServiceUtil.getSurvey(surveyId, surveyRepository);
        List<ResponseDTO> responses = ResponseMapper.mapper.toResponseDtoList(
                responseRepository.findBySurvey_SurveyId(surveyId)
        );

        log.info("Retrieved {} responses for survey ID: {}", responses.size(), surveyId);
        return responses;
    }

    @Override
    @Transactional(readOnly = true)
    public PaginationResponse<ResponseDTO> getResponsesBySurveyIdPaginated(Long surveyId, Pageable pageable) {
        log.debug("Fetching responses for survey ID: {} with pagination - Page: {}, Size: {}",
                surveyId, pageable.getPageNumber(), pageable.getPageSize());

        ServiceUtil.getSurvey(surveyId, surveyRepository);
        Page<Response> responsePage = responseRepository.findBySurvey_SurveyId(surveyId, pageable);

        PaginationResponse<ResponseDTO> response = PaginationResponse.<ResponseDTO>builder()
                .content(ResponseMapper.mapper.toResponseDtoList(responsePage.getContent()))
                .currentPage(responsePage.getNumber())
                .pageSize(responsePage.getSize())
                .totalElements(responsePage.getTotalElements())
                .totalPages(responsePage.getTotalPages())
                .hasNextPage(responsePage.hasNext())
                .hasPreviousPage(responsePage.hasPrevious())
                .isFirst(responsePage.isFirst())
                .isLast(responsePage.isLast())
                .build();

        log.info("Retrieved {} responses for survey ID: {} - Page {}/{}",
                responsePage.getContent().size(), surveyId, responsePage.getNumber() + 1, responsePage.getTotalPages());

        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public PaginationResponse<ResponseDTO> getResponsesByUserIdPaginated(Long userId, Pageable pageable) {
        log.debug("Fetching responses for user ID: {} with pagination - Page: {}, Size: {}",
                userId, pageable.getPageNumber(), pageable.getPageSize());

        Page<Response> responsePage = responseRepository.findByUser_Id(userId, pageable);

        PaginationResponse<ResponseDTO> response = PaginationResponse.<ResponseDTO>builder()
                .content(ResponseMapper.mapper.toResponseDtoList(responsePage.getContent()))
                .currentPage(responsePage.getNumber())
                .pageSize(responsePage.getSize())
                .totalElements(responsePage.getTotalElements())
                .totalPages(responsePage.getTotalPages())
                .hasNextPage(responsePage.hasNext())
                .hasPreviousPage(responsePage.hasPrevious())
                .isFirst(responsePage.isFirst())
                .isLast(responsePage.isLast())
                .build();

        log.info("Retrieved {} responses for user ID: {} - Page {}/{}",
                responsePage.getContent().size(), userId, responsePage.getNumber() + 1, responsePage.getTotalPages());

        return response;
    }

    private void validateSurveyAccess(Survey survey, User submittingUser) {
        log.debug("Validating survey access for survey ID: {}", survey.getSurveyId());

        if (survey.getStatus() != SurveyStatus.ACTIVE) {
            log.warn("Survey access validation failed for survey ID: {} - Survey status is {}",
                    survey.getSurveyId(), survey.getStatus());
            throw new RuntimeException("This survey is not accepting responses");
        }

        if (survey.getEndDate() != null && LocalDateTime.now().isAfter(survey.getEndDate())) {
            log.warn("Survey access validation failed for survey ID: {} - Survey has expired",
                    survey.getSurveyId());
            throw new SurveyExpiredException();
        }

        if (submittingUser != null) {
            boolean alreadyParticipated = trackerRepository.existsBySurvey_SurveyIdAndUser_Id(
                    survey.getSurveyId(),
                    submittingUser.getId()
            );
            if (alreadyParticipated) {
                log.warn("Survey access validation failed for survey ID: {} - User: {} has already participated",
                        survey.getSurveyId(), submittingUser.getEmail());
                throw new DuplicateSubmissionException();
            }
        }

        log.debug("Survey access validation passed for survey ID: {}", survey.getSurveyId());
    }

    private void trackUserParticipation(Survey survey, User user) {
        log.debug("Tracking participation for survey ID: {}, User: {}",
                survey.getSurveyId(), user != null ? user.getEmail() : "anonymous");

        ParticipationTracker tracker = ParticipationTracker.builder()
                .survey(survey)
                .user(user)
                .participatedAt(LocalDateTime.now())
                .build();

        trackerRepository.save(tracker);
        log.debug("Participation tracked successfully for survey ID: {}", survey.getSurveyId());
    }
}