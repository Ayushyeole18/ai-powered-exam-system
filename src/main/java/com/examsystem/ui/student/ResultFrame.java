package com.examsystem.ui.student;

import com.examsystem.engine.InsightEngine;
import com.examsystem.model.Exam;
import com.examsystem.model.Result;
import com.examsystem.ui.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/**
 * Instant results screen shown right after submission -- "a countdown
 * timer with auto-submission and instant results" -- plus a personalized
 * AI-generated feedback summary from {@link InsightEngine}.
 */
public class ResultFrame extends JFrame {

    public ResultFrame(Exam exam, Result result, StudentDashboard parentDashboard) {
        super("Result: " + exam.getTitle());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(560, 620);
        setLocationRelativeTo(null);

        JPanel root = new JPanel();
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBackground(UITheme.BACKGROUND);
        root.setBorder(new EmptyBorder(30, 30, 30, 30));

        JLabel title = new JLabel(exam.getTitle());
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.PRIMARY_DARK);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        root.add(title);
        root.add(Box.createVerticalStrut(4));

        JLabel subtitle = new JLabel(autoLabel(result));
        subtitle.setFont(UITheme.FONT_SMALL);
        subtitle.setForeground(UITheme.TEXT_MUTED);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        root.add(subtitle);
        root.add(Box.createVerticalStrut(20));

        JLabel scoreLabel = new JLabel(result.getScore() + " / " + result.getMaxScore()
                + String.format("  (%.1f%%)", result.getPercentage()));
        scoreLabel.setFont(new Font("SansSerif", Font.BOLD, 34));
        scoreLabel.setForeground(scoreColor(result.getPercentage()));
        scoreLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        root.add(scoreLabel);
        root.add(Box.createVerticalStrut(20));

        root.add(statRow("Correct answers", String.valueOf(result.getCorrectAnswers()), UITheme.SUCCESS));
        root.add(statRow("Wrong answers", String.valueOf(result.getWrongAnswers()), UITheme.DANGER));
        root.add(statRow("Unattempted", String.valueOf(result.getUnattempted()), UITheme.TEXT_MUTED));
        root.add(statRow("Time taken", formatDuration(result.getTimeTakenSeconds()), UITheme.TEXT_MUTED));
        root.add(statRow("Focus losses (tab switches)", String.valueOf(result.getTabSwitchCount()),
                result.getTabSwitchCount() > 0 ? UITheme.WARNING : UITheme.TEXT_MUTED));
        root.add(Box.createVerticalStrut(20));

        JLabel insightsTitle = new JLabel("AI Performance Insights");
        insightsTitle.setFont(UITheme.FONT_HEADING);
        insightsTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        root.add(insightsTitle);
        root.add(Box.createVerticalStrut(8));

        InsightEngine insightEngine = new InsightEngine();
        List<String> insights = insightEngine.generateStudentFeedback(exam, result);
        JTextArea insightsArea = new JTextArea();
        insightsArea.setEditable(false);
        insightsArea.setLineWrap(true);
        insightsArea.setWrapStyleWord(true);
        insightsArea.setFont(UITheme.FONT_BODY);
        insightsArea.setBackground(UITheme.CARD_BG);
        insightsArea.setBorder(new EmptyBorder(12, 12, 12, 12));
        StringBuilder sb = new StringBuilder();
        for (String line : insights) sb.append("• ").append(line).append("\n\n");
        insightsArea.setText(sb.toString());
        JScrollPane insightsScroll = new JScrollPane(insightsArea);
        insightsScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        insightsScroll.setPreferredSize(new Dimension(0, 180));
        root.add(insightsScroll);
        root.add(Box.createVerticalStrut(20));

        JButton backBtn = UITheme.primaryButton("Back to Dashboard");
        backBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        backBtn.addActionListener(e -> {
            dispose();
            parentDashboard.refreshOnReturn();
            parentDashboard.setVisible(true);
        });
        root.add(backBtn);

        setContentPane(new JScrollPane(root));
    }

    private String autoLabel(Result result) {
        return result.isAutoSubmitted()
                ? "Auto-submitted when time expired"
                : "Submitted by student";
    }

    private Color scoreColor(double pct) {
        if (pct >= 60) return UITheme.SUCCESS;
        if (pct >= 35) return UITheme.WARNING;
        return UITheme.DANGER;
    }

    private JPanel statRow(String label, String value, Color valueColor) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        JLabel l = new JLabel(label);
        l.setFont(UITheme.FONT_BODY);
        l.setForeground(UITheme.TEXT_MUTED);
        JLabel v = new JLabel(value);
        v.setFont(UITheme.FONT_BODY);
        v.setForeground(valueColor);
        row.add(l, BorderLayout.WEST);
        row.add(v, BorderLayout.EAST);
        return row;
    }

    private String formatDuration(int seconds) {
        int m = seconds / 60, s = seconds % 60;
        return m + "m " + s + "s";
    }
}
