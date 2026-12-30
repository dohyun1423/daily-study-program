package com.devstudy.study.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.devstudy.study.entity.QuizOptionEntity;

public interface QuizOptionRepository extends JpaRepository<QuizOptionEntity, Long> {
        List<QuizOptionEntity> findAllByQuiz_IdOrderByOptionNumberAsc(Long quizId);
}