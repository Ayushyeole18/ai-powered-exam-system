package com.examsystem.ui.student;

import com.examsystem.dao.ExamDAO;
import com.examsystem.dao.QuestionDAO;
import com.examsystem.dao.ResultDAO;
import com.examsystem.model.Exam;
import com.examsystem.model.Result;
import com.examsystem.ui.LoginFrame;
import com.examsystem.ui.UITheme;
import com.examsystem.util.Session;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Student portal home: pick an active exam to attempt, or review past
 * results.
 */
public class StudentDashboard extends JFrame {

    private final ExamDAO examDAO = new ExamDAO();
    private final QuestionDAO questionDAO = new QuestionDAO();
    private final ResultDAO resultDAO = new ResultDAO();

    private final DefaultTableModel examTableModel;
    private final JTable examTable;
    private final DefaultTableModel resultTableModel;

    public StudentDashboard() {
        super("Student Portal - " + Session.getCurrentUser().getFullName());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1000, 650);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BACKGROUND);
        root.add(buildHeader(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UITheme.FONT_BODY);

        examTableModel = new DefaultTableModel(new Object[]{"ID", "Title", "Subject", "Duration (min)", "Scoring"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        examTable = new JTable(examTableModel);
        examTable.setRowHeight(28);

        JPanel examPanel = new JPanel(new BorderLayout());
        examPanel.setBorder(new EmptyBorder(16, 16, 16, 16));
        examPanel.setBackground(UITheme.BACKGROUND);
        examPanel.add(new JScrollPane(examTable), BorderLayout.CENTER);

        JButton startBtn = UITheme.primaryButton("Start Selected Exam");
        startBtn.addActionListener(e -> startSelectedExam());
        JPanel startWrap = new JPanel(new FlowLayout(FlowLayout.LEFT));
        startWrap.setOpaque(false);
        startWrap.add(startBtn);
        examPanel.add(startWrap, BorderLayout.SOUTH);

        resultTableModel = new DefaultTableModel(
                new Object[]{"Exam ID", "Score", "Max", "%", "Correct", "Wrong", "Skipped", "Submitted"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable resultTable = new JTable(resultTableModel);
        resultTable.setRowHeight(26);
        JPanel resultPanel = new JPanel(new BorderLayout());
        resultPanel.setBorder(new EmptyBorder(16, 16, 16, 16));
        resultPanel.setBackground(UITheme.BACKGROUND);
        resultPanel.add(new JScrollPane(resultTable), BorderLayout.CENTER);

        tabs.addTab("Available Exams", examPanel);
        tabs.addTab("My Results", resultPanel);
        root.add(tabs, BorderLayout.CENTER);

        setContentPane(root);

        loadExams();
        loadResults();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.PRIMARY_DARK);
        header.setBorder(new EmptyBorder(16, 24, 16, 24));

        JLabel title = new JLabel("Student Dashboard");
        title.setFont(UITheme.FONT_HEADING);
        title.setForeground(Color.WHITE);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setFocusPainted(false);
        logoutBtn.addActionListener(e -> {
            Session.logout();
            dispose();
            new LoginFrame().setVisible(true);
        });

        header.add(title, BorderLayout.WEST);
        header.add(logoutBtn, BorderLayout.EAST);
        return header;
    }

    private void loadExams() {
        try {
            examTableModel.setRowCount(0);
            List<Exam> exams = examDAO.findActiveExams();
            for (Exam ex : exams) {
                examTableModel.addRow(new Object[]{
                        ex.getExamId(), ex.getTitle(), ex.getSubject(), ex.getDurationMinutes(),
                        "+" + ex.getPositiveMarks() + " / -" + ex.getNegativeMarks()
                });
            }
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    private void loadResults() {
        try {
            resultTableModel.setRowCount(0);
            List<Result> results = resultDAO.findByStudent(Session.getCurrentUser().getUserId());
            for (Result r : results) {
                resultTableModel.addRow(new Object[]{
                        r.getExamId(), r.getScore(), r.getMaxScore(),
                        String.format("%.1f%%", r.getPercentage()),
                        r.getCorrectAnswers(), r.getWrongAnswers(), r.getUnattempted(),
                        r.getSubmittedAt()
                });
            }
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    private void startSelectedExam() {
        int row = examTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an exam first.", "No selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int examId = (Integer) examTableModel.getValueAt(row, 0);

        try {
            int questionCount = questionDAO.countByExam(examId);
            if (questionCount == 0) {
                JOptionPane.showMessageDialog(this, "This exam has no questions yet. Try again later.",
                        "Not ready", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Exam exam = examDAO.findById(examId).orElse(null);
            if (exam == null) return;

            int confirm = JOptionPane.showConfirmDialog(this,
                    "You are about to start \"" + exam.getTitle() + "\" (" + exam.getDurationMinutes()
                            + " minutes, " + questionCount + " questions).\n"
                            + "The timer starts immediately and the exam auto-submits when it ends.\n"
                            + "Switching away from the exam window will be logged.\n\nStart now?",
                    "Start exam", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (confirm != JOptionPane.YES_OPTION) return;

            dispose();
            new ExamFrame(exam, this).setVisible(true);
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    /** Called by ExamFrame/ResultFrame when the student returns to the dashboard. */
    public void refreshOnReturn() {
        loadExams();
        loadResults();
    }

    private void showDbError(SQLException ex) {
        JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
    }
}
