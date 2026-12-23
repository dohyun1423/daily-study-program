package com.devstudy.study.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
    name = "study_content",
    uniqueConstraints = @UniqueConstraint(
        columnNames = {"daily_study_id", "study_type"}
    )
)
public class StudyContent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "daily_study_id", nullable = false)
    private DailyStudy dailyStudy;

    @Enumerated(EnumType.STRING)
    @Column(name = "study_type", nullable = false)
    private StudyType studyType;

    @Column(nullable = false)
    private String topic;

    @Column(name = "concept_key", nullable = false)
    private String conceptKey;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    public enum StudyType {
        DEVELOPMENT,
        USER
    }

    protected StudyContent() {
    }

    public StudyContent(
            DailyStudy dailyStudy,
            StudyType studyType,
            String topic,
            String conceptKey,
            String description) {

        this.dailyStudy = dailyStudy;
        this.studyType = studyType;
        this.topic = topic;
        this.conceptKey = conceptKey;
        this.description = description;
    }

    public Long getId() {
        return id;
    }

    public DailyStudy getDailyStudy() {
        return dailyStudy;
    }

    public StudyType getStudyType() {
        return studyType;
    }

    public String getTopic() {
        return topic;
    }

    public String getConceptKey() {
        return conceptKey;
    }

    public String getDescription() {
        return description;
    }
}