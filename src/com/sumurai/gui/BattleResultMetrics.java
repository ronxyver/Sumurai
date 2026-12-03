// OWNER: Franchesca Denise B. Manila
package com.sumurai.gui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.util.Locale;
import java.util.Objects;

/** Dojo battle result metrics panel presenting post-battle performance stats. */
public final class BattleResultMetrics extends JPanel {

    // ===== DOJO & WOOD FRAME PALETTE =====
    private static final Color WOOD_DARK = new Color(68, 42, 27);
    private static final Color WOOD_MID = new Color(112, 72, 46);
    private static final Color WOOD_LIGHT = new Color(152, 104, 68);
    private static final Color SCROLL_LIGHT = new Color(252, 246, 232);
    private static final Color SCROLL_DARK = new Color(235, 217, 185);
    private static final Color INK_COLOR = new Color(36, 30, 27);
    private static final Color TATAMI_BASE = new Color(166, 134, 94);
    private static final Color TATAMI_DARK = new Color(132, 96, 62);
    private static final Color TATAMI_LINE = new Color(96, 66, 40);
    private static final Color SHOJI_PAPER = new Color(246, 237, 218);
    private static final Color FLAME_ORANGE = new Color(235, 116, 42);
    private static final Color CRIMSON_BASE = new Color(168, 30, 40);
    private static final Color CRIMSON_HOVER = new Color(196, 44, 54);
    private static final Color GOLD_STAR = new Color(226, 182, 68);
    private static final Color PARCHMENT_BTN_HOVER = new Color(255, 250, 238);

    public enum MetricIcon {
        ACCURACY, TIME, STREAK
    }

    private final int secondsRemaining;
    private final int answeredTurns;
    private final int correctAnswers;
    private final long totalAnswerTimeMillis;
    private final int longestCorrectStreak;

    public BattleResultMetrics(
            int secondsRemaining,
            int answeredTurns,
            int correctAnswers,
            long totalAnswerTimeMillis,
            int longestCorrectStreak
    ) {
        this(
                true,
                computeStars(correctAnswers, answeredTurns, secondsRemaining),
                formatTimeLeft(secondsRemaining),
                formatAccuracy(correctAnswers, answeredTurns),
                formatAverageTime(totalAnswerTimeMillis, answeredTurns),
                Integer.toString(Math.max(0, longestCorrectStreak)),
                correctAnswers + " / " + answeredTurns,
                Integer.toString(Math.max(0, correctAnswers * 25)),
                true,
                () -> { },
                () -> { },
                () -> { },
                secondsRemaining,
                answeredTurns,
                correctAnswers,
                totalAnswerTimeMillis,
                longestCorrectStreak
        );
    }

    public BattleResultMetrics(
            boolean victory,
            int earnedStars,
            String timeLeftText,
            String accuracyText,
            String averageTimeText,
            String longestStreakText,
            boolean hasNextLevel,
            Runnable onNextLevel,
            Runnable onPlayAgain,
            Runnable onHome
    ) {
        this(
                victory,
                earnedStars,
                timeLeftText,
                accuracyText,
                averageTimeText,
                longestStreakText,
                "-",
                "-",
                hasNextLevel,
                onNextLevel,
                onPlayAgain,
                onHome
        );
    }

    public BattleResultMetrics(
            boolean victory,
            int earnedStars,
            String timeLeftText,
            String accuracyText,
            String averageTimeText,
            String longestStreakText,
            String questionsAnsweredText,
            String xpEarnedText,
            boolean hasNextLevel,
            Runnable onNextLevel,
            Runnable onPlayAgain,
            Runnable onHome
    ) {
        this(
                victory,
                earnedStars,
                timeLeftText,
                accuracyText,
                averageTimeText,
                longestStreakText,
                questionsAnsweredText,
                xpEarnedText,
                hasNextLevel,
                onNextLevel,
                onPlayAgain,
                onHome,
                0,
                0,
                0,
                0L,
                0
        );
    }

