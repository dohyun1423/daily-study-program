package com.devstudy.study.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.devstudy.study.entity.QuizEntity;

public interface QuizRepository extends JpaRepository<QuizEntity, Long> {

    Optional<QuizEntity> findByStudyContent_Id(Long studyContentId);
}
