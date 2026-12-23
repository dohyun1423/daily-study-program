package com.devstudy.study.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
    name = "quiz_option",
    uniqueConstraints = @UniqueConstraint(
        columnNames = {"quiz_id", "option_number"}
    )
)
public class QuizOptionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "quiz_id", nullable = false)
    private QuizEntity quiz;

    @Column(name = "option_number", nullable = false)
    private int optionNumber;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String text;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String explanation;

    protected QuizOptionEntity() {
    }

    public QuizOptionEntity(
            QuizEntity quiz,
            int optionNumber,
            String text,
            String explanation) {

        this.quiz = quiz;
        this.optionNumber = optionNumber;
        this.text = text;
        this.explanation = explanation;
    }

    public Long getId() {
        return id;
    }

    public QuizEntity getQuiz() {
        return quiz;
    }

    public int getOptionNumber() {
        return optionNumber;
    }

    public String getText() {
        return text;
    }

    public String getExplanation() {
        return explanation;
    }
}