    private BattleResultMetrics(
            boolean victory,
            int earnedStars,
            String timeLeftText,
            String accuracyText,
            String averageTimeText,
            String longestStreakText,
            String questionsAnsweredText,
            String xpEarnedText,
            boolean hasNextLevel,
            Runnable onNextLevel,
            Runnable onPlayAgain,
            Runnable onHome,
            int secondsRemaining,
            int answeredTurns,
            int correctAnswers,
            long totalAnswerTimeMillis,
            int longestCorrectStreak
    ) {
        Objects.requireNonNull(timeLeftText, "timeLeftText");
        Objects.requireNonNull(accuracyText, "accuracyText");
        Objects.requireNonNull(averageTimeText, "averageTimeText");
        Objects.requireNonNull(longestStreakText, "longestStreakText");
        Objects.requireNonNull(questionsAnsweredText, "questionsAnsweredText");
        Objects.requireNonNull(xpEarnedText, "xpEarnedText");
        Objects.requireNonNull(onNextLevel, "onNextLevel");
        Objects.requireNonNull(onPlayAgain, "onPlayAgain");
        Objects.requireNonNull(onHome, "onHome");

        this.secondsRemaining = Math.max(0, secondsRemaining);
        this.answeredTurns = Math.max(0, answeredTurns);
        this.correctAnswers = Math.max(0, correctAnswers);
        this.totalAnswerTimeMillis = Math.max(0L, totalAnswerTimeMillis);
        this.longestCorrectStreak = Math.max(0, longestCorrectStreak);

        setLayout(new GridBagLayout());
        setOpaque(true);
        setBackground(ThemeManager.backgroundColor());

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.NONE;

        // 1. Scroll Header with Outcome, Stars & Time Remaining
        c.gridy = 0;
        c.insets = new Insets(6, 24, 12, 24);
        add(createMetricScrollHeader(victory, earnedStars, timeLeftText), c);

        // 2. Primary Battle Result Metric Plaques
        JPanel metricsRow = new JPanel(new GridLayout(1, 3, 20, 0));
        metricsRow.setOpaque(false);
        metricsRow.add(createMetricPlaque(MetricIcon.ACCURACY, "Accuracy", accuracyText));
        metricsRow.add(createMetricPlaque(MetricIcon.TIME, "Average time", averageTimeText));
        metricsRow.add(createMetricPlaque(MetricIcon.STREAK, "Longest streak", longestStreakText));

        c.gridy = 1;
        c.insets = new Insets(0, 24, 12, 24);
        add(metricsRow, c);

        // 3. Secondary Battle Metrics Strip
        c.gridy = 2;
        c.insets = new Insets(0, 24, 14, 24);
        add(createSecondaryMetricsStrip(
                victory ? "Victory" : "Defeat",
                questionsAnsweredText,
                xpEarnedText
        ), c);

        // 4. Bottom Action Buttons
        JPanel actionsRow = new JPanel(new GridLayout(1, 3, 18, 0));
        actionsRow.setOpaque(false);

        JButton nextBtn = createActionButton("Next Level", true);
        JButton retryBtn = createActionButton("Play Again", false);
        JButton homeBtn = createActionButton("Home", true);

        nextBtn.setEnabled(hasNextLevel);
        nextBtn.addActionListener(e -> onNextLevel.run());
        retryBtn.addActionListener(e -> onPlayAgain.run());
        homeBtn.addActionListener(e -> onHome.run());

        actionsRow.add(nextBtn);
        actionsRow.add(retryBtn);
        actionsRow.add(homeBtn);

        c.gridy = 3;
        c.insets = new Insets(0, 24, 12, 24);
        add(actionsRow, c);
    }

    public int getSecondsRemaining() {
        return secondsRemaining;
    }

    public int getAnsweredTurns() {
        return answeredTurns;
    }

    public int getCorrectAnswers() {
        return correctAnswers;
    }

    public long getTotalAnswerTimeMillis() {
        return totalAnswerTimeMillis;
    }

    public int getLongestCorrectStreak() {
        return longestCorrectStreak;
    }

