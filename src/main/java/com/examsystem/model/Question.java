package com.examsystem.model;

/**
 * A single MCQ belonging to an exam's question bank.
 */
public class Question {

    private final int questionId;
    private final int examId;
    private final String questionText;
    private final String optionA;
    private final String optionB;
    private final String optionC;
    private final String optionD;
    private final char correctOption; // 'A' | 'B' | 'C' | 'D'

    public Question(int questionId, int examId, String questionText,
                     String optionA, String optionB, String optionC, String optionD,
                     char correctOption) {
        this.questionId = questionId;
        this.examId = examId;
        this.questionText = questionText;
        this.optionA = optionA;
        this.optionB = optionB;
        this.optionC = optionC;
        this.optionD = optionD;
        this.correctOption = correctOption;
    }

    public int getQuestionId() { return questionId; }
    public int getExamId() { return examId; }
    public String getQuestionText() { return questionText; }
    public String getOptionA() { return optionA; }
    public String getOptionB() { return optionB; }
    public String getOptionC() { return optionC; }
    public String getOptionD() { return optionD; }
    public char getCorrectOption() { return correctOption; }

    /** Returns the option text for a given letter ('A'-'D'), or null if invalid. */
    public String getOptionText(char letter) {
        switch (Character.toUpperCase(letter)) {
            case 'A': return optionA;
            case 'B': return optionB;
            case 'C': return optionC;
            case 'D': return optionD;
            default:  return null;
        }
    }
}
