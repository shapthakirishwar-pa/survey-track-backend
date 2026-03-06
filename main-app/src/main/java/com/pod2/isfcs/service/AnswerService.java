package com.pod2.isfcs.service;

import com.pod2.isfcs.entity.Answer;
import com.pod2.isfcs.entity.Question;

public interface AnswerService {
    void validateAnswer(Answer answer, Question question);
}
