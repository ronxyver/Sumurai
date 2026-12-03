package com.sumurai.gui;

import com.sumurai.model.BattleOutcome;
import com.sumurai.model.BattleStats;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.util.Locale;
import java.util.Objects;

public final class ResultPanel extends JPanel {
    private static final Color PARCHMENT_BG = new Color(0xF6, 0xEA, 0xCF);
    private static final Color PARCHMENT_SHADOW = new Color(0xE0, 0xCE, 0xAA);
    private static final Color WOOD_PRIMARY = new Color(0x5A, 0x3A, 0x22);
    private static final Color WOOD_DARK = new Color(0x3B, 0x23, 0x13);
    private static final Color INK_COLOR = new Color(0x22, 0x1C, 0x18);
    private static final Color GOLD_FILL = new Color(0xDC, 0xB3, 0x42);
    private static final Color DEFEAT_FILL = new Color(0xC0, 0x39, 0x2B);
    private static final Color CRIMSON_BTN = new Color(0xB3, 0x26, 0x24);
    private static final Color DOJO_WALL = new Color(0x46, 0x3A, 0x32);
    private static final Color DOJO_BEAM = new Color(0x2B, 0x21, 0x1B);
    private static final Color SHOJI_PAPER = new Color(0xD8, 0xD0, 0xC1);

    public ResultPanel(BattleOutcome outcome, BattleStats stats,
                       Runnable onHome, Runnable onDashboard, Runnable onLeaderboard) {
        this(outcome, stats, emptyMetrics(),
                "Home", "Dashboard", "Leaderboard",
                onHome, onDashboard, onLeaderboard, true);
    }

    public ResultPanel(BattleOutcome outcome, BattleStats stats, BattleResultMetrics metrics,
                       Runnable onNextLevel, Runnable onPlayAgain, Runnable onHome,
                       boolean canAdvance) {
        this(outcome, stats, metrics,
                canAdvance ? "Next Level" : outcome == BattleOutcome.PLAYER_WON
                        ? "Stage Complete" : "Retry Level",
                "Play Again", "Home",
                onNextLevel, onPlayAgain, onHome,
                canAdvance || outcome == BattleOutcome.OPPONENT_WON
                        || outcome == BattleOutcome.DRAW);
    }