    public int getLongestStreak() {
        return longestCorrectStreak;
    }

    public int getAccuracyPercent() {
        if (answeredTurns <= 0) {
            return 0;
        }
        return (int) Math.round((correctAnswers * 100.0) / answeredTurns);
    }

    public double getAccuracyPercentage() {
        if (answeredTurns <= 0) {
            return 0.0;
        }
        return (correctAnswers * 100.0) / answeredTurns;
    }

    public long getAverageAnswerTimeMillis() {
        if (answeredTurns <= 0) {
            return 0L;
        }
        return totalAnswerTimeMillis / answeredTurns;
    }

    public double getAverageAnswerTimeSeconds() {
        if (answeredTurns <= 0) {
            return 0.0;
        }
        return (totalAnswerTimeMillis / 1000.0) / answeredTurns;
    }

    private static int computeStars(int correctAnswers, int answeredTurns, int secondsRemaining) {
        if (answeredTurns <= 0) {
            return 1;
        }
        double acc = (correctAnswers * 100.0) / answeredTurns;
        if (acc >= 90.0 && secondsRemaining >= 15) {
            return 3;
        }
        if (acc >= 60.0) {
            return 2;
        }
        return 1;
    }

    private static String formatTimeLeft(int seconds) {
        int clamped = Math.max(0, seconds);
        return String.format(Locale.ROOT, "Time left: %d:%02d", clamped / 60, clamped % 60);
    }

    private static String formatAccuracy(int correct, int total) {
        if (total <= 0) {
            return "0%";
        }
        return String.format(Locale.ROOT, "%.0f%%", (correct * 100.0) / total);
    }

    private static String formatAverageTime(long totalMillis, int totalTurns) {
        if (totalTurns <= 0) {
            return "0.0 s";
        }
        return String.format(Locale.ROOT, "%.1f s", (totalMillis / 1000.0) / totalTurns);
    }

    // ===== DOJO INTERIOR BACKDROP =====
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        int floorY = (int) (h * 0.78);

        g2.setPaint(new GradientPaint(0, 0, SCROLL_LIGHT, 0, floorY, SCROLL_DARK));
        g2.fillRect(0, 0, w, floorY);

        g2.setPaint(new GradientPaint(0, floorY, TATAMI_BASE, 0, h, TATAMI_DARK));
        g2.fillRect(0, floorY, w, h - floorY);

        g2.setColor(TATAMI_LINE);
        g2.setStroke(new BasicStroke(2f));
        g2.drawLine(0, floorY, w, floorY);
        g2.drawLine(0, floorY + 6, w, floorY + 6);
        g2.drawLine(0, floorY + (int) ((h - floorY) * 0.48), w, floorY + (int) ((h - floorY) * 0.48));
        g2.drawLine((int) (w * 0.28), floorY, (int) (w * 0.16), h);
        g2.drawLine((int) (w * 0.72), floorY, (int) (w * 0.84), h);

        drawShojiScreen(g2, 0, 0, (int) (w * 0.14), floorY, true);
        drawShojiScreen(g2, (int) (w * 0.86), 0, (int) (w * 0.14), floorY, false);

        g2.setPaint(new GradientPaint(0, 0, WOOD_LIGHT, 0, 24, WOOD_DARK));
        g2.fillRect(0, 0, w, 24);
        g2.setColor(WOOD_DARK);
        g2.setStroke(new BasicStroke(2.2f));
        g2.drawLine(0, 24, w, 24);
        g2.fillRect((int) (w * 0.14), 0, 14, floorY);
        g2.fillRect((int) (w * 0.86) - 14, 0, 14, floorY);

        g2.setColor(new Color(255, 252, 246, 130));
        g2.setStroke(new BasicStroke(2f));
        g2.drawArc((int) (w * 0.08), (int) (h * 0.34), (int) (w * 0.24), 48, 180, 160);
        g2.drawArc((int) (w * 0.68), (int) (h * 0.30), (int) (w * 0.24), 48, 0, 160);

