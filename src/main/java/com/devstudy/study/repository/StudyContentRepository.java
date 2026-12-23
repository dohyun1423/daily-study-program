package com.devstudy.study.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.devstudy.study.entity.StudyContent;

public interface StudyContentRepository
        extends JpaRepository<StudyContent, Long> {
}