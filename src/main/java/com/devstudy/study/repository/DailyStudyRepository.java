package com.devstudy.study.repository;

import java.time.LocalDate;

import org.springframework.data.jpa.repository.JpaRepository;

import com.devstudy.study.entity.DailyStudy;

public interface DailyStudyRepository
        extends JpaRepository<DailyStudy, Long> {

    boolean existsByStudyDate(LocalDate studyDate);
}