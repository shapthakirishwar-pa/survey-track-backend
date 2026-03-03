package com.example.reportAndAnalytics.service;

import com.example.reportAndAnalytics.dto.AnalyticsDTO;
import com.example.reportAndAnalytics.dto.ParticipationDTO;
import com.example.reportAndAnalytics.entity.*;
import com.example.reportAndAnalytics.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SurveyReportService {

    @Autowired
    private final SurveyRepository surveyRepository;
    @Autowired
    private final ResponseRepository responseRepository;
    @Autowired
    private final AnswerRepository answerRepository;
    @Autowired
    private final QuestionRepository questionRepository;
    @Autowired
    private final UserRepository userRepository;
    @Autowired
    private final SavedParticipationRepository participationRepo;
    @Autowired
    private final SavedAnalyticsRepository analyticsRepo;


    public ParticipationDTO getParticipationBySurveyId(Long surveyId) {
        // 1. Fetch the survey
        Survey survey = surveyRepository.findById(surveyId)
                .orElseThrow(() -> new RuntimeException("Survey not found"));

        // 2. Fetch responses using the JOIN FETCH method we created
        List<Response> surveyResponses = responseRepository.findBySurvey_SurveyId(surveyId);
        List<User> allUsers = userRepository.findAll();

        long totalCompanyUsers = allUsers.size();

        // --- FIX IS HERE ---
        // Count the responses directly, not the users.
        long respondentCount = surveyResponses.size();
        // -------------------

        // 4. Calculate percentage
        double percentage = totalCompanyUsers > 0
                ? ((double) respondentCount / totalCompanyUsers) * 100
                : 0.0;

        // 5. Handle Anonymity for the participant list/name
        List<String> participantNames = new ArrayList<>();
        if (survey.isAnonymous()) {
            participantNames.add("Anonymous (" + respondentCount + " responses)");
        } else {
            // For non-anonymous, we can still list the users
            participantNames = surveyResponses.stream()
                    .map(r -> r.getUser() != null ? r.getUser().getName() : "Unknown")
                    .distinct()
                    .collect(Collectors.toList());
        }

        return new ParticipationDTO(
                survey.getSurveyId(),
                survey.getTitle(),
                respondentCount,
                percentage,
                participantNames
        );
    }

    public List<ParticipationDTO> getParticipationReport(String department) {
        List<Survey> surveys = surveyRepository.findAll();
        List<Response> responses = responseRepository.findAll();
        List<User> users = userRepository.findAll();

        return surveys.stream()
                .filter(s -> department == null || (s.getCreatedBy() != null && s.getCreatedBy().getDepartment().name().equalsIgnoreCase(department)))
                .map(survey -> {
                    List<Response> surveyResponses = responses.stream()
                            .filter(r -> r.getSurvey().getSurveyId().equals(survey.getSurveyId()))
                            .collect(Collectors.toList());

                    long count = surveyResponses.size();
                    List<String> participantNames = new ArrayList<>();

                    if (survey.isAnonymous()) {
                        participantNames.add("Anonymous");
                    } else {
                        participantNames = surveyResponses.stream()
                                .map(r -> r.getUser() != null ? r.getUser().getName() : "Unknown")
                                .collect(Collectors.toList());
                    }

                    double percentage = calculatePercentage(count, users, department);

                    return new ParticipationDTO(survey.getSurveyId(), survey.getTitle(), count, percentage, participantNames);
                })
                .collect(Collectors.toList());
    }

    public List<AnalyticsDTO> getSurveyAnalytics(Long surveyId) {
        List<Question> questions = questionRepository.findBySurvey_SurveyId(surveyId);
        List<Answer> answers = answerRepository.findByQuestion_Survey_SurveyId(surveyId);

        return questions.stream()
                .filter(q -> !(q instanceof TextQuestion)) // Skip text questions for quantitative analytics
                .map(question -> {
                    AnalyticsDTO dto = new AnalyticsDTO();
                    dto.setQuestionId(question.getQuestionId());
                    dto.setQuestionText(question.getText());

                    // Set type based on Class type
                    String type = question.getClass().getSimpleName().replace("Question", "").toUpperCase();
                    dto.setQuestionType(type);

                    List<Answer> questionAnswers = answers.stream()
                            .filter(a -> a.getQuestion().getQuestionId().equals(question.getQuestionId()))
                            .collect(Collectors.toList());

                    if (question instanceof RatingQuestion) {
                        double avg = questionAnswers.stream()
                                .mapToDouble(a -> Double.parseDouble(a.getAnswerValue()))
                                .average().orElse(0.0);
                        dto.setAverageRating(avg);
                    } else if (question instanceof McqQuestion) {
                        String topOption = questionAnswers.stream()
                                .collect(Collectors.groupingBy(Answer::getAnswerValue, Collectors.counting()))
                                .entrySet().stream()
                                .max(Map.Entry.comparingByValue())
                                .map(Map.Entry::getKey).orElse("N/A");
                        dto.setTopMcqOption(topOption);
                    }
                    return dto;
                }).collect(Collectors.toList());
    }

    private double calculatePercentage(long respondedCount, List<User> allUsers, String department) {
        long totalEligible = (department == null) ? allUsers.size() :
                allUsers.stream().filter(u -> u.getDepartment().name().equalsIgnoreCase(department)).count();
        return totalEligible > 0 ? ((double) respondedCount / totalEligible) * 100 : 0.0;
    }

    public void saveParticipation(ParticipationDTO dto) {
        SavedParticipation entity = SavedParticipation.builder()
                .surveyId(dto.getSurveyId())
                .surveyTitle(dto.getSurveyTitle())
                .totalParticipants((int) dto.getTotalParticipants())
                .participationPercentage(dto.getParticipationPercentage())
                .participantNames(String.join(", ", dto.getParticipants()))
                .savedAt(LocalDateTime.now())
                .build();
        participationRepo.save(entity);
    }

    public void saveAnalytics(Long surveyId, List<AnalyticsDTO> analyticsList) {
        List<SavedAnalytics> entities = analyticsList.stream().map(dto ->
                SavedAnalytics.builder()
                        .surveyId(surveyId)
                        .questionId(dto.getQuestionId())
                        .questionText(dto.getQuestionText())
                        .questionType(dto.getQuestionType())
                        .averageRating(dto.getAverageRating())
                        .topMcqOption(dto.getTopMcqOption())
                        .savedAt(LocalDateTime.now())
                        .build()
        ).collect(Collectors.toList());

        analyticsRepo.saveAll(entities); // Saves the whole list at once
    }
}