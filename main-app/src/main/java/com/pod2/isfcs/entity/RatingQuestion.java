package com.pod2.isfcs.entity;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@DiscriminatorValue("RATING")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class RatingQuestion extends Question {
    @Builder.Default
    private float minRating = 1.0f;
    @Builder.Default
    private float maxRating = 5.0f;

    @Override
    public void validate() {
        if (minRating >= maxRating) {
            throw new RuntimeException("Min rating must be less than max rating.");
        }
    }

    @Override
    public void update(Question question) {
        if (question instanceof RatingQuestion ratingQuestion) {
            this.minRating = ratingQuestion.getMinRating();
            this.maxRating = ratingQuestion.getMaxRating();
        }
    }
}