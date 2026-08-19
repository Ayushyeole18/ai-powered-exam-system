package com.examsystem.ui.admin;

import com.examsystem.dao.ExamDAO;
import com.examsystem.dao.QuestionDAO;
import com.examsystem.model.Exam;
import com.examsystem.model.Question;
import com.examsystem.ui.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Admin screen for managing the MCQ question bank mapped to each exam --
 * "MCQ question banks mapped to each exam" from the project summary.
 */
public class ManageQuestionsPanel extends JPanel {

    private final ExamDAO examDAO = new ExamDAO();
    private final QuestionDAO questionDAO = new QuestionDAO();

    private final JComboBox<Exam> examSelector = new JComboBox<>();
    private final DefaultTableModel tableModel;
    private final JTable table;

    public ManageQuestionsPanel() {
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(16, 16, 16, 16));
        setBackground(UITheme.BACKGROUND);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setOpaque(false);
        top.add(new JLabel("Exam:"));
        examSelector.setPreferredSize(new Dimension(340, 30));
        examSelector.addActionListener(e -> refreshQuestions());
        top.add(examSelector);

        JButton refreshExamsBtn = UITheme.secondaryButton("Reload Exams");
        refreshExamsBtn.addActionListener(e -> loadExams());
        top.add(refreshExamsBtn);
        add(top, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Question", "A", "B", "C", "D", "Correct"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(26);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.setOpaque(false);
        JButton addBtn = UITheme.primaryButton("+ Add Question");
        JButton editBtn = UITheme.secondaryButton("Edit Selected");
        JButton deleteBtn = UITheme.dangerButton("Delete Selected");
        addBtn.addActionListener(e -> showQuestionDialog(null));
        editBtn.addActionListener(e -> editSelected());
        deleteBtn.addActionListener(e -> deleteSelected());
        bottom.add(addBtn);
        bottom.add(editBtn);
        bottom.add(deleteBtn);
        add(bottom, BorderLayout.SOUTH);

        loadExams();
    }

    private void loadExams() {
        try {
            examSelector.removeAllItems();
            List<Exam> exams = examDAO.findAll();
            for (Exam ex : exams) examSelector.addItem(ex);
            refreshQuestions();
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    private Exam selectedExam() {
        return (Exam) examSelector.getSelectedItem();
    }

    private void refreshQuestions() {
        tableModel.setRowCount(0);
        Exam exam = selectedExam();
        if (exam == null) return;
        try {
            List<Question> questions = questionDAO.findByExam(exam.getExamId());
            for (Question q : questions) {
                tableModel.addRow(new Object[]{
                        q.getQuestionId(), truncate(q.getQuestionText(), 60),
                        q.getOptionA(), q.getOptionB(), q.getOptionC(), q.getOptionD(),
                        q.getCorrectOption()
                });
            }
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    private String truncate(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max - 3) + "...";
    }

    private Integer selectedQuestionId() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a question first.", "No selection", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return (Integer) tableModel.getValueAt(row, 0);
    }

    private void editSelected() {
        Integer id = selectedQuestionId();
        Exam exam = selectedExam();
        if (id == null || exam == null) return;
        try {
            for (Question q : questionDAO.findByExam(exam.getExamId())) {
                if (q.getQuestionId() == id) {
                    showQuestionDialog(q);
                    break;
                }
            }
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    private void deleteSelected() {
        Integer id = selectedQuestionId();
        if (id == null) return;
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this question?",
                "Confirm delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            questionDAO.delete(id);
            refreshQuestions();
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    private void showQuestionDialog(Question existing) {
        Exam exam = selectedExam();
        if (exam == null) {
            JOptionPane.showMessageDialog(this, "Create an exam first (Manage Exams tab).",
                    "No exam selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JTextArea questionArea = new JTextArea(existing != null ? existing.getQuestionText() : "", 3, 30);
        questionArea.setLineWrap(true);
        questionArea.setWrapStyleWord(true);
        JTextField aField = new JTextField(existing != null ? existing.getOptionA() : "");
        JTextField bField = new JTextField(existing != null ? existing.getOptionB() : "");
        JTextField cField = new JTextField(existing != null ? existing.getOptionC() : "");
        JTextField dField = new JTextField(existing != null ? existing.getOptionD() : "");
        JComboBox<String> correctBox = new JComboBox<>(new String[]{"A", "B", "C", "D"});
        if (existing != null) correctBox.setSelectedItem(String.valueOf(existing.getCorrectOption()));

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.add(new JLabel("Question text:"));
        panel.add(new JScrollPane(questionArea));
        panel.add(Box.createVerticalStrut(8));

        JPanel grid = new JPanel(new GridLayout(0, 2, 8, 6));
        grid.add(new JLabel("Option A:")); grid.add(aField);
        grid.add(new JLabel("Option B:")); grid.add(bField);
        grid.add(new JLabel("Option C:")); grid.add(cField);
        grid.add(new JLabel("Option D:")); grid.add(dField);
        grid.add(new JLabel("Correct option:")); grid.add(correctBox);
        panel.add(grid);

        String title = existing == null ? "Add Question" : "Edit Question";
        int result = JOptionPane.showConfirmDialog(this, panel, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        String text = questionArea.getText().trim();
        String a = aField.getText().trim(), b = bField.getText().trim();
        String c = cField.getText().trim(), d = dField.getText().trim();
        char correct = ((String) correctBox.getSelectedItem()).charAt(0);

        if (text.isEmpty() || a.isEmpty() || b.isEmpty() || c.isEmpty() || d.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            if (existing == null) {
                questionDAO.create(exam.getExamId(), text, a, b, c, d, correct);
            } else {
                Question updated = new Question(existing.getQuestionId(), exam.getExamId(), text, a, b, c, d, correct);
                questionDAO.update(updated);
            }
            refreshQuestions();
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    private void showDbError(SQLException ex) {
        JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
    }
}
