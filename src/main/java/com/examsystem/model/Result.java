package com.examsystem.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * The graded outcome of one student's attempt at one exam. Produced by
 * {@link com.examsystem.engine.ScoringEngine} and persisted by
 * {@link com.examsystem.dao.ResultDAO}.
 */
public class Result {

    private final int resultId;
    private final int examId;
    private final int studentId;
    private final int totalQuestions;
    private final int correctAnswers;
    private final int wrongAnswers;
    private final int unattempted;
    private final BigDecimal score;
    private final BigDecimal maxScore;
    private final int tabSwitchCount;
    private final boolean autoSubmitted;
    private final int timeTakenSeconds;
    private final Timestamp submittedAt;

    public Result(int resultId, int examId, int studentId, int totalQuestions,
                  int correctAnswers, int wrongAnswers, int unattempted,
                  BigDecimal score, BigDecimal maxScore, int tabSwitchCount,
                  boolean autoSubmitted, int timeTakenSeconds, Timestamp submittedAt) {
        this.resultId = resultId;
        this.examId = examId;
        this.studentId = studentId;
        this.totalQuestions = totalQuestions;
        this.correctAnswers = correctAnswers;
        this.wrongAnswers = wrongAnswers;
        this.unattempted = unattempted;
        this.score = score;
        this.maxScore = maxScore;
        this.tabSwitchCount = tabSwitchCount;
        this.autoSubmitted = autoSubmitted;
        this.timeTakenSeconds = timeTakenSeconds;
        this.submittedAt = submittedAt;
    }

    public int getResultId() { return resultId; }
    public int getExamId() { return examId; }
    public int getStudentId() { return studentId; }
    public int getTotalQuestions() { return totalQuestions; }
    public int getCorrectAnswers() { return correctAnswers; }
    public int getWrongAnswers() { return wrongAnswers; }
    public int getUnattempted() { return unattempted; }
    public BigDecimal getScore() { return score; }
    public BigDecimal getMaxScore() { return maxScore; }
    public int getTabSwitchCount() { return tabSwitchCount; }
    public boolean isAutoSubmitted() { return autoSubmitted; }
    public int getTimeTakenSeconds() { return timeTakenSeconds; }
    public Timestamp getSubmittedAt() { return submittedAt; }

    public double getPercentage() {
        if (maxScore.doubleValue() == 0) return 0;
        return (score.doubleValue() / maxScore.doubleValue()) * 100.0;
    }
}
