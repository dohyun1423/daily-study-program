package com.devstudy.study.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.devstudy.study.entity.DailyStudy;

public interface DailyStudyRepository extends JpaRepository<DailyStudy, Long> {

    boolean existsByStudyDate(LocalDate studyDate);

    Optional<DailyStudy> findByStudyDate(LocalDate studyDate);

    @Query("""
            select d.studyDate
            from DailyStudy d
            where d.studyDate between :startDate and :endDate
            """)
    List<LocalDate> findStudyDatesBetween(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);
}
