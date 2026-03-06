package com.pod2.isfcs.util;

import com.pod2.isfcs.entity.Question;
import com.pod2.isfcs.entity.Response;
import com.pod2.isfcs.entity.Survey;
import com.pod2.isfcs.entity.User;
import com.pod2.isfcs.helper.exception.SurveyNotFoundException;
import com.pod2.isfcs.helper.exception.UserNotFoundException;
import com.pod2.isfcs.repository.QuestionRepository;
import com.pod2.isfcs.repository.ResponseRepository;
import com.pod2.isfcs.repository.SurveyRepository;
import com.pod2.isfcs.repository.UserRepository;


public final class ServiceUtil {
    private ServiceUtil() {}

    public static User getUser(Long userId, UserRepository userRepository) {
        return userRepository.findById(userId).orElseThrow(
                () -> new UserNotFoundException(userId)
        );
    }

    public static Survey getSurvey(Long surveyId, SurveyRepository surveyRepository) {
        return surveyRepository.findById(surveyId).orElseThrow(
                () -> new SurveyNotFoundException(surveyId)
        );
    }

    public static Question getQuestion(Long questionId, QuestionRepository questionRepository) {
        return questionRepository.findById(questionId).orElseThrow(
                () -> new RuntimeException("Question not found")
        );
    }

    public static Response getResponse(Long responseId, ResponseRepository responseRepository) {
        return responseRepository.findById(responseId).orElseThrow(
                () -> new RuntimeException("Response not found")
        );
    }
}
