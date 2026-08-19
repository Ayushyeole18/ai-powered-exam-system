package com.examsystem.dao;

import com.examsystem.db.DBConnection;
import com.examsystem.model.Result;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC data-access object for the {@code results} table.
 */
public class ResultDAO {

    public Result save(int examId, int studentId, int totalQuestions, int correct, int wrong,
                        int unattempted, BigDecimal score, BigDecimal maxScore, int tabSwitchCount,
                        boolean autoSubmitted, int timeTakenSeconds) throws SQLException {
        String sql = "INSERT INTO results (exam_id, student_id, total_questions, correct_answers, " +
                "wrong_answers, unattempted, score, max_score, tab_switch_count, auto_submitted, " +
                "time_taken_seconds) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, examId);
            ps.setInt(2, studentId);
            ps.setInt(3, totalQuestions);
            ps.setInt(4, correct);
            ps.setInt(5, wrong);
            ps.setInt(6, unattempted);
            ps.setBigDecimal(7, score);
            ps.setBigDecimal(8, maxScore);
            ps.setInt(9, tabSwitchCount);
            ps.setBoolean(10, autoSubmitted);
            ps.setInt(11, timeTakenSeconds);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                int id = keys.next() ? keys.getInt(1) : -1;
                return new Result(id, examId, studentId, totalQuestions, correct, wrong, unattempted,
                        score, maxScore, tabSwitchCount, autoSubmitted, timeTakenSeconds,
                        new Timestamp(System.currentTimeMillis()));
            }
        }
    }

    public List<Result> findByStudent(int studentId) throws SQLException {
        List<Result> results = new ArrayList<>();
        String sql = "SELECT * FROM results WHERE student_id = ? ORDER BY submitted_at DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) results.add(mapRow(rs));
            }
        }
        return results;
    }

    public List<Result> findByExam(int examId) throws SQLException {
        List<Result> results = new ArrayList<>();
        String sql = "SELECT * FROM results WHERE exam_id = ? ORDER BY score DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, examId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) results.add(mapRow(rs));
            }
        }
        return results;
    }

    public List<Result> findAll() throws SQLException {
        List<Result> results = new ArrayList<>();
        String sql = "SELECT * FROM results ORDER BY submitted_at DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) results.add(mapRow(rs));
        }
        return results;
    }

    private Result mapRow(ResultSet rs) throws SQLException {
        return new Result(
                rs.getInt("result_id"),
                rs.getInt("exam_id"),
                rs.getInt("student_id"),
                rs.getInt("total_questions"),
                rs.getInt("correct_answers"),
                rs.getInt("wrong_answers"),
                rs.getInt("unattempted"),
                rs.getBigDecimal("score"),
                rs.getBigDecimal("max_score"),
                rs.getInt("tab_switch_count"),
                rs.getBoolean("auto_submitted"),
                rs.getInt("time_taken_seconds"),
                rs.getTimestamp("submitted_at")
        );
    }
}
