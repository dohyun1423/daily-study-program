package com.devstudy.study.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "daily_study")
public class DailyStudy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "study_date", nullable = false, unique = true)
    private LocalDate studyDate;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    protected DailyStudy() {
    }

    public DailyStudy(LocalDate studyDate) {
        this.studyDate = studyDate;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public LocalDate getStudyDate() {
        return studyDate;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}