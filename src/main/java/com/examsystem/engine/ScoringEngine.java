package com.examsystem.engine;

import com.examsystem.model.Exam;
import com.examsystem.model.Question;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

/**
 * The configurable negative-marking engine referenced in the project
 * summary: "Engineered a configurable negative-marking engine allowing
 * admins to define custom scoring schemes (e.g., +2/-0.5) per exam,
 * replacing rigid scoring logic with a flexible, reusable assessment
 * model."
 *
 * Each {@link Exam} carries its own positiveMarks/negativeMarks, so the
 * exact same engine instance grades every exam in the system correctly
 * regardless of how each admin configured it -- there is no hard-coded
 * scoring scheme anywhere else in the codebase.
 */
public class ScoringEngine {

    public static class ScoreBreakdown {
        public final int totalQuestions;
        public final int correct;
        public final int wrong;
        public final int unattempted;
        public final BigDecimal score;
        public final BigDecimal maxScore;

        ScoreBreakdown(int totalQuestions, int correct, int wrong, int unattempted,
                       BigDecimal score, BigDecimal maxScore) {
            this.totalQuestions = totalQuestions;
            this.correct = correct;
            this.wrong = wrong;
            this.unattempted = unattempted;
            this.score = score;
            this.maxScore = maxScore;
        }
    }

    /**
     * Grades a completed attempt.
     *
     * @param exam            the exam being graded (supplies +/- marks scheme)
     * @param questions       the questions the student was shown
     * @param studentAnswers  map of questionId -> selected option letter ('A'-'D'),
     *                        or absent/null for a question the student skipped
     */
    public ScoreBreakdown grade(Exam exam, Iterable<Question> questions,
                                 Map<Integer, Character> studentAnswers) {
        int total = 0, correct = 0, wrong = 0, unattempted = 0;
        BigDecimal score = BigDecimal.ZERO;
        BigDecimal positive = exam.getPositiveMarks();
        BigDecimal negative = exam.getNegativeMarks();

        for (Question q : questions) {
            total++;
            Character given = studentAnswers.get(q.getQuestionId());
            if (given == null) {
                unattempted++;
                continue;
            }
            if (Character.toUpperCase(given) == q.getCorrectOption()) {
                correct++;
                score = score.add(positive);
            } else {
                wrong++;
                score = score.subtract(negative);
            }
        }

        BigDecimal maxScore = positive.multiply(BigDecimal.valueOf(total));
        score = score.setScale(2, RoundingMode.HALF_UP);
        maxScore = maxScore.setScale(2, RoundingMode.HALF_UP);

        return new ScoreBreakdown(total, correct, wrong, unattempted, score, maxScore);
    }
}
