package com.examsystem.ui.student;

import com.examsystem.dao.QuestionDAO;
import com.examsystem.dao.ResultDAO;
import com.examsystem.engine.ScoringEngine;
import com.examsystem.model.Exam;
import com.examsystem.model.Question;
import com.examsystem.ui.UITheme;
import com.examsystem.util.Session;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.event.WindowFocusListener;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The core exam-taking screen. Implements:
 *  - per-student randomized question order (QuestionDAO#findByExamRandomized)
 *  - per-question randomized option order (shuffled locally, mapped back
 *    to the real A-D letters at grading time so scoring stays correct)
 *  - a countdown timer that auto-submits when it hits zero
 *  - tab-switch / focus-loss detection via WindowFocusListener, logged
 *    and surfaced to the AI insight engine and admin analytics
 */
public class ExamFrame extends JFrame {

    private final Exam exam;
    private final StudentDashboard parentDashboard;
    private final QuestionDAO questionDAO = new QuestionDAO();
    private final ResultDAO resultDAO = new ResultDAO();
    private final ScoringEngine scoringEngine = new ScoringEngine();

    private List<Question> questions;
    /** qid -> shuffled list of {realLetter, text} pairs, so display order is randomized
     *  per student but grading still maps back to the real correct letter. */
    private final Map<Integer, List<String[]>> shuffledOptions = new HashMap<>();
    private final Map<Integer, Character> studentAnswers = new HashMap<>(); // qid -> real letter chosen

    private int currentIndex = 0;
    private int tabSwitchCount = 0;
    private int remainingSeconds;
    private final int totalSeconds;
    private final long startTimeMillis;
    private Timer swingTimer;
    private boolean submitted = false;

    private JLabel timerLabel;
    private JLabel questionNumberLabel;
    private JTextArea questionText;
    private final ButtonGroup optionGroup = new ButtonGroup();
    private final JRadioButton[] optionButtons = new JRadioButton[4];
    private JPanel questionPalette;
    private JLabel focusWarningLabel;

    public ExamFrame(Exam exam, StudentDashboard parentDashboard) {
        super("Exam: " + exam.getTitle());
        this.exam = exam;
        this.parentDashboard = parentDashboard;
        this.totalSeconds = exam.getDurationMinutes() * 60;
        this.remainingSeconds = totalSeconds;
        this.startTimeMillis = System.currentTimeMillis();

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1000, 650);
        setLocationRelativeTo(null);

        loadQuestions();
        buildUI();
        installFocusDetection();
        installWindowCloseGuard();
        startTimer();
    }

    private void loadQuestions() {
        try {
            questions = questionDAO.findByExamRandomized(exam.getExamId());
            for (Question q : questions) {
                List<String[]> opts = new ArrayList<>();
                opts.add(new String[]{"A", q.getOptionA()});
                opts.add(new String[]{"B", q.getOptionB()});
                opts.add(new String[]{"C", q.getOptionC()});
                opts.add(new String[]{"D", q.getOptionD()});
                Collections.shuffle(opts);
                shuffledOptions.put(q.getQuestionId(), opts);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Failed to load questions: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            questions = new ArrayList<>();
        }
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BACKGROUND);
        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildQuestionArea(), BorderLayout.CENTER);
        root.add(buildPaletteSidebar(), BorderLayout.EAST);
        root.add(buildNavBar(), BorderLayout.SOUTH);
        setContentPane(root);
        renderQuestion(0);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.PRIMARY_DARK);
        header.setBorder(new EmptyBorder(14, 24, 14, 24));

        JLabel title = new JLabel(exam.getTitle() + "  (" + exam.getSubject() + ")");
        title.setFont(UITheme.FONT_HEADING);
        title.setForeground(Color.WHITE);

        timerLabel = new JLabel(formatTime(remainingSeconds), SwingConstants.RIGHT);
        timerLabel.setFont(new Font("Monospaced", Font.BOLD, 22));
        timerLabel.setForeground(Color.WHITE);

        header.add(title, BorderLayout.WEST);
        header.add(timerLabel, BorderLayout.EAST);
        return header;
    }

    private JPanel buildQuestionArea() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(20, 24, 20, 24));
        panel.setBackground(UITheme.BACKGROUND);

        questionNumberLabel = new JLabel();
        questionNumberLabel.setFont(UITheme.FONT_HEADING);
        questionNumberLabel.setForeground(UITheme.PRIMARY_DARK);

        questionText = new JTextArea();
        questionText.setEditable(false);
        questionText.setLineWrap(true);
        questionText.setWrapStyleWord(true);
        questionText.setFont(UITheme.FONT_BODY.deriveFont(16f));
        questionText.setOpaque(false);
        questionText.setBorder(new EmptyBorder(12, 0, 20, 0));

        JPanel optionsPanel = new JPanel(new GridLayout(4, 1, 0, 10));
        optionsPanel.setOpaque(false);
        for (int i = 0; i < 4; i++) {
            optionButtons[i] = new JRadioButton();
            optionButtons[i].setFont(UITheme.FONT_BODY);
            optionButtons[i].setOpaque(false);
            optionGroup.add(optionButtons[i]);
            final int idx = i;
            optionButtons[i].addActionListener(e -> recordAnswer(idx));
            optionsPanel.add(optionButtons[i]);
        }

        focusWarningLabel = new JLabel(" ");
        focusWarningLabel.setForeground(UITheme.WARNING);
        focusWarningLabel.setFont(UITheme.FONT_SMALL);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(questionNumberLabel, BorderLayout.NORTH);
        top.add(questionText, BorderLayout.CENTER);

        panel.add(top, BorderLayout.NORTH);
        panel.add(optionsPanel, BorderLayout.CENTER);
        panel.add(focusWarningLabel, BorderLayout.SOUTH);
        return panel;
    }

    private JScrollPane buildPaletteSidebar() {
        questionPalette = new JPanel(new GridLayout(0, 5, 6, 6));
        questionPalette.setBorder(new EmptyBorder(20, 12, 20, 12));
        questionPalette.setBackground(UITheme.CARD_BG);
        refreshPalette();

        JPanel wrapper = new JPanel(new BorderLayout());
        JLabel label = new JLabel("Questions", SwingConstants.CENTER);
        label.setFont(UITheme.FONT_SMALL);
        label.setBorder(new EmptyBorder(10, 0, 0, 0));
        wrapper.add(label, BorderLayout.NORTH);
        wrapper.add(questionPalette, BorderLayout.CENTER);
        wrapper.setBackground(UITheme.CARD_BG);
        wrapper.setPreferredSize(new Dimension(230, 0));

        JScrollPane scroll = new JScrollPane(wrapper);
        scroll.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, UITheme.BORDER));
        return scroll;
    }

    private void refreshPalette() {
        questionPalette.removeAll();
        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            JButton btn = new JButton(String.valueOf(i + 1));
            btn.setMargin(new Insets(2, 2, 2, 2));
            boolean answered = studentAnswers.containsKey(q.getQuestionId());
            btn.setBackground(answered ? UITheme.SUCCESS : Color.WHITE);
            btn.setForeground(answered ? Color.WHITE : Color.BLACK);
            btn.setFocusPainted(false);
            final int idx = i;
            btn.addActionListener(e -> renderQuestion(idx));
            questionPalette.add(btn);
        }
        questionPalette.revalidate();
        questionPalette.repaint();
    }

    private JPanel buildNavBar() {
        JPanel nav = new JPanel(new BorderLayout());
        nav.setBorder(new EmptyBorder(12, 24, 16, 24));
        nav.setBackground(UITheme.BACKGROUND);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT));
        left.setOpaque(false);
        JButton prevBtn = UITheme.secondaryButton("< Previous");
        prevBtn.addActionListener(e -> { if (currentIndex > 0) renderQuestion(currentIndex - 1); });
        JButton nextBtn = UITheme.secondaryButton("Next >");
        nextBtn.addActionListener(e -> { if (currentIndex < questions.size() - 1) renderQuestion(currentIndex + 1); });
        JButton clearBtn = UITheme.secondaryButton("Clear Answer");
        clearBtn.addActionListener(e -> clearAnswer());
        left.add(prevBtn);
        left.add(nextBtn);
        left.add(clearBtn);

        JButton submitBtn = UITheme.primaryButton("Submit Exam");
        submitBtn.addActionListener(e -> confirmAndSubmit(false));

        nav.add(left, BorderLayout.WEST);
        nav.add(submitBtn, BorderLayout.EAST);
        return nav;
    }

    private void renderQuestion(int index) {
        if (questions.isEmpty()) return;
        currentIndex = index;
        Question q = questions.get(index);
        questionNumberLabel.setText("Question " + (index + 1) + " of " + questions.size());
        questionText.setText(q.getQuestionText());

        List<String[]> opts = shuffledOptions.get(q.getQuestionId());
        Character selected = studentAnswers.get(q.getQuestionId());
        optionGroup.clearSelection();
        for (int i = 0; i < 4; i++) {
            String[] opt = opts.get(i);
            optionButtons[i].setText(opt[1]);
            optionButtons[i].putClientProperty("realLetter", opt[0]);
            optionButtons[i].setSelected(selected != null && opt[0].charAt(0) == selected);
        }
    }

    private void recordAnswer(int buttonIndex) {
        Question q = questions.get(currentIndex);
        String realLetter = (String) optionButtons[buttonIndex].getClientProperty("realLetter");
        studentAnswers.put(q.getQuestionId(), realLetter.charAt(0));
        refreshPalette();
    }

    private void clearAnswer() {
        Question q = questions.get(currentIndex);
        studentAnswers.remove(q.getQuestionId());
        optionGroup.clearSelection();
        refreshPalette();
    }

    private void startTimer() {
        swingTimer = new Timer(1000, e -> {
            remainingSeconds--;
            timerLabel.setText(formatTime(remainingSeconds));
            if (remainingSeconds <= 300 && remainingSeconds > 0) {
                timerLabel.setForeground(UITheme.WARNING);
            }
            if (remainingSeconds <= 0) {
                swingTimer.stop();
                submitExam(true);
            }
        });
        swingTimer.start();
    }

    private String formatTime(int seconds) {
        int m = Math.max(seconds, 0) / 60;
        int s = Math.max(seconds, 0) % 60;
        return String.format("%02d:%02d", m, s);
    }

    /**
     * Tab-switch / focus-loss detection: any time this window loses OS
     * focus (Alt-Tab, clicking another app, switching virtual desktop),
     * we count it and warn the student. Counts feed into the result row
     * and the AI insight engine's integrity signal.
     */
    private void installFocusDetection() {
        addWindowFocusListener(new WindowFocusListener() {
            @Override
            public void windowGainedFocus(WindowEvent e) { }

            @Override
            public void windowLostFocus(WindowEvent e) {
                if (submitted) return;
                tabSwitchCount++;
                focusWarningLabel.setText("Focus loss detected (" + tabSwitchCount
                        + "). Staying on this window is required during the exam.");
            }
        });
    }

    private void installWindowCloseGuard() {
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                int confirm = JOptionPane.showConfirmDialog(ExamFrame.this,
                        "Closing this window will submit your exam as-is. Continue?",
                        "Submit and exit?", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (confirm == JOptionPane.YES_OPTION) {
                    submitExam(false);
                }
            }
        });
    }

    private void confirmAndSubmit(boolean auto) {
        int unanswered = questions.size() - studentAnswers.size();
        String msg = unanswered > 0
                ? "You have " + unanswered + " unanswered question(s). Submit anyway?"
                : "Submit your exam now?";
        int confirm = JOptionPane.showConfirmDialog(this, msg, "Confirm submission",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            submitExam(auto);
        }
    }

    private void submitExam(boolean autoSubmitted) {
        if (submitted) return;
        submitted = true;
        if (swingTimer != null) swingTimer.stop();

        int timeTaken = totalSeconds - Math.max(remainingSeconds, 0);
        if (autoSubmitted) timeTaken = totalSeconds;
        else timeTaken = (int) ((System.currentTimeMillis() - startTimeMillis) / 1000);

        ScoringEngine.ScoreBreakdown breakdown = scoringEngine.grade(exam, questions, studentAnswers);

        try {
            var result = resultDAO.save(exam.getExamId(), Session.getCurrentUser().getUserId(),
                    breakdown.totalQuestions, breakdown.correct, breakdown.wrong, breakdown.unattempted,
                    breakdown.score, breakdown.maxScore, tabSwitchCount, autoSubmitted, timeTaken);

            dispose();
            new ResultFrame(exam, result, parentDashboard).setVisible(true);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Failed to save your result: " + ex.getMessage()
                            + "\nPlease contact your administrator.",
                    "Submission error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