        int[][] petals = {
                {(int) (w * 0.18), (int) (h * 0.28)},
                {(int) (w * 0.23), (int) (h * 0.44)},
                {(int) (w * 0.77), (int) (h * 0.36)},
                {(int) (w * 0.82), (int) (h * 0.52)},
                {(int) (w * 0.35), (int) (h * 0.85)},
                {(int) (w * 0.64), (int) (h * 0.87)}
        };
        for (int[] p : petals) {
            g2.setColor(new Color(235, 162, 172, 210));
            g2.fillOval(p[0], p[1], 8, 5);
        }

        g2.dispose();
    }

    private void drawShojiScreen(Graphics2D g2, int x, int y, int w, int h, boolean leftSide) {
        g2.setColor(SHOJI_PAPER);
        g2.fillRect(x, y, w, h);

        g2.setColor(WOOD_MID);
        g2.setStroke(new BasicStroke(2f));
        int cols = 3;
        int rows = 6;
        int colW = Math.max(12, w / cols);
        int rowH = Math.max(18, (h - 36) / rows);

        for (int r = 0; r <= rows; r++) {
            int ry = 28 + r * rowH;
            g2.drawLine(x, ry, x + w, ry);
        }
        for (int c = 0; c <= cols; c++) {
            int cx = x + c * colW;
            g2.drawLine(cx, 24, cx, h);
        }

        g2.setColor(WOOD_DARK);
        if (leftSide) {
            g2.fillRect(x + w - 8, 0, 8, h);
        } else {
            g2.fillRect(x, 0, 8, h);
        }
    }

    // ===== HANGING SCROLL METRICS HEADER =====
    private JComponent createMetricScrollHeader(boolean victory, int earnedStars, String timeLeftText) {
        JComponent scroll = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();
                int rodH = 14;
                int bodyX = 34;
                int bodyW = w - 68;
                int bodyY = rodH - 2;
                int bodyH = h - rodH * 2 + 4;

                g2.setPaint(new GradientPaint(0, bodyY, SCROLL_LIGHT, 0, bodyY + bodyH, SCROLL_DARK));
                g2.fillRect(bodyX, bodyY, bodyW, bodyH);
                g2.setColor(WOOD_DARK);
                g2.setStroke(new BasicStroke(2.4f));
                g2.drawRect(bodyX, bodyY, bodyW, bodyH);

                drawHorizontalRoller(g2, 8, 2, w - 16, rodH);
                drawHorizontalRoller(g2, 8, h - rodH - 2, w - 16, rodH);

                String heading = victory ? "Battle Victory" : "Battle Defeat";
                g2.setFont(ThemeManager.headingFont(40));
                FontMetrics fm = g2.getFontMetrics();
                int hx = (w - fm.stringWidth(heading)) / 2;
                int hy = bodyY + 46;

                g2.setColor(WOOD_DARK);
                g2.drawString(heading, hx + 2, hy + 2);
                g2.setColor(victory ? GOLD_STAR : CRIMSON_BASE);
                g2.drawString(heading, hx, hy);

                int clampedStars = Math.max(0, Math.min(3, earnedStars));
                int spacing = 44;
                int startX = w / 2 - spacing;
                int starY = hy + 25;
                for (int i = 0; i < 3; i++) {
                    Polygon star = createStarPolygon(startX + i * spacing, starY, 16, 7);
                    g2.setColor(i < clampedStars ? GOLD_STAR : SCROLL_DARK);
                    g2.fill(star);
                    g2.setColor(WOOD_DARK);
                    g2.setStroke(new BasicStroke(2f));
                    g2.draw(star);
                }

                g2.setFont(ThemeManager.boldBodyFont(14));
                g2.setColor(INK_COLOR);
                FontMetrics tFm = g2.getFontMetrics();
                g2.drawString(timeLeftText, (w - tFm.stringWidth(timeLeftText)) / 2, starY + 31);

                g2.dispose();
            }

            private void drawHorizontalRoller(Graphics2D g2, int x, int y, int width, int height) {
                g2.setPaint(new GradientPaint(0, y, WOOD_LIGHT, 0, y + height, WOOD_DARK));
                g2.fill(new RoundRectangle2D.Double(x, y, width, height, 8, 8));
                g2.setColor(WOOD_DARK);
                g2.setStroke(new BasicStroke(2.2f));
                g2.draw(new RoundRectangle2D.Double(x, y, width, height, 8, 8));
            }
        };
        scroll.setPreferredSize(new Dimension(490, 166));
        return scroll;
    }

    // ===== PRIMARY BATTLE METRIC PLAQUE =====
    private JPanel createMetricPlaque(MetricIcon icon, String label, String value) {
        JPanel plaque = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                g2.setPaint(new GradientPaint(0, 0, WOOD_LIGHT, 0, h, WOOD_DARK));
                g2.fill(new RoundRectangle2D.Double(2, 2, w - 4, h - 4, 8, 8));
                g2.setColor(WOOD_DARK);
                g2.setStroke(new BasicStroke(2.4f));
                g2.draw(new RoundRectangle2D.Double(2, 2, w - 4, h - 4, 8, 8));

                int ix = 12;
                int iy = 12;
                int iw = w - 24;
                int ih = h - 24;
                g2.setPaint(new GradientPaint(0, iy, SCROLL_LIGHT, 0, iy + ih, SCROLL_DARK));
                g2.fill(new RoundRectangle2D.Double(ix, iy, iw, ih, 8, 8));
                g2.setColor(WOOD_DARK);
                g2.setStroke(new BasicStroke(1.8f));
                g2.draw(new RoundRectangle2D.Double(ix, iy, iw, ih, 8, 8));

                g2.dispose();
            }
        };
        plaque.setOpaque(false);
        plaque.setPreferredSize(new Dimension(210, 144));
        plaque.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JComponent iconComp = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int cx = getWidth() / 2;
                int cy = getHeight() / 2;

                switch (icon) {
                    case ACCURACY:
                        g2.setColor(CRIMSON_BASE);
                        g2.fillOval(cx - 15, cy - 15, 30, 30);
                        g2.setColor(SCROLL_LIGHT);
                        g2.fillOval(cx - 10, cy - 10, 20, 20);
                        g2.setColor(CRIMSON_BASE);
                        g2.fillOval(cx - 5, cy - 5, 10, 10);
                        g2.setColor(WOOD_DARK);
                        g2.setStroke(new BasicStroke(1.8f));
                        g2.drawOval(cx - 15, cy - 15, 30, 30);
                        break;
                    case TIME:
                        g2.setColor(SCROLL_LIGHT);
                        g2.fillOval(cx - 14, cy - 14, 28, 28);
                        g2.setColor(WOOD_DARK);
                        g2.setStroke(new BasicStroke(2.2f));
                        g2.drawOval(cx - 14, cy - 14, 28, 28);
                        g2.drawLine(cx, cy, cx, cy - 8);
                        g2.drawLine(cx, cy, cx + 6, cy);
                        break;
                    case STREAK:
                        Polygon flame = new Polygon(
                                new int[]{cx, cx + 12, cx + 9, cx + 13, cx + 5, cx, cx - 8, cx - 12, cx - 8},
                                new int[]{cy - 16, cy - 4, cy + 4, cy + 12, cy + 16, cy + 14, cy + 16, cy + 8, cy - 4},
                                9
                        );
                        g2.setColor(FLAME_ORANGE);
                        g2.fill(flame);
                        g2.setColor(WOOD_DARK);
                        g2.setStroke(new BasicStroke(1.8f));
                        g2.draw(flame);
                        break;
                }
                g2.dispose();
            }
        };
        iconComp.setPreferredSize(new Dimension(40, 36));

        JLabel titleLbl = new JLabel(label, SwingConstants.CENTER);
        titleLbl.setFont(ThemeManager.boldBodyFont(15));
        titleLbl.setForeground(INK_COLOR);

        JLabel valLbl = new JLabel(value, SwingConstants.CENTER);
        valLbl.setFont(ThemeManager.boldBodyFont(25));
        valLbl.setForeground(INK_COLOR);

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.insets = new Insets(0, 0, 3, 0);
        plaque.add(iconComp, c);

        c.gridy = 1;
        c.insets = new Insets(0, 0, 2, 0);
        plaque.add(titleLbl, c);

        c.gridy = 2;
        c.insets = new Insets(0, 0, 0, 0);
        plaque.add(valLbl, c);

        return plaque;
    }

    // ===== SECONDARY BATTLE METRICS BAR =====
    private JPanel createSecondaryMetricsStrip(String statusText, String questionsText, String xpText) {
        JPanel strip = new JPanel(new GridLayout(1, 3, 14, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();
                g2.setPaint(new GradientPaint(0, 0, SCROLL_LIGHT, 0, h, SCROLL_DARK));
                g2.fill(new RoundRectangle2D.Double(2, 2, w - 4, h - 4, 8, 8));
                g2.setColor(WOOD_DARK);
                g2.setStroke(new BasicStroke(2.2f));
                g2.draw(new RoundRectangle2D.Double(2, 2, w - 4, h - 4, 8, 8));
                g2.dispose();
            }
        };
        strip.setOpaque(false);
        strip.setPreferredSize(new Dimension(670, 52));
        strip.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));

        strip.add(createInlineMetric("Outcome:", statusText));
        strip.add(createInlineMetric("Answered:", questionsText));
        strip.add(createInlineMetric("XP Gained:", xpText));
        return strip;
    }

    private JPanel createInlineMetric(String key, String val) {
        JPanel cell = new JPanel(new GridBagLayout());
        cell.setOpaque(false);

        JLabel kLbl = new JLabel(key + " ");
        kLbl.setFont(ThemeManager.boldBodyFont(13));
        kLbl.setForeground(WOOD_MID);

        JLabel vLbl = new JLabel(val);
        vLbl.setFont(ThemeManager.boldBodyFont(14));
        vLbl.setForeground(INK_COLOR);

        cell.add(kLbl);
        cell.add(vLbl);
        return cell;
    }

    // ===== ACTION BUTTONS =====
    private JButton createActionButton(String text, boolean primaryCrimson) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();
                boolean hover = isEnabled() && getModel().isRollover();

                Color fill;
                Color fg;
                if (!isEnabled()) {
                    fill = SCROLL_DARK;
                    fg = WOOD_MID;
                } else if (primaryCrimson) {
                    fill = hover ? CRIMSON_HOVER : CRIMSON_BASE;
                    fg = Color.WHITE;
                } else {
                    fill = hover ? PARCHMENT_BTN_HOVER : SCROLL_LIGHT;
                    fg = INK_COLOR;
                }

                g2.setColor(fill);
                g2.fill(new RoundRectangle2D.Double(2, 2, w - 4, h - 4, 8, 8));

                g2.setColor(WOOD_DARK);
                g2.setStroke(new BasicStroke(2.2f));
                g2.draw(new RoundRectangle2D.Double(2, 2, w - 4, h - 4, 8, 8));

                g2.setFont(ThemeManager.boldBodyFont(17));
                g2.setColor(fg);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(), (w - fm.stringWidth(getText())) / 2,
                        (h + fm.getAscent() - fm.getDescent()) / 2);

                g2.dispose();
            }
        };
        btn.setPreferredSize(new Dimension(176, 46));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private Polygon createStarPolygon(int cx, int cy, int outerR, int innerR) {
        int[] xs = new int[10];
        int[] ys = new int[10];
        for (int i = 0; i < 10; i++) {
            double r = (i % 2 == 0) ? outerR : innerR;
            double angle = Math.toRadians(-90 + i * 36);
            xs[i] = (int) Math.round(cx + Math.cos(angle) * r);
            ys[i] = (int) Math.round(cy + Math.sin(angle) * r);
        }
        return new Polygon(xs, ys, 10);
    }
}