package com.examsystem.dao;

import com.examsystem.db.DBConnection;
import com.examsystem.model.Question;

import java.sql.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * JDBC data-access object for the {@code questions} table -- the MCQ
 * bank mapped to each exam.
 */
public class QuestionDAO {

    public Question create(int examId, String text, String a, String b, String c, String d,
                            char correct) throws SQLException {
        String sql = "INSERT INTO questions (exam_id, question_text, option_a, option_b, " +
                "option_c, option_d, correct_option) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, examId);
            ps.setString(2, text);
            ps.setString(3, a);
            ps.setString(4, b);
            ps.setString(5, c);
            ps.setString(6, d);
            ps.setString(7, String.valueOf(Character.toUpperCase(correct)));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                int id = keys.next() ? keys.getInt(1) : -1;
                return new Question(id, examId, text, a, b, c, d, Character.toUpperCase(correct));
            }
        }
    }

    public void update(Question q) throws SQLException {
        String sql = "UPDATE questions SET question_text=?, option_a=?, option_b=?, option_c=?, " +
                "option_d=?, correct_option=? WHERE question_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, q.getQuestionText());
            ps.setString(2, q.getOptionA());
            ps.setString(3, q.getOptionB());
            ps.setString(4, q.getOptionC());
            ps.setString(5, q.getOptionD());
            ps.setString(6, String.valueOf(q.getCorrectOption()));
            ps.setInt(7, q.getQuestionId());
            ps.executeUpdate();
        }
    }

    public void delete(int questionId) throws SQLException {
        String sql = "DELETE FROM questions WHERE question_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, questionId);
            ps.executeUpdate();
        }
    }

    public List<Question> findByExam(int examId) throws SQLException {
        List<Question> questions = new ArrayList<>();
        String sql = "SELECT * FROM questions WHERE exam_id = ? ORDER BY question_id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, examId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) questions.add(mapRow(rs));
            }
        }
        return questions;
    }

    /**
     * Returns the exam's question bank in randomized order -- backs the
     * "per-student randomized question order" requirement. Option order
     * is randomized separately in the UI layer at render time.
     */
    public List<Question> findByExamRandomized(int examId) throws SQLException {
        List<Question> questions = findByExam(examId);
        Collections.shuffle(questions);
        return questions;
    }

    public int countByExam(int examId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM questions WHERE exam_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, examId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private Question mapRow(ResultSet rs) throws SQLException {
        return new Question(
                rs.getInt("question_id"),
                rs.getInt("exam_id"),
                rs.getString("question_text"),
                rs.getString("option_a"),
                rs.getString("option_b"),
                rs.getString("option_c"),
                rs.getString("option_d"),
                rs.getString("correct_option").charAt(0)
        );
    }
}
