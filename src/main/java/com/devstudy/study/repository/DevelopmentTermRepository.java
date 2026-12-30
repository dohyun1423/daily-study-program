package com.devstudy.study.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.devstudy.study.entity.DevelopmentTerm;

public interface DevelopmentTermRepository extends JpaRepository<DevelopmentTerm, Long> {
        Optional<DevelopmentTerm> findByDailyStudy_Id(Long dailyStudyId);
}