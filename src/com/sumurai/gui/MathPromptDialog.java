package com.sumurai.gui;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRootPane;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.KeyEvent;

public final class MathPromptDialog {
    public static final int DEFAULT_SECONDS = 10;

    private static final Color PARCHMENT_BG = new Color(0xF6, 0xEA, 0xCF);
    private static final Color WOOD_DARK = new Color(0x3E, 0x24, 0x14);
    private static final Color WOOD_BORDER = new Color(0x5A, 0x3A, 0x22);
    private static final Color INK_BLACK = new Color(0x11, 0x11, 0x11);
    private static final Color BAR_TRACK = new Color(0xE8, 0xDF, 0xCC);
    private static final Color BAR_FILL_GOLD = new Color(0xF2, 0xC9, 0x4C);
    private static final Color BAR_URGENT_RED = new Color(0xC0, 0x39, 0x2B);
    private static final Color SUBMIT_BG = new Color(0x4A, 0x40, 0x3A);
    private static final Color FIELD_BORDER = new Color(0x1E, 0x1E, 0x1E);
    private static final int TICK_MS = 100;

    private MathPromptDialog() {
    }

    public static String show(Component parent, String prompt) {
        return show(parent, prompt, DEFAULT_SECONDS);
    }

    public static String show(Component parent, String prompt, int seconds) {
        if (prompt == null || prompt.trim().isEmpty()) {
            throw new IllegalArgumentException("A math prompt is required.");
        }
        if (seconds <= 0) {
            throw new IllegalArgumentException("Time limit must be positive.");
        }

        Window owner = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        JDialog dialog = new JDialog(owner, "Solve the problem", JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);
        dialog.setResizable(false);

        final String[] result = {null};
        final long totalMs = seconds * 1000L;
        final long[] remainingMs = {totalMs};

        ScrollPanel root = new ScrollPanel();
        root.setLayout(new BorderLayout(0, 16));
        root.setPreferredSize(new Dimension(460, 260));
        root.setBorder(BorderFactory.createEmptyBorder(22, 28, 22, 28));

        JLabel question = new JLabel(prompt.trim(), SwingConstants.CENTER);
        question.setFont(new Font("SansSerif", Font.BOLD, 46));
        question.setForeground(INK_BLACK);
        root.add(question, BorderLayout.NORTH);

        JPanel centerContainer = new JPanel();
        centerContainer.setOpaque(false);
        centerContainer.setLayout(new BoxLayout(centerContainer, BoxLayout.Y_AXIS));

        TimerBar bar = new TimerBar();
        bar.setPreferredSize(new Dimension(380, 28));
        bar.setMaximumSize(new Dimension(380, 28));
        bar.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextField answerField = new JTextField(10);
        answerField.setFont(new Font("SansSerif", Font.PLAIN, 18));
        answerField.setForeground(INK_BLACK);
        answerField.setBackground(Color.WHITE);
        answerField.setCaretColor(INK_BLACK);
        answerField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(FIELD_BORDER, 2, true),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)));

        final String placeholder = "Type your answer";
        answerField.setText(placeholder);
        answerField.setForeground(new Color(0x77, 0x77, 0x77));
        answerField.addFocusListener(new FocusListener() {
            @Override
            public void focusGained(FocusEvent e) {
                if (answerField.getText().equals(placeholder)) {
                    answerField.setText("");
                    answerField.setForeground(INK_BLACK);
                }
            }
            @Override
            public void focusLost(FocusEvent e) {
                if (answerField.getText().trim().isEmpty()) {
                    answerField.setText(placeholder);
                    answerField.setForeground(new Color(0x77, 0x77, 0x77));
                }
            }
        });

        JButton submit = new JButton("Submit") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) {
                    g2.setColor(SUBMIT_BG.darker());
                } else if (getModel().isRollover()) {
                    g2.setColor(new Color(0x5D, 0x52, 0x4B));
                } else {
                    g2.setColor(SUBMIT_BG);
                }
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(FIELD_BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);

                g2.setColor(Color.WHITE);
                g2.setFont(getFont());
                int tw = g2.getFontMetrics().stringWidth(getText());
                int tx = (getWidth() - tw) / 2;
                int ty = (getHeight() + g2.getFontMetrics().getAscent() - g2.getFontMetrics().getDescent()) / 2;
                g2.drawString(getText(), tx, ty);
                g2.dispose();
            }
        };
        submit.setFont(new Font("SansSerif", Font.BOLD, 18));
        submit.setFocusPainted(false);
        submit.setBorderPainted(false);
        submit.setContentAreaFilled(false);
        submit.setPreferredSize(new Dimension(100, 38));

        JPanel inputRow = new JPanel(new BorderLayout(10, 0));
        inputRow.setOpaque(false);
        inputRow.setMaximumSize(new Dimension(380, 38));
        inputRow.add(answerField, BorderLayout.CENTER);
        inputRow.add(submit, BorderLayout.EAST);
        inputRow.setAlignmentX(Component.CENTER_ALIGNMENT);

        centerContainer.add(bar);
        centerContainer.add(Box.createVerticalStrut(12));
        centerContainer.add(inputRow);

        root.add(centerContainer, BorderLayout.CENTER);
        dialog.setContentPane(root);

        Timer countdown = new Timer(TICK_MS, null);
        countdown.addActionListener(e -> {
            remainingMs[0] -= TICK_MS;
            if (remainingMs[0] <= 0) {
                remainingMs[0] = 0;
                countdown.stop();
                result[0] = null;
                dialog.dispose();
                return;
            }
            bar.update(remainingMs[0], totalMs);
        });

        Runnable doSubmit = () -> {
            String text = answerField.getText().trim();
            if (text.isEmpty() || text.equals(placeholder)) {
                answerField.requestFocusInWindow();
                return;
            }
            result[0] = text;
            countdown.stop();
            dialog.dispose();
        };

        submit.addActionListener(e -> doSubmit.run());
        answerField.addActionListener(e -> doSubmit.run());

        dialog.getRootPane().registerKeyboardAction(
                e -> {
                    result[0] = null;
                    countdown.stop();
                    dialog.dispose();
                },
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JRootPane.WHEN_IN_FOCUSED_WINDOW);

        bar.update(totalMs, totalMs);
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        SwingUtilities.invokeLater(answerField::requestFocusInWindow);
        countdown.start();
        dialog.setVisible(true);
        countdown.stop();
        return result[0];
    }

    private static final class ScrollPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            g2.setColor(PARCHMENT_BG);
            g2.fillRect(0, 0, w, h);

            int bw = 6;
            g2.setColor(WOOD_BORDER);
            g2.fillRect(0, 0, w, bw);
            g2.fillRect(0, h - bw, w, bw);
            g2.fillRect(0, 0, bw, h);
            g2.fillRect(w - bw, 0, bw, h);

            g2.setColor(new Color(0xD2, 0xB4, 0x8C));
            g2.drawRect(bw + 4, bw + 4, w - 2 * bw - 9, h - 2 * bw - 9);

            g2.setColor(WOOD_DARK);
            g2.fillRect(0, 0, 16, 10);
            g2.fillRect(0, 0, 10, 16);
            g2.fillRect(w - 16, 0, 16, 10);
            g2.fillRect(w - 10, 0, 10, 16);
            g2.fillRect(0, h - 10, 16, 10);
            g2.fillRect(0, h - 16, 10, 16);
            g2.fillRect(w - 16, h - 10, 16, 10);
            g2.fillRect(w - 10, h - 16, 10, 16);

            g2.dispose();
        }
    }

    private static final class TimerBar extends JComponent {
        private double fraction = 1.0;
        private int secondsLeft;

        void update(long remainingMs, long totalMs) {
            this.fraction = totalMs <= 0 ? 0 : (double) remainingMs / totalMs;
            this.secondsLeft = (int) Math.ceil(remainingMs / 1000.0);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            g2.setColor(BAR_TRACK);
            g2.fillRoundRect(0, 0, w, h, 12, 12);

            int fillWidth = (int) Math.round(w * fraction);
            if (fillWidth > 0) {
                g2.setColor(secondsLeft <= 2 ? BAR_URGENT_RED : BAR_FILL_GOLD);
                g2.fillRoundRect(0, 0, fillWidth, h, 12, 12);
            }

            g2.setColor(FIELD_BORDER);
            g2.drawRoundRect(0, 0, w - 1, h - 1, 12, 12);

            String text = "Answer in " + secondsLeft + " s";
            g2.setFont(new Font("SansSerif", Font.BOLD, 16));
            int tw = g2.getFontMetrics().stringWidth(text);
            int ty = (h + g2.getFontMetrics().getAscent() - g2.getFontMetrics().getDescent()) / 2;
            g2.drawString(text, (w - tw) / 2, ty);
            g2.dispose();
        }
    }
}