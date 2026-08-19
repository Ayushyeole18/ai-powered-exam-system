package com.examsystem.dao;

import com.examsystem.db.DBConnection;
import com.examsystem.model.Exam;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC data-access object for the {@code exams} table. Backs the admin
 * "create/edit exams with configurable subject, duration, marks" module.
 */
public class ExamDAO {

    public Exam create(String title, String subject, int durationMinutes,
                        BigDecimal positiveMarks, BigDecimal negativeMarks, int createdBy) throws SQLException {
        String sql = "INSERT INTO exams (title, subject, duration_minutes, positive_marks, " +
                "negative_marks, is_active, created_by) VALUES (?, ?, ?, ?, ?, TRUE, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, title);
            ps.setString(2, subject);
            ps.setInt(3, durationMinutes);
            ps.setBigDecimal(4, positiveMarks);
            ps.setBigDecimal(5, negativeMarks);
            ps.setInt(6, createdBy);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                int id = keys.next() ? keys.getInt(1) : -1;
                return new Exam(id, title, subject, durationMinutes, positiveMarks, negativeMarks, true, createdBy);
            }
        }
    }

    public void update(Exam exam) throws SQLException {
        String sql = "UPDATE exams SET title=?, subject=?, duration_minutes=?, positive_marks=?, " +
                "negative_marks=?, is_active=? WHERE exam_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, exam.getTitle());
            ps.setString(2, exam.getSubject());
            ps.setInt(3, exam.getDurationMinutes());
            ps.setBigDecimal(4, exam.getPositiveMarks());
            ps.setBigDecimal(5, exam.getNegativeMarks());
            ps.setBoolean(6, exam.isActive());
            ps.setInt(7, exam.getExamId());
            ps.executeUpdate();
        }
    }

    public void delete(int examId) throws SQLException {
        String sql = "DELETE FROM exams WHERE exam_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, examId);
            ps.executeUpdate();
        }
    }

    public Optional<Exam> findById(int examId) throws SQLException {
        String sql = "SELECT * FROM exams WHERE exam_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, examId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        }
        return Optional.empty();
    }

    public List<Exam> findAll() throws SQLException {
        List<Exam> exams = new ArrayList<>();
        String sql = "SELECT * FROM exams ORDER BY created_at DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) exams.add(mapRow(rs));
        }
        return exams;
    }

    /** Exams a student is allowed to attempt right now (active only). */
    public List<Exam> findActiveExams() throws SQLException {
        List<Exam> exams = new ArrayList<>();
        String sql = "SELECT * FROM exams WHERE is_active = TRUE ORDER BY created_at DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) exams.add(mapRow(rs));
        }
        return exams;
    }

    private Exam mapRow(ResultSet rs) throws SQLException {
        return new Exam(
                rs.getInt("exam_id"),
                rs.getString("title"),
                rs.getString("subject"),
                rs.getInt("duration_minutes"),
                rs.getBigDecimal("positive_marks"),
                rs.getBigDecimal("negative_marks"),
                rs.getBoolean("is_active"),
                rs.getInt("created_by")
        );
    }
}
