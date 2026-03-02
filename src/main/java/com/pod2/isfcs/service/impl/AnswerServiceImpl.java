package com.pod2.isfcs.service.impl;

import com.pod2.isfcs.entity.*;
import com.pod2.isfcs.service.AnswerService;
import jakarta.validation.ValidationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class AnswerServiceImpl implements AnswerService {
    @Value("${validation.answer.text.max-length}")
    private int maxTextLength;

    // Tolerance for float comparison to handle precision issues
    private static final float FLOAT_COMPARISON_TOLERANCE = 0.001f;

    @Override
    public void validateAnswer(Answer answer, Question question) {
        if (answer == null) {
            log.error("Answer object cannot be null");
            throw new ValidationException("Answer object cannot be null");
        }

        if (question == null) {
            log.error("Question object cannot be null");
            throw new ValidationException("Question object cannot be null");
        }

        if (question.getText() == null || question.getText().isBlank()) {
            log.error("Question text is missing for question ID: {}", question.getQuestionId());
            throw new ValidationException("Question text is missing");
        }

        String value = answer.getAnswerValue();

        if (value == null || value.isBlank()) {
            log.warn("Answer is empty for question ID: {} ({})", question.getQuestionId(), question.getText());
            throw new ValidationException("Answer cannot be empty for question: " + question.getText());
        }

        try {
            switch (question) {
                case McqQuestion mcq -> validateMcq(value, mcq);
                case RatingQuestion rating -> validateRating(value, rating);
                case TextQuestion textQ -> validateText(value, textQ);
                default -> {
                    log.error("Unknown question type: {} for question ID: {}", question.getClass().getSimpleName(), question.getQuestionId());
                    throw new ValidationException("Unsupported question type: " + question.getClass().getSimpleName());
                }
            }
            log.debug("Answer validated successfully for question ID: {}", question.getQuestionId());
        } catch (ValidationException ve) {
            log.warn("Validation failed for question ID: {} - {}", question.getQuestionId(), ve.getMessage());
            throw ve;
        } catch (Exception e) {
            log.error("Unexpected error during answer validation for question ID: {}", question.getQuestionId(), e);
            throw new ValidationException("An unexpected error occurred during validation: " + e.getMessage());
        }
    }

    private void validateMcq(String value, McqQuestion mcq) {
        if (mcq.getOptions() == null || mcq.getOptions().isEmpty()) {
            log.error("MCQ question ID: {} has no options configured", mcq.getQuestionId());
            throw new ValidationException("MCQ has no options configured");
        }

        try {
            Long selectedOptionId = Long.parseLong(value);
            boolean validOption = mcq.getOptions().stream()
                    .anyMatch(opt -> opt != null && opt.getOptionId() != null &&
                             opt.getOptionId().equals(selectedOptionId));

            if (!validOption) {
                log.warn("Invalid option ID: {} selected for MCQ question ID: {}", selectedOptionId, mcq.getQuestionId());
                throw new ValidationException("The selected option ID " + selectedOptionId +
                        " is not valid for question: " + mcq.getText());
            }
        } catch (NumberFormatException e) {
            log.warn("Non-numeric value '{}' provided for MCQ question ID: {}", value, mcq.getQuestionId());
            throw new ValidationException("MCQ answer must be a valid numeric Option ID. Received: " + value);
        }
    }

    private void validateRating(String value, RatingQuestion rating) {
        if (rating.getMinRating() >= rating.getMaxRating()) {
            log.error("Invalid rating range for question ID: {} - minRating: {} >= maxRating: {}",
                    rating.getQuestionId(), rating.getMinRating(), rating.getMaxRating());
            throw new ValidationException("Invalid rating configuration for this question");
        }

        try {
            float floatValue = Float.parseFloat(value);

            // Use tolerance for float comparison to handle precision issues
            if (floatValue < (rating.getMinRating() - FLOAT_COMPARISON_TOLERANCE) ||
                floatValue > (rating.getMaxRating() + FLOAT_COMPARISON_TOLERANCE)) {
                log.warn("Rating value: {} out of range [{}, {}] for question ID: {}",
                        floatValue, rating.getMinRating(), rating.getMaxRating(), rating.getQuestionId());
                throw new ValidationException("Rating must be between " + rating.getMinRating() +
                        " and " + rating.getMaxRating() + ". Received: " + floatValue);
            }
        } catch (NumberFormatException e) {
            log.warn("Non-numeric value '{}' provided for rating question ID: {}", value, rating.getQuestionId());
            throw new ValidationException("Rating must be a valid decimal number. Received: " + value);
        }
    }

    private void validateText(String value, TextQuestion textQ) {
        if (value.length() > maxTextLength) {
            log.warn("Text answer length: {} exceeds maximum: {} for question ID: {}",
                    value.length(), maxTextLength, textQ.getQuestionId());
            throw new ValidationException("Text answer exceeds the maximum allowed length of " + maxTextLength + " characters.");
        }
    }
}
