package com.pod2.isfcs.service.impl;

import com.pod2.isfcs.helper.exception.AccessDeniedException;
import com.pod2.isfcs.repository.SurveyRepository;
import com.pod2.isfcs.dto.response.SurveyDTO;
import com.pod2.isfcs.dto.response.PaginationResponse;
import com.pod2.isfcs.dto.request.SurveyDeclineRequestDTO;
import com.pod2.isfcs.dto.request.SurveyRequestDTO;
import com.pod2.isfcs.entity.*;
import com.pod2.isfcs.helper.enums.Role;
import com.pod2.isfcs.helper.enums.SurveyStatus;
import com.pod2.isfcs.helper.exception.SurveyNotFoundException;
import com.pod2.isfcs.mapper.SurveyMapper;
import com.pod2.isfcs.service.SurveyService;
import com.pod2.isfcs.security.SecurityUser;
import com.pod2.isfcs.service.events.SurveyPublishedEvent;
import com.pod2.isfcs.service.events.SurveyRejectedEvent;
import com.pod2.isfcs.service.events.SurveySubmittedEvent;
import com.pod2.isfcs.util.ServiceUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class SurveyServiceImpl implements SurveyService {
    private final SurveyRepository surveyRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional
    public Survey createSurvey(SurveyRequestDTO dto, SecurityUser currentUser) {
        log.debug("Survey creation attempt for title: {}", dto.getTitle());

        if (dto.getTitle() == null || dto.getTitle().isBlank()) {
            log.error("Survey creation failed - Title is required");
            throw new RuntimeException("Survey title is required");
        }

        User user = currentUser.getUser();
        Survey survey = Survey.builder()
                .title(dto.getTitle())
                .description(dto.getDescription())
                .createdBy(user)
                .startDate(dto.getStartDate())
                .endDate(dto.getEndDate())
                .isAnonymous(dto.isAnonymous())
                .status(SurveyStatus.DRAFT)
                .build();

        if (dto.getQuestions() != null && !dto.getQuestions().isEmpty()) {
            validateAndLinkQuestions(survey, dto.getQuestions());
            survey.setQuestions(dto.getQuestions());
        }

        Survey savedSurvey = surveyRepository.save(survey);
        log.info("Survey created successfully - Title: {}, ID: {}, Created by: {}",
                savedSurvey.getTitle(), savedSurvey.getSurveyId(), user.getEmail());

        return savedSurvey;
    }

    @Override
    @Transactional
    public SurveyDTO updateSurvey(SurveyRequestDTO dto, Long surveyId, User currentUser) {
        log.debug("Survey update attempt for survey ID: {}", surveyId);

        Survey existing = ServiceUtil.getSurvey(surveyId, surveyRepository);

        if (!existing.getCreatedBy().getId().equals(currentUser.getId())) {
            log.warn("Survey update denied for survey ID: {} - User: {} does not own the survey",
                    surveyId, currentUser.getEmail());
            throw new AccessDeniedException();
        }

        if (existing.getStatus() != SurveyStatus.DRAFT) {
            log.warn("Survey update denied for survey ID: {} - Survey status is {}, only DRAFT surveys can be updated",
                    surveyId, existing.getStatus());
            throw new RuntimeException("Only draft surveys can be updated");
        }

        existing.setTitle(dto.getTitle());
        existing.setDescription(dto.getDescription());
        existing.setStartDate(dto.getStartDate());
        existing.setEndDate(dto.getEndDate());
        existing.setAnonymous(dto.isAnonymous());

        surveyRepository.save(existing);
        log.info("Survey updated successfully - ID: {}, Title: {}, Updated by: {}",
                surveyId, existing.getTitle(), currentUser.getEmail());

        return SurveyMapper.mapper.toSurveyDto(existing);
    }

    @Override
    public List<SurveyDTO> getMySurveys(Long userId) {
        log.debug("Fetching surveys created by user ID: {}", userId);

        List<Survey> surveys = surveyRepository.findByCreatedBy_Id(userId);
        log.info("Retrieved {} surveys for user ID: {}", surveys.size(), userId);

        return SurveyMapper.mapper.toSurveyDtoList(surveys);
    }

    @Override
    @Transactional
    public void submitSurvey(Long surveyId) {
        log.debug("Survey submission attempt for survey ID: {}", surveyId);

        Survey survey = ServiceUtil.getSurvey(surveyId, surveyRepository);

        if (survey.getStatus() != SurveyStatus.DRAFT) {
            log.warn("Survey submission denied for survey ID: {} - Survey status is {}, only DRAFT surveys can be submitted",
                    surveyId, survey.getStatus());
            throw new RuntimeException("Only draft surveys can be submitted for approval");
        }

        survey.setStatus(SurveyStatus.PENDING_APPROVAL);
        surveyRepository.save(survey);

        log.info("Survey submitted for approval - ID: {}, Title: {}, Created by: {}",
                surveyId, survey.getTitle(), survey.getCreatedBy().getEmail());

        eventPublisher.publishEvent(new SurveySubmittedEvent(
                surveyId, survey.getTitle(), survey.getCreatedBy().getName()
        ));
    }

    @Override
    @Transactional
    public void rejectSurvey(Long surveyId, SurveyDeclineRequestDTO request) {
        log.debug("Survey rejection attempt for survey ID: {}", surveyId);

        Survey survey = ServiceUtil.getSurvey(surveyId, surveyRepository);

        if (survey.getStatus() == SurveyStatus.REJECTED) {
            log.warn("Survey rejection denied for survey ID: {} - Survey is already rejected", surveyId);
            throw new RuntimeException("Survey is already rejected");
        }

        survey.setStatus(SurveyStatus.REJECTED);
        surveyRepository.save(survey);

        log.info("Survey rejected - ID: {}, Title: {}, Reason: {}",
                surveyId, survey.getTitle(), request.reason());

        eventPublisher.publishEvent(new SurveyRejectedEvent(
                survey.getCreatedBy().getId(), survey.getTitle(), request.reason()
        ));
    }

    @Override
    @Transactional
    public void deleteSurvey(Long surveyId, Long userId) {
        log.debug("Survey deletion attempt for survey ID: {} by user ID: {}", surveyId, userId);

        Survey survey = ServiceUtil.getSurvey(surveyId, surveyRepository);

        if (!userId.equals(survey.getCreatedBy().getId()) && !survey.getCreatedBy().getRole().equals(Role.ADMIN)) {
            log.warn("Survey deletion denied for survey ID: {} - User ID: {} does not own the survey",
                    surveyId, userId);
            throw new AccessDeniedException();
        }

        surveyRepository.deleteById(surveyId);
        log.info("Survey deleted successfully - ID: {}, Title: {}, Deleted by user ID: {}",
                surveyId, survey.getTitle(), userId);
    }

    @Override
    @Transactional
    public SurveyDTO updateSurveyQuestions(Long surveyId, List<Question> newQuestions, User currentUser) {
        log.debug("Survey questions update attempt for survey ID: {}", surveyId);

        Survey survey = ServiceUtil.getSurvey(surveyId, surveyRepository);

        if (!survey.getCreatedBy().getId().equals(currentUser.getId())) {
            log.warn("Survey questions update denied for survey ID: {} - User: {} does not own the survey",
                    surveyId, currentUser.getEmail());
            throw new AccessDeniedException();
        }

        if (survey.getStatus().equals(SurveyStatus.ACTIVE)) {
            log.warn("Survey questions update denied for survey ID: {} - Survey is ACTIVE", surveyId);
            throw new RuntimeException("Survey can't be modified after publishing");
        }

        validateAndLinkQuestions(survey, newQuestions);
        survey.getQuestions().clear();
        survey.getQuestions().addAll(newQuestions);

        Survey savedSurvey = surveyRepository.save(survey);
        log.info("Survey questions updated successfully - ID: {}, Questions count: {}, Updated by: {}",
                surveyId, newQuestions.size(), currentUser.getEmail());

        return SurveyMapper.mapper.toSurveyDto(savedSurvey);
    }

    private void validateAndLinkQuestions(Survey survey, List<Question> questions) {
        if (questions == null || questions.isEmpty()) {
            log.warn("Survey questions validation failed - No questions provided for survey ID: {}", survey.getSurveyId());
            throw new RuntimeException("Survey must have at least one question");
        }

        for (Question q : questions) {
            q.setSurvey(survey);

            if (q instanceof McqQuestion mcq && mcq.getOptions() != null) {
                mcq.getOptions().forEach(option -> option.setQuestion(mcq));
            }
            q.validate(); // Polymorphic validation
        }

        log.debug("Survey questions validated and linked successfully - Survey ID: {}, Questions count: {}",
                survey.getSurveyId(), questions.size());
    }

    @Override
    @Transactional
    public void publishSurvey(Long surveyId) {
        log.debug("Survey publication attempt for survey ID: {}", surveyId);

        Survey survey = ServiceUtil.getSurvey(surveyId, surveyRepository);
        survey.setStatus(SurveyStatus.ACTIVE);
        surveyRepository.save(survey);

        log.info("Survey published successfully - ID: {}, Title: {}, Created by: {}",
                surveyId, survey.getTitle(), survey.getCreatedBy().getEmail());

        eventPublisher.publishEvent(new SurveyPublishedEvent(
                surveyId, survey.getTitle(), survey.getCreatedBy().getId()
        ));
    }

    @Override
    public List<SurveyDTO> getAllActiveSurveys() {
        log.debug("Fetching all active surveys");

        List<Survey> surveys = surveyRepository.findByStatus(SurveyStatus.ACTIVE);
        log.info("Retrieved {} active surveys", surveys.size());

        return SurveyMapper.mapper.toSurveyDtoList(surveys);
    }

    @Override
    public SurveyDTO getSurveyById(Long surveyId) {
        log.debug("Fetching survey with ID: {}", surveyId);

        Survey survey = ServiceUtil.getSurvey(surveyId, surveyRepository);
        log.info("Retrieved survey - ID: {}, Title: {}", surveyId, survey.getTitle());

        return SurveyMapper.mapper.toSurveyDto(survey);
    }

    @Override
    @Transactional
    public SurveyDTO closeSurvey(Long surveyId) {
        log.debug("Survey closure attempt for survey ID: {}", surveyId);

        Survey survey = ServiceUtil.getSurvey(surveyId, surveyRepository);
        survey.setStatus(SurveyStatus.CLOSED);
        surveyRepository.save(survey);

        log.info("Survey closed successfully - ID: {}, Title: {}", surveyId, survey.getTitle());

        return SurveyMapper.mapper.toSurveyDto(survey);
    }

    @Override
    public PaginationResponse<SurveyDTO> getAllActiveSurveysPaginated(Pageable pageable) {
        log.debug("Fetching active surveys with pagination - Page: {}, Size: {}",
                pageable.getPageNumber(), pageable.getPageSize());

        Page<Survey> surveyPage = surveyRepository.findByStatus(SurveyStatus.ACTIVE, pageable);

        PaginationResponse<SurveyDTO> response = PaginationResponse.<SurveyDTO>builder()
                .content(SurveyMapper.mapper.toSurveyDtoList(surveyPage.getContent()))
                .currentPage(surveyPage.getNumber())
                .pageSize(surveyPage.getSize())
                .totalElements(surveyPage.getTotalElements())
                .totalPages(surveyPage.getTotalPages())
                .hasNextPage(surveyPage.hasNext())
                .hasPreviousPage(surveyPage.hasPrevious())
                .isFirst(surveyPage.isFirst())
                .isLast(surveyPage.isLast())
                .build();

        log.info("Retrieved {} active surveys - Page {}/{}",
                surveyPage.getContent().size(), surveyPage.getNumber() + 1, surveyPage.getTotalPages());

        return response;
    }

    @Override
    public PaginationResponse<SurveyDTO> getMySurveysPaginated(Long userId, Pageable pageable) {
        log.debug("Fetching surveys for user ID: {} with pagination - Page: {}, Size: {}",
                userId, pageable.getPageNumber(), pageable.getPageSize());

        Page<Survey> surveyPage = surveyRepository.findByCreatedBy_Id(userId, pageable);

        PaginationResponse<SurveyDTO> response = PaginationResponse.<SurveyDTO>builder()
                .content(SurveyMapper.mapper.toSurveyDtoList(surveyPage.getContent()))
                .currentPage(surveyPage.getNumber())
                .pageSize(surveyPage.getSize())
                .totalElements(surveyPage.getTotalElements())
                .totalPages(surveyPage.getTotalPages())
                .hasNextPage(surveyPage.hasNext())
                .hasPreviousPage(surveyPage.hasPrevious())
                .isFirst(surveyPage.isFirst())
                .isLast(surveyPage.isLast())
                .build();

        log.info("Retrieved {} surveys for user ID: {} - Page {}/{}",
                surveyPage.getContent().size(), userId, surveyPage.getNumber() + 1, surveyPage.getTotalPages());

        return response;
    }
}