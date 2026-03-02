package com.pod2.isfcs.repository;

import com.pod2.isfcs.entity.Option;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OptionRepository extends JpaRepository<Option, Long> {
    List<Option> findByQuestion_QuestionId(Long questionId);
    void deleteByQuestion_QuestionId(Long questionId);
}