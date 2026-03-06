package com.pod2.isfcs.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.ArrayList;
import java.util.List;

@Entity
@DiscriminatorValue("MCQ")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class McqQuestion extends Question {
    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Option> options = new ArrayList<>();

    @Override
    public void validate() {
        if (options == null || options.isEmpty()) {
            throw new RuntimeException("MCQ must have at least one option.");
        }
    }

    @Override
    public void update(Question question) {
        if (question instanceof McqQuestion mcqQuestion) {
            this.options.clear();
            if (mcqQuestion.getOptions() != null) {
                mcqQuestion.getOptions().forEach(opt -> {
                    opt.setQuestion(this);
                    this.options.add(opt);
                });
            }
        }
    }
}