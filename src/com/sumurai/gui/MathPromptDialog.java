// OWNER: Franchesca Denise B. Manila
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
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.KeyEvent;
import java.awt.geom.RoundRectangle2D;

/** Modal math scroll prompt aligned to the Sumurai dojo scroll aesthetic. */
public final class MathPromptDialog {
    public static final int DEFAULT_SECONDS = 10;

    private static final Color SCROLL_LIGHT = new Color(250, 243, 228);
    private static final Color SCROLL_DARK = new Color(233, 217, 188);
    private static final Color WOOD_DARK = new Color(62, 37, 22);
    private static final Color WOOD_LIGHT = new Color(142, 95, 60);
    private static final Color INK_COLOR = new Color(34, 24, 24);
    private static final Color PLACEHOLDER_GRAY = new Color(128, 120, 110);
    private static final Color BAR_TRACK = new Color(244, 237, 222);
    private static final Color BAR_FILL_GOLD = new Color(242, 201, 76);
    private static final Color BAR_URGENT_RED = new Color(192, 57, 43);
    private static final Color SUBMIT_BG = new Color(78, 66, 58);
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
        root.setLayout(new BorderLayout(0, 14));
        root.setPreferredSize(new Dimension(460, 260));
        root.setBorder(BorderFactory.createEmptyBorder(26, 32, 26, 32));

        String trimmedPrompt = prompt.trim();
        JLabel question = new JLabel(trimmedPrompt, SwingConstants.CENTER);
        question.setForeground(INK_COLOR);
        for (int size = 44; size >= 24; size -= 2) {
            question.setFont(ThemeManager.headingFont(size));
            FontMetrics fm = question.getFontMetrics(question.getFont());
            if (fm.stringWidth(trimmedPrompt) <= 380) {
                break;
            }
        }
        root.add(question, BorderLayout.NORTH);

        JPanel centerContainer = new JPanel();
        centerContainer.setOpaque(false);
        centerContainer.setLayout(new BoxLayout(centerContainer, BoxLayout.Y_AXIS));

        TimerBar bar = new TimerBar();
        bar.setPreferredSize(new Dimension(380, 28));
        bar.setMaximumSize(new Dimension(380, 28));
        bar.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextField answerField = new JTextField(10);
        answerField.setFont(ThemeManager.bodyFont(17));
        answerField.setForeground(INK_COLOR);
        answerField.setBackground(new Color(253, 250, 244));
        answerField.setCaretColor(INK_COLOR);
        answerField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(WOOD_DARK, 2, true),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)));

        final String placeholder = "Type your answer";
        answerField.setText(placeholder);
        answerField.setForeground(PLACEHOLDER_GRAY);
        answerField.addFocusListener(new FocusListener() {
            @Override
            public void focusGained(FocusEvent e) {
                if (answerField.getText().equals(placeholder)) {
                    answerField.setText("");
                    answerField.setForeground(INK_COLOR);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (answerField.getText().trim().isEmpty()) {
                    answerField.setText(placeholder);
                    answerField.setForeground(PLACEHOLDER_GRAY);
                }
            }
        });

        JButton submit = new JButton("Submit") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color fill = SUBMIT_BG;
                if (getModel().isPressed()) {
                    fill = fill.darker();
                } else if (getModel().isRollover()) {
                    fill = fill.brighter();
                }
                g2.setColor(fill);
                g2.fill(new RoundRectangle2D.Double(1, 1, getWidth() - 2, getHeight() - 2, 8, 8));
                g2.setColor(INK_COLOR);
                g2.setStroke(new BasicStroke(2.0f));
                g2.draw(new RoundRectangle2D.Double(1, 1, getWidth() - 2, getHeight() - 2, 8, 8));

                g2.setColor(Color.WHITE);
                g2.setFont(ThemeManager.headingFont(16));
                FontMetrics fm = g2.getFontMetrics();
                int tw = fm.stringWidth(getText());
                int tx = (getWidth() - tw) / 2;
                int ty = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(getText(), tx, ty);
                g2.dispose();
            }
        };
        submit.setFont(ThemeManager.headingFont(16));
        submit.setFocusPainted(false);
        submit.setBorderPainted(false);
        submit.setContentAreaFilled(false);
        submit.setOpaque(false);
        submit.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        submit.setPreferredSize(new Dimension(104, 38));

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
            int rodH = 12;

            g2.setPaint(new GradientPaint(0, rodH, SCROLL_LIGHT, 0, h - rodH, SCROLL_DARK));
            g2.fillRect(10, rodH - 2, w - 20, h - rodH * 2 + 4);
            g2.setColor(INK_COLOR);
            g2.setStroke(new BasicStroke(2.2f));
            g2.drawRect(10, rodH - 2, w - 20, h - rodH * 2 + 4);

            drawRoller(g2, 2, 2, w - 4, rodH);
            drawRoller(g2, 2, h - rodH - 2, w - 4, rodH);

            g2.dispose();
        }

        private void drawRoller(Graphics2D g2, int x, int y, int width, int height) {
            g2.setPaint(new GradientPaint(x, y, WOOD_LIGHT, x, y + height, WOOD_DARK));
            g2.fill(new RoundRectangle2D.Double(x, y, width, height, 6, 6));
            g2.setColor(INK_COLOR);
            g2.setStroke(new BasicStroke(2.0f));
            g2.draw(new RoundRectangle2D.Double(x, y, width, height, 6, 6));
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

            int w = getWidth();
            int h = getHeight();

            g2.setColor(BAR_TRACK);
            g2.fill(new RoundRectangle2D.Double(1, 1, w - 2, h - 2, 12, 12));

            int fillWidth = (int) Math.round((w - 4) * fraction);
            if (fillWidth > 0) {
                g2.setColor(secondsLeft <= 2 ? BAR_URGENT_RED : BAR_FILL_GOLD);
                g2.fill(new RoundRectangle2D.Double(2, 2, fillWidth, h - 4, 10, 10));
            }

            g2.setColor(INK_COLOR);
            g2.setStroke(new BasicStroke(1.8f));
            g2.draw(new RoundRectangle2D.Double(1, 1, w - 2, h - 2, 12, 12));

            String text = "Answer in " + secondsLeft + " s";
            g2.setColor(INK_COLOR);
            g2.setFont(ThemeManager.boldBodyFont(15));
            FontMetrics fm = g2.getFontMetrics();
            int tw = fm.stringWidth(text);
            int ty = (h + fm.getAscent() - fm.getDescent()) / 2;
            g2.drawString(text, (w - tw) / 2, ty);
            g2.dispose();
        }
    }
}