    private ResultPanel(BattleOutcome outcome, BattleStats stats, BattleResultMetrics metrics,
                        String primaryLabel, String secondaryLabel, String homeLabel,
                        Runnable onPrimary, Runnable onSecondary, Runnable onHome,
                        boolean primaryEnabled) {
        Objects.requireNonNull(outcome, "outcome");
        if (outcome == BattleOutcome.IN_PROGRESS) {
            throw new IllegalArgumentException("A completed battle is required.");
        }
        Objects.requireNonNull(stats, "stats");
        Objects.requireNonNull(metrics, "metrics");
        Objects.requireNonNull(onPrimary, "onPrimary");
        Objects.requireNonNull(onSecondary, "onSecondary");
        Objects.requireNonNull(onHome, "onHome");

        setLayout(new BorderLayout(0, 18));
        setBorder(BorderFactory.createEmptyBorder(20, 60, 28, 60));

        boolean isVictory = outcome == BattleOutcome.PLAYER_WON;
        int starsEarned = calculateStars(isVictory, metrics);

        HangingScrollHeader header = new HangingScrollHeader(
                isVictory ? "Victory" : "Defeat",
                isVictory,
                starsEarned,
                "Time left: " + formatTime(metrics.getSecondsRemaining())
        );
        header.setPreferredSize(new Dimension(560, 235));

        JPanel headerWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        headerWrapper.setOpaque(false);
        headerWrapper.add(header);
        add(headerWrapper, BorderLayout.NORTH);

        JPanel cardsRow = new JPanel(new GridLayout(1, 3, 24, 0));
        cardsRow.setOpaque(false);
        cardsRow.add(new WoodenPlaqueCard(
                MetricType.ACCURACY,
                "Accuracy",
                metrics.getAccuracyPercent() + "%"
        ));
        cardsRow.add(new WoodenPlaqueCard(
                MetricType.AVERAGE_TIME,
                "Average time",
                String.format(Locale.ROOT, "%.1f s", metrics.getAverageAnswerTimeMillis() / 1000.0)
        ));
        cardsRow.add(new WoodenPlaqueCard(
                MetricType.STREAK,
                "Longest streak",
                String.valueOf(metrics.getLongestStreak())
        ));

        JPanel cardsWrapper = new JPanel(new BorderLayout());
        cardsWrapper.setOpaque(false);
        cardsWrapper.setBorder(BorderFactory.createEmptyBorder(4, 30, 4, 30));
        cardsWrapper.add(cardsRow, BorderLayout.CENTER);
        add(cardsWrapper, BorderLayout.CENTER);

        JButton primaryButton = createStyledButton(primaryLabel, true);
        JButton secondaryButton = createStyledButton(secondaryLabel, false);
        JButton homeButton = createStyledButton(homeLabel, true);

        primaryButton.setEnabled(primaryEnabled);
        primaryButton.addActionListener(event -> onPrimary.run());
        secondaryButton.addActionListener(event -> onSecondary.run());
        homeButton.addActionListener(event -> onHome.run());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 24, 0));
        actions.setOpaque(false);
        actions.add(primaryButton);
        actions.add(secondaryButton);
        actions.add(homeButton);
        add(actions, BorderLayout.SOUTH);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        g2.setColor(DOJO_WALL);
        g2.fillRect(0, 0, w, h);

        int floorY = (int) (h * 0.72);
        g2.setColor(new Color(0x8C, 0x83, 0x6B));
        g2.fillRect(0, floorY, w, h - floorY);

        g2.setColor(DOJO_BEAM);
        g2.fillRect(0, floorY - 8, w, 12);
        int sideW = Math.max(90, w / 8);
        g2.fillRect(sideW, 0, 14, floorY);
        g2.fillRect(w - sideW - 14, 0, 14, floorY);

        g2.setColor(SHOJI_PAPER);
        g2.fillRect(0, 20, sideW, floorY - 28);
        g2.fillRect(w - sideW, 20, sideW, floorY - 28);

        g2.setColor(DOJO_BEAM);
        g2.setStroke(new BasicStroke(3f));
        for (int i = 1; i <= 4; i++) {
            int y = 20 + ((floorY - 28) * i) / 5;
            g2.drawLine(0, y, sideW, y);
            g2.drawLine(w - sideW, y, w, y);
        }
        g2.drawLine(sideW / 2, 20, sideW / 2, floorY - 8);
        g2.drawLine(w - sideW / 2, 20, w - sideW / 2, floorY - 8);

        g2.setColor(new Color(0x52, 0x48, 0x3A));
        for (int x = 0; x < w; x += 140) {
            g2.drawLine(x, floorY, x - 60, h);
        }

        g2.setColor(new Color(0xF4, 0xB8, 0xC8, 160));
        int[][] petals = {
                {120, 140}, {210, 260}, {160, 410}, {320, 480},
                {w - 150, 170}, {w - 220, 310}, {w - 130, 440}, {w - 300, 500}
        };
        for (int[] p : petals) {
            g2.fillOval(p[0], p[1], 10, 6);
        }

        g2.dispose();
    }

    private JButton createStyledButton(String text, boolean isCrimson) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Color base = isCrimson ? CRIMSON_BTN : PARCHMENT_BG;
                if (!isEnabled()) {
                    base = new Color(0x7A, 0x72, 0x6B);
                } else if (getModel().isPressed()) {
                    base = base.darker();
                } else if (getModel().isRollover()) {
                    base = isCrimson ? new Color(0xC9, 0x33, 0x30) : new Color(0xFF, 0xF5, 0xDF);
                }

                g2.setColor(base);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);

                g2.setColor(WOOD_DARK);
                g2.setStroke(new BasicStroke(2.5f));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 14, 14);

                g2.setColor(isCrimson ? Color.WHITE : INK_COLOR);
                g2.setFont(getFont());
                int tw = g2.getFontMetrics().stringWidth(getText());
                int tx = (getWidth() - tw) / 2;
                int ty = (getHeight() + g2.getFontMetrics().getAscent() - g2.getFontMetrics().getDescent()) / 2;
                g2.drawString(getText(), tx, ty);
                g2.dispose();
            }
        };
        button.setFont(new Font("SansSerif", Font.BOLD, 20));
        button.setPreferredSize(new Dimension(175, 52));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        return button;
    }

    private static int calculateStars(boolean isVictory, BattleResultMetrics metrics) {
        if (!isVictory) {
            return 0;
        }
        int acc = metrics.getAccuracyPercent();
        if (acc >= 90 && metrics.getSecondsRemaining() >= 15) {
            return 3;
        }
        if (acc >= 60) {
            return 2;
        }
        return 1;
    }

    private static String formatTime(int seconds) {
        return String.format("%d:%02d", seconds / 60, seconds % 60);
    }

    private static BattleResultMetrics emptyMetrics() {
        return new BattleResultMetrics(0, 0, 0, 0, 0);
    }

    private enum MetricType {
        ACCURACY, AVERAGE_TIME, STREAK
    }

    private static final class HangingScrollHeader extends JComponent {
        private final String title;
        private final boolean isVictory;
        private final int stars;
        private final String subtitle;

        HangingScrollHeader(String title, boolean isVictory, int stars, String subtitle) {
            this.title = title;
            this.isVictory = isVictory;
            this.stars = stars;
            this.subtitle = subtitle;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            int rodY = 14;
            int rodH = 14;
            g2.setColor(WOOD_PRIMARY);
            g2.fillRoundRect(10, rodY, w - 20, rodH, 8, 8);
            g2.setColor(WOOD_DARK);
            g2.setStroke(new BasicStroke(2.5f));
            g2.drawRoundRect(10, rodY, w - 20, rodH, 8, 8);

            g2.fillRoundRect(4, rodY - 3, 14, rodH + 6, 4, 4);
            g2.fillRoundRect(w - 18, rodY - 3, 14, rodH + 6, 4, 4);

            int bodyX = 48;
            int bodyW = w - 96;
            int bodyY = rodY + rodH;
            int bodyH = h - bodyY - 8;

            g2.setColor(PARCHMENT_BG);
            g2.fillRect(bodyX, bodyY, bodyW, bodyH);
            g2.setColor(WOOD_DARK);
            g2.drawRect(bodyX, bodyY, bodyW, bodyH);

            int rollW = 24;
            g2.setColor(PARCHMENT_SHADOW);
            g2.fillRoundRect(bodyX - rollW + 2, bodyY - 4, rollW, bodyH + 8, 12, 12);
            g2.fillRoundRect(bodyX + bodyW - 2, bodyY - 4, rollW, bodyH + 8, 12, 12);
            g2.setColor(WOOD_DARK);
            g2.drawRoundRect(bodyX - rollW + 2, bodyY - 4, rollW, bodyH + 8, 12, 12);
            g2.drawRoundRect(bodyX + bodyW - 2, bodyY - 4, rollW, bodyH + 8, 12, 12);

            g2.setFont(new Font("SansSerif", Font.BOLD, 56));
            int tw = g2.getFontMetrics().stringWidth(title);
            int tx = (w - tw) / 2;
            int ty = bodyY + 68;

            g2.setColor(WOOD_DARK);
            g2.drawString(title, tx - 2, ty);
            g2.drawString(title, tx + 2, ty);
            g2.drawString(title, tx, ty - 2);
            g2.drawString(title, tx, ty + 2);

            g2.setColor(isVictory ? GOLD_FILL : DEFEAT_FILL);
            g2.drawString(title, tx, ty);

            int starSize = 24;
            int starGap = 58;
            int startX = w / 2 - starGap;
            int starY = bodyY + 108;
            for (int i = 0; i < 3; i++) {
                drawStar(g2, startX + i * starGap, starY, starSize, i < stars);
            }

            g2.setFont(new Font("SansSerif", Font.PLAIN, 20));
            g2.setColor(INK_COLOR);
            int sw = g2.getFontMetrics().stringWidth(subtitle);
            g2.drawString(subtitle, (w - sw) / 2, bodyY + bodyH - 18);

            g2.dispose();
        }

        private void drawStar(Graphics2D g2, int cx, int cy, int outerR, boolean filled) {
            int innerR = (int) (outerR * 0.45);
            Polygon poly = new Polygon();
            for (int i = 0; i < 10; i++) {
                double angle = Math.toRadians(-90 + i * 36);
                int r = (i % 2 == 0) ? outerR : innerR;
                poly.addPoint(cx + (int) Math.round(r * Math.cos(angle)),
                        cy + (int) Math.round(r * Math.sin(angle)));
            }
            g2.setColor(filled ? GOLD_FILL : PARCHMENT_BG);
            g2.fillPolygon(poly);
            g2.setColor(WOOD_DARK);
            g2.setStroke(new BasicStroke(2f));
            g2.drawPolygon(poly);
        }
    }

    private static final class WoodenPlaqueCard extends JPanel {
        private final MetricType type;
        private final String label;
        private final String value;

        WoodenPlaqueCard(MetricType type, String label, String value) {
            this.type = type;
            this.label = label;
            this.value = value;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            g2.setColor(WOOD_PRIMARY);
            g2.fillRect(8, 12, w - 16, h - 22);
            g2.setColor(WOOD_DARK);
            g2.setStroke(new BasicStroke(2.5f));
            g2.drawRect(8, 12, w - 16, h - 22);

            g2.setColor(WOOD_PRIMARY);
            g2.fillRoundRect(2, 6, w - 4, 12, 4, 4);
            g2.fillRoundRect(2, h - 16, w - 4, 12, 4, 4);
            g2.setColor(WOOD_DARK);
            g2.drawRoundRect(2, 6, w - 4, 12, 4, 4);
            g2.drawRoundRect(2, h - 16, w - 4, 12, 4, 4);

            int px = 22;
            int py = 24;
            int pw = w - 44;
            int ph = h - 46;
            g2.setColor(PARCHMENT_BG);
            g2.fillRect(px, py, pw, ph);
            g2.setColor(WOOD_DARK);
            g2.setStroke(new BasicStroke(1.8f));
            g2.drawRect(px, py, pw, ph);

            int iconCx = w / 2;
            int iconCy = py + 34;
            drawMetricIcon(g2, iconCx, iconCy);

            g2.setFont(new Font("SansSerif", Font.PLAIN, 20));
            g2.setColor(INK_COLOR);
            int lw = g2.getFontMetrics().stringWidth(label);
            g2.drawString(label, (w - lw) / 2, iconCy + 42);

            g2.setFont(new Font("SansSerif", Font.BOLD, 34));
            int vw = g2.getFontMetrics().stringWidth(value);
            g2.drawString(value, (w - vw) / 2, iconCy + 84);

            g2.dispose();
        }

        private void drawMetricIcon(Graphics2D g2, int cx, int cy) {
            g2.setStroke(new BasicStroke(2.2f));
            if (type == MetricType.ACCURACY) {
                g2.setColor(CRIMSON_BTN);
                g2.fillOval(cx - 18, cy - 18, 36, 36);
                g2.setColor(WOOD_DARK);
                g2.drawOval(cx - 18, cy - 18, 36, 36);

                g2.setColor(PARCHMENT_BG);
                g2.fillOval(cx - 11, cy - 11, 22, 22);
                g2.setColor(CRIMSON_BTN);
                g2.fillOval(cx - 5, cy - 5, 10, 10);

                g2.setColor(WOOD_DARK);
                g2.drawLine(cx + 2, cy - 2, cx + 18, cy - 18);
            } else if (type == MetricType.AVERAGE_TIME) {
                g2.setColor(new Color(0xE8, 0xDF, 0xCC));
                g2.fillOval(cx - 18, cy - 18, 36, 36);
                g2.setColor(WOOD_DARK);
                g2.drawOval(cx - 18, cy - 18, 36, 36);
                g2.drawLine(cx, cy, cx, cy - 11);
                g2.drawLine(cx, cy, cx + 8, cy + 4);
            } else {
                Path2D flame = new Path2D.Double();
                flame.moveTo(cx, cy - 20);
                flame.curveTo(cx + 16, cy - 6, cx + 18, cy + 14, cx, cy + 18);
                flame.curveTo(cx - 18, cy + 14, cx - 16, cy - 6, cx, cy - 20);
                g2.setColor(new Color(0xE0, 0x5A, 0x36));
                g2.fill(flame);
                g2.setColor(WOOD_DARK);
                g2.draw(flame);

                Polygon star = new Polygon();
                for (int i = 0; i < 10; i++) {
                    double angle = Math.toRadians(-90 + i * 36);
                    int r = (i % 2 == 0) ? 9 : 4;
                    star.addPoint(cx + (int) Math.round(r * Math.cos(angle)),
                            (cy + 3) + (int) Math.round(r * Math.sin(angle)));
                }
                g2.setColor(GOLD_FILL);
                g2.fillPolygon(star);
                g2.setColor(WOOD_DARK);
                g2.drawPolygon(star);
            }
        }
    }
}
