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
@Table(name = "quiz")
public class QuizEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "study_content_id",
        nullable = false,
        unique = true
    )
    private StudyContent studyContent;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String question;

    @Column(name = "correct_option_number", nullable = false)
    private int correctOptionNumber;

    protected QuizEntity() {
    }

    public QuizEntity(
            StudyContent studyContent,
            String question,
            int correctOptionNumber) {

        this.studyContent = studyContent;
        this.question = question;
        this.correctOptionNumber = correctOptionNumber;
    }

    public Long getId() {
        return id;
    }

    public StudyContent getStudyContent() {
        return studyContent;
    }

    public String getQuestion() {
        return question;
    }

    public int getCorrectOptionNumber() {
        return correctOptionNumber;
    }
}