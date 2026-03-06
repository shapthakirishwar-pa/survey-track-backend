package com.pod2.isfcs.repository;

import com.pod2.isfcs.entity.Answer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnswerRepository extends JpaRepository<Answer, Long> {
    List<Answer> findByQuestion_QuestionId(Long questionId);
    List<Answer> findByResponse_ResponseId(Long responseId);

    // Pagination-enabled methods
    Page<Answer> findByQuestion_QuestionId(Long questionId, Pageable pageable);
    Page<Answer> findByResponse_ResponseId(Long responseId, Pageable pageable);
}
