package com.examsystem.ui.admin;

import com.examsystem.dao.ExamDAO;
import com.examsystem.model.Exam;
import com.examsystem.ui.UITheme;
import com.examsystem.util.Session;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

/**
 * Admin screen for the exam-management module: "create/edit exams with
 * configurable subject, duration, marks" (positive + negative, feeding
 * the ScoringEngine).
 */
public class ManageExamsPanel extends JPanel {

    private final ExamDAO examDAO = new ExamDAO();
    private final DefaultTableModel tableModel;
    private final JTable table;

    public ManageExamsPanel() {
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(16, 16, 16, 16));
        setBackground(UITheme.BACKGROUND);

        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Title", "Subject", "Duration (min)", "+Marks", "-Marks", "Active"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(26);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolbar.setOpaque(false);
        JButton addBtn = UITheme.primaryButton("+ New Exam");
        JButton editBtn = UITheme.secondaryButton("Edit Selected");
        JButton toggleBtn = UITheme.secondaryButton("Toggle Active");
        JButton deleteBtn = UITheme.dangerButton("Delete Selected");

        addBtn.addActionListener(e -> showExamDialog(null));
        editBtn.addActionListener(e -> editSelected());
        toggleBtn.addActionListener(e -> toggleSelected());
        deleteBtn.addActionListener(e -> deleteSelected());

        toolbar.add(addBtn);
        toolbar.add(editBtn);
        toolbar.add(toggleBtn);
        toolbar.add(deleteBtn);
        add(toolbar, BorderLayout.NORTH);

        refresh();
    }

    private void refresh() {
        try {
            tableModel.setRowCount(0);
            List<Exam> exams = examDAO.findAll();
            for (Exam ex : exams) {
                tableModel.addRow(new Object[]{
                        ex.getExamId(), ex.getTitle(), ex.getSubject(), ex.getDurationMinutes(),
                        ex.getPositiveMarks(), ex.getNegativeMarks(), ex.isActive() ? "Yes" : "No"
                });
            }
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    private Integer selectedExamId() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an exam first.", "No selection", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return (Integer) tableModel.getValueAt(row, 0);
    }

    private void editSelected() {
        Integer id = selectedExamId();
        if (id == null) return;
        try {
            examDAO.findById(id).ifPresent(this::showExamDialog);
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    private void toggleSelected() {
        Integer id = selectedExamId();
        if (id == null) return;
        try {
            examDAO.findById(id).ifPresent(exam -> {
                Exam updated = new Exam(exam.getExamId(), exam.getTitle(), exam.getSubject(),
                        exam.getDurationMinutes(), exam.getPositiveMarks(), exam.getNegativeMarks(),
                        !exam.isActive(), exam.getCreatedBy());
                try {
                    examDAO.update(updated);
                    refresh();
                } catch (SQLException ex) {
                    showDbError(ex);
                }
            });
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    private void deleteSelected() {
        Integer id = selectedExamId();
        if (id == null) return;
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete this exam and all its questions/results? This cannot be undone.",
                "Confirm delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            examDAO.delete(id);
            refresh();
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    /** Shared create/edit dialog. Pass null exam for "create new". */
    private void showExamDialog(Exam existing) {
        JTextField titleField = new JTextField(existing != null ? existing.getTitle() : "");
        JTextField subjectField = new JTextField(existing != null ? existing.getSubject() : "");
        JTextField durationField = new JTextField(existing != null ? String.valueOf(existing.getDurationMinutes()) : "30");
        JTextField positiveField = new JTextField(existing != null ? existing.getPositiveMarks().toString() : "1.0");
        JTextField negativeField = new JTextField(existing != null ? existing.getNegativeMarks().toString() : "0.0");

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.add(new JLabel("Title:"));
        panel.add(titleField);
        panel.add(new JLabel("Subject:"));
        panel.add(subjectField);
        panel.add(new JLabel("Duration (minutes):"));
        panel.add(durationField);
        panel.add(new JLabel("Positive marks / correct answer:"));
        panel.add(positiveField);
        panel.add(new JLabel("Negative marks / wrong answer:"));
        panel.add(negativeField);

        String dialogTitle = existing == null ? "Create Exam" : "Edit Exam";
        int result = JOptionPane.showConfirmDialog(this, panel, dialogTitle,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        try {
            String title = titleField.getText().trim();
            String subject = subjectField.getText().trim();
            int duration = Integer.parseInt(durationField.getText().trim());
            BigDecimal positive = new BigDecimal(positiveField.getText().trim());
            BigDecimal negative = new BigDecimal(negativeField.getText().trim());

            if (title.isEmpty() || subject.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Title and subject are required.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (existing == null) {
                examDAO.create(title, subject, duration, positive, negative,
                        Session.getCurrentUser().getUserId());
            } else {
                Exam updated = new Exam(existing.getExamId(), title, subject, duration,
                        positive, negative, existing.isActive(), existing.getCreatedBy());
                examDAO.update(updated);
            }
            refresh();
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Duration, positive marks, and negative marks must be numbers.",
                    "Validation", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    private void showDbError(SQLException ex) {
        JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
    }
}
