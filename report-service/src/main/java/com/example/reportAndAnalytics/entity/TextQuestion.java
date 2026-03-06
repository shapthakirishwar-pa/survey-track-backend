package com.example.reportAndAnalytics.entity;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@DiscriminatorValue("TEXT")
@Getter
@Setter
@AllArgsConstructor
@SuperBuilder
public class TextQuestion extends Question {
    @Override
    public void validate() {
        if (this.getText() == null || this.getText().isBlank()) {
            throw new RuntimeException("Text question cannot be empty.");
        }
    }
}