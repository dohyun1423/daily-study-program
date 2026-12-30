package com.devstudy.study.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.devstudy.study.entity.StudyContent;

public interface StudyContentRepository
        extends JpaRepository<StudyContent, Long> {

        List<StudyContent> findAllByDailyStudy_Id(Long dailyStudyId);
}