package com.examsystem.model;

import java.math.BigDecimal;

/**
 * Represents a row in the {@code exams} table. {@code positiveMarks} and
 * {@code negativeMarks} together define the configurable scoring scheme
 * (e.g. +2 / -0.5) that the negative-marking engine applies uniformly to
 * every question in this exam.
 */
public class Exam {

    private final int examId;
    private final String title;
    private final String subject;
    private final int durationMinutes;
    private final BigDecimal positiveMarks;
    private final BigDecimal negativeMarks;
    private final boolean active;
    private final int createdBy;

    public Exam(int examId, String title, String subject, int durationMinutes,
                BigDecimal positiveMarks, BigDecimal negativeMarks, boolean active, int createdBy) {
        this.examId = examId;
        this.title = title;
        this.subject = subject;
        this.durationMinutes = durationMinutes;
        this.positiveMarks = positiveMarks;
        this.negativeMarks = negativeMarks;
        this.active = active;
        this.createdBy = createdBy;
    }

    public int getExamId() { return examId; }
    public String getTitle() { return title; }
    public String getSubject() { return subject; }
    public int getDurationMinutes() { return durationMinutes; }
    public BigDecimal getPositiveMarks() { return positiveMarks; }
    public BigDecimal getNegativeMarks() { return negativeMarks; }
    public boolean isActive() { return active; }
    public int getCreatedBy() { return createdBy; }

    @Override
    public String toString() {
        return title + " [" + subject + ", " + durationMinutes + " min, +"
                + positiveMarks + "/-" + negativeMarks + "]";
    }
}
