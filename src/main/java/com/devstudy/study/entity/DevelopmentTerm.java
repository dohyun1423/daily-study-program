package com.devstudy.study.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "development_term")
public class DevelopmentTerm {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "daily_study_id",
        nullable = false,
        unique = true
    )
    private DailyStudy dailyStudy;

    @Column(nullable = false)
    private String term;

    @Column(name = "concept_key", nullable = false)
    private String conceptKey;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    protected DevelopmentTerm() {
    }

    public DevelopmentTerm(
            DailyStudy dailyStudy,
            String term,
            String conceptKey,
            String description) {

        this.dailyStudy = dailyStudy;
        this.term = term;
        this.conceptKey = conceptKey;
        this.description = description;
    }

    public Long getId() {
        return id;
    }

    public DailyStudy getDailyStudy() {
        return dailyStudy;
    }

    public String getTerm() {
        return term;
    }

    public String getConceptKey() {
        return conceptKey;
    }

    public String getDescription() {
        return description;
    }
}