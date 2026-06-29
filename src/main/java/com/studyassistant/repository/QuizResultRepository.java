package com.studyassistant.repository;

import com.studyassistant.entity.Note;
import com.studyassistant.entity.QuizResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuizResultRepository extends JpaRepository<QuizResult,Long> {
    List<QuizResult> findByUserEmail(String userEmail);
}
