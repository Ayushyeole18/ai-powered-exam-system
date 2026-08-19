package com.examsystem.engine;

import com.examsystem.model.Exam;
import com.examsystem.model.Result;

import java.util.ArrayList;
import java.util.List;

/**
 * The "AI-Powered" half of the project: a lightweight, fully-explainable
 * rule-based recommendation engine that turns a raw score breakdown into
 * personalized, actionable feedback -- the kind of narrative summary a
 * human proctor might give, generated instantly at submission time.
 *
 * This is intentionally transparent heuristics rather than a black-box
 * ML model (no network calls, no external API, nothing to train) so the
 * whole system stays self-contained and auditable, while still giving
 * students and admins meaningfully different guidance depending on
 * accuracy, guess rate, pacing, and focus (tab-switch) signals.
 */
public class InsightEngine {

    public List<String> generateStudentFeedback(Exam exam, Result result) {
        List<String> insights = new ArrayList<>();
        double pct = result.getPercentage();
        int total = result.getTotalQuestions();
        double attemptedRatio = total == 0 ? 0 :
                (double) (result.getCorrectAnswers() + result.getWrongAnswers()) / total;
        double accuracyOnAttempted = (result.getCorrectAnswers() + result.getWrongAnswers()) == 0 ? 0 :
                (double) result.getCorrectAnswers() / (result.getCorrectAnswers() + result.getWrongAnswers());

        // Overall performance band
        if (pct >= 85) {
            insights.add(String.format("Excellent performance in %s -- %.1f%% puts you in the top band. Keep it up!", exam.getSubject(), pct));
        } else if (pct >= 60) {
            insights.add(String.format("Solid result in %s (%.1f%%). A little more practice on the topics you missed should push this into the top band.", exam.getSubject(), pct));
        } else if (pct >= 35) {
            insights.add(String.format("You're passing %s at %.1f%%, but there's clear room to strengthen fundamentals before the next attempt.", exam.getSubject(), pct));
        } else {
            insights.add(String.format("This attempt at %s (%.1f%%) suggests the core concepts need another pass -- consider revisiting the material before retrying.", exam.getSubject(), pct));
        }

        // Guessing / negative marking signal
        if (result.getWrongAnswers() > result.getCorrectAnswers() && exam.getNegativeMarks().doubleValue() > 0) {
            insights.add("More answers were wrong than right, and this exam penalizes wrong guesses -- on questions you're unsure about, it's often safer to skip than guess.");
        } else if (accuracyOnAttempted >= 0.9 && result.getUnattempted() > 0) {
            insights.add("Your accuracy on attempted questions was very high -- the unattempted ones may just be a pacing issue, not a knowledge gap. Try answering easy questions first next time.");
        }

        // Completion / pacing signal
        if (attemptedRatio < 0.7) {
            insights.add(String.format("Only %.0f%% of questions were attempted -- budgeting time per question (or skipping and returning later) could recover easy marks.", attemptedRatio * 100));
        }
        if (result.isAutoSubmitted()) {
            insights.add("This attempt was auto-submitted when the timer ran out. Practicing under timed conditions can help you finish with time to spare.");
        }

        // Integrity signal
        if (result.getTabSwitchCount() >= 3) {
            insights.add("Multiple tab/window switches were detected during this attempt, which can break focus and may be flagged for academic-integrity review.");
        } else if (result.getTabSwitchCount() > 0) {
            insights.add("A window focus change was detected during the exam -- staying on the exam tab for the full duration keeps your attempt free of integrity flags.");
        }

        return insights;
    }

    /**
     * Aggregated, class-wide insight for the admin analytics view --
     * looks for systemic weak spots across every attempt at an exam.
     */
    public List<String> generateClassInsights(Exam exam, List<Result> results) {
        List<String> insights = new ArrayList<>();
        if (results.isEmpty()) {
            insights.add("No attempts yet -- insights will appear once students start taking this exam.");
            return insights;
        }

        double avgPct = results.stream().mapToDouble(Result::getPercentage).average().orElse(0);
        long autoSubmits = results.stream().filter(Result::isAutoSubmitted).count();
        double avgTabSwitches = results.stream().mapToInt(Result::getTabSwitchCount).average().orElse(0);

        insights.add(String.format("Class average: %.1f%% across %d attempt(s).", avgPct, results.size()));

        if (avgPct < 50) {
            insights.add("The class average is below 50% -- consider reviewing this topic in the next session or checking whether the question difficulty matches what was taught.");
        }
        if (autoSubmits > results.size() * 0.3) {
            insights.add(String.format("%d of %d attempts were auto-submitted on the timer -- the exam duration may be too tight for its question count.", autoSubmits, results.size()));
        }
        if (avgTabSwitches >= 1.0) {
            insights.add("Focus loss (tab-switching) is common across attempts on this exam -- worth a reminder about exam integrity monitoring before the next sitting.");
        }
        return insights;
    }
}
