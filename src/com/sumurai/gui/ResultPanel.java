// OWNER: Franchesca Denise B. Manila
package com.sumurai.gui;

import com.sumurai.model.BattleOutcome;
import com.sumurai.model.BattleStats;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.Locale;
import java.util.Objects;

/** Post-battle results screen aligned to the Sumurai dojo scroll & tatami concept. */
public final class ResultPanel extends JPanel {
    // Unified Sumurai dojo palette
    private static final Color DOJO_WALL_TOP = new Color(243, 236, 224);
    private static final Color DOJO_WALL_BOTTOM = new Color(230, 222, 200);
    private static final Color SUN_DISC = new Color(198, 66, 66, 185);
    private static final Color BAMBOO_STALK = new Color(148, 170, 128, 165);
    private static final Color BAMBOO_JOINT = new Color(114, 138, 96, 195);
    private static final Color WOOD_DARK = new Color(62, 37, 22);
    private static final Color WOOD_MID = new Color(102, 64, 40);
    private static final Color WOOD_LIGHT = new Color(142, 95, 60);
    private static final Color TATAMI_TOP = new Color(204, 178, 130);
    private static final Color TATAMI_BOTTOM = new Color(180, 152, 104);
    private static final Color TATAMI_SEAM = new Color(46, 36, 26);

    private static final Color SCROLL_LIGHT = new Color(250, 243, 228);
    private static final Color SCROLL_DARK = new Color(233, 217, 188);
    private static final Color INK_COLOR = new Color(34, 24, 24);
    private static final Color GOLD_FILL = new Color(218, 178, 74);
    private static final Color STAR_GOLD = new Color(242, 201, 76);
    private static final Color CRIMSON_BTN = new Color(168, 34, 42);
    private static final Color DISABLED_BTN = new Color(198, 198, 198);

    public ResultPanel(BattleOutcome outcome, BattleStats stats,
                       Runnable onHome, Runnable onDashboard, Runnable onLeaderboard) {
        this(outcome, stats, emptyMetrics(),
                "Home", "Dashboard", "Leaderboard",
                onHome, onDashboard, onLeaderboard, true, false);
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
                        || outcome == BattleOutcome.DRAW,
                true);
    }

    private ResultPanel(BattleOutcome outcome, BattleStats stats, BattleResultMetrics metrics,
                        String primaryLabel, String secondaryLabel, String homeLabel,
                        Runnable onPrimary, Runnable onSecondary, Runnable onHome,
                        boolean primaryEnabled, boolean journeyResult) {
        Objects.requireNonNull(outcome, "outcome");
        if (outcome == BattleOutcome.IN_PROGRESS) {
            throw new IllegalArgumentException("A completed battle is required.");
        }
        Objects.requireNonNull(stats, "stats");
        Objects.requireNonNull(metrics, "metrics");
        Objects.requireNonNull(onPrimary, "onPrimary");
        Objects.requireNonNull(onSecondary, "onSecondary");
        Objects.requireNonNull(onHome, "onHome");

        setLayout(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(26, 48, 22, 48));

        boolean isVictory = outcome == BattleOutcome.PLAYER_WON;
        int starsEarned = calculateStars(isVictory, metrics);

        HangingScrollHeader header = new HangingScrollHeader(
                isVictory ? "Victory" : "Defeat",
                isVictory,
                starsEarned,
                "Time left: " + formatTime(metrics.getSecondsRemaining())
        );
        header.setPreferredSize(new Dimension(540, 214));

        JPanel headerWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        headerWrapper.setOpaque(false);
        headerWrapper.add(header);
        add(headerWrapper, BorderLayout.NORTH);

        JPanel cardsRow = new JPanel(new GridLayout(1, 3, 22, 0));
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
        cardsWrapper.setBorder(BorderFactory.createEmptyBorder(4, 24, 8, 24));
        cardsWrapper.add(cardsRow, BorderLayout.CENTER);
        add(cardsWrapper, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 22, 6));
        actions.setOpaque(false);
        if (journeyResult && !isVictory) {
            JButton retryButton = createStyledButton("Retry Level", ButtonStyle.GOLD);
            retryButton.addActionListener(event -> onPrimary.run());
            JButton homeButton = createStyledButton("Home", ButtonStyle.CRIMSON);
            homeButton.addActionListener(event -> onHome.run());
            actions.add(retryButton);
            actions.add(homeButton);
        } else {
            JButton primaryButton = createStyledButton(primaryLabel, ButtonStyle.CRIMSON);
            JButton secondaryButton = createStyledButton(secondaryLabel, ButtonStyle.GOLD);
            JButton homeButton = createStyledButton(homeLabel, ButtonStyle.CRIMSON);

            primaryButton.setEnabled(primaryEnabled);
            primaryButton.addActionListener(event -> onPrimary.run());
            secondaryButton.addActionListener(event -> onSecondary.run());
            homeButton.addActionListener(event -> onHome.run());

            actions.add(primaryButton);
            actions.add(secondaryButton);
            actions.add(homeButton);
        }
        add(actions, BorderLayout.SOUTH);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        int beamH = 14;
        int floorY = (int) Math.round(h * 0.78);
        int deckH = 16;

        // Warm cream dojo wall
        g2.setPaint(new GradientPaint(0, beamH, DOJO_WALL_TOP, 0, floorY, DOJO_WALL_BOTTOM));
        g2.fillRect(0, 0, w, floorY);

        // Subtle crimson sun disc
        int sunR = Math.max(52, Math.min(76, w / 13));
        g2.setColor(SUN_DISC);
        g2.fillOval((int) (w * 0.22) - sunR, (int) (floorY * 0.44) - sunR, sunR * 2, sunR * 2);

        // Bamboo groves on left & right flanks
        drawBambooBackdrop(g2, w, floorY);

        // Top timber beam
        g2.setPaint(new GradientPaint(0, 0, WOOD_LIGHT, 0, beamH, WOOD_DARK));
        g2.fillRect(0, 0, w, beamH);
        g2.setColor(INK_COLOR);
        g2.setStroke(new BasicStroke(2.2f));
        g2.drawLine(0, beamH, w, beamH);

        // Wooden stage ledge
        g2.setPaint(new GradientPaint(0, floorY - deckH, WOOD_MID, 0, floorY, WOOD_DARK));
        g2.fillRect(0, floorY - deckH, w, deckH);
        g2.setColor(WOOD_LIGHT);
        g2.fillRect(0, floorY - deckH + 2, w, 3);
        g2.setColor(INK_COLOR);
        g2.drawLine(0, floorY - deckH, w, floorY - deckH);

        // Tatami mat floor with perspective seams
        g2.setPaint(new GradientPaint(0, floorY, TATAMI_TOP, 0, h, TATAMI_BOTTOM));
        g2.fillRect(0, floorY, w, h - floorY);

        g2.setColor(TATAMI_SEAM);
        g2.setStroke(new BasicStroke(3.0f));
        g2.drawLine(0, floorY, w, floorY);
        g2.drawLine((int) Math.round(w * 0.28), floorY, (int) Math.round(w * 0.17), h);
        g2.drawLine((int) Math.round(w * 0.72), floorY, (int) Math.round(w * 0.83), h);

        g2.dispose();
    }

    private void drawBambooBackdrop(Graphics2D g2, int width, int floorY) {
        int[] xPositions = {
                18, 44, 72, 102, 138, 174,
                width - 182, width - 146, width - 110, width - 80, width - 52, width - 26
        };
        int[] widths = {8, 11, 7, 10, 8, 11, 11, 8, 10, 7, 11, 8};

        for (int i = 0; i < xPositions.length; i++) {
            int x = xPositions[i];
            if (x < 0 || x > width) {
                continue;
            }
            int stalkW = widths[i];
            g2.setColor(BAMBOO_STALK);
            g2.fillRect(x, 14, stalkW, floorY - 30);

            g2.setColor(BAMBOO_JOINT);
            int nodeSpacing = 52 + (i % 3) * 14;
            for (int y = 14 + nodeSpacing; y < floorY - 22; y += nodeSpacing) {
                g2.fillRect(x - 1, y, stalkW + 2, 3);
            }
        }
    }

    private enum ButtonStyle { CRIMSON, GOLD }

    private JButton createStyledButton(String text, ButtonStyle style) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Color base = (style == ButtonStyle.CRIMSON) ? CRIMSON_BTN : GOLD_FILL;
                if (!isEnabled()) {
                    base = DISABLED_BTN;
                } else if (getModel().isPressed()) {
                    base = base.darker();
                } else if (getModel().isRollover()) {
                    base = base.brighter();
                }

                int w = getWidth();
                int h = getHeight();
                g2.setColor(base);
                g2.fill(new RoundRectangle2D.Double(2, 2, w - 4, h - 4, 12, 12));

                g2.setColor(INK_COLOR);
                g2.setStroke(new BasicStroke(2.2f));
                g2.draw(new RoundRectangle2D.Double(2, 2, w - 4, h - 4, 12, 12));

                Color fg = (!isEnabled() || style == ButtonStyle.GOLD) ? INK_COLOR : Color.WHITE;
                g2.setColor(fg);

                String label = getText();
                FontMetrics fm = g2.getFontMetrics(ThemeManager.headingFont(18));
                for (int size = 18; size >= 14; size--) {
                    g2.setFont(ThemeManager.headingFont(size));
                    fm = g2.getFontMetrics();
                    if (fm.stringWidth(label) <= w - 20) {
                        break;
                    }
                }
                int tx = (w - fm.stringWidth(label)) / 2;
                int ty = (h + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(label, tx, ty);
                g2.dispose();
            }
        };
        button.setFont(ThemeManager.headingFont(18));
        button.setPreferredSize(new Dimension(190, 50));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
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

    /** Hanging parchment scroll header with vertical wooden end-rollers matching BattlePanel. */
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

            int w = getWidth();
            int h = getHeight();
            int rodW = 18;
            int bodyX = rodW / 2 + 12;
            int bodyW = w - (rodW + 24);
            int bodyY = 10;
            int bodyH = h - 20;

            g2.setColor(new Color(30, 20, 12, 55));
            g2.fillRect(bodyX + 3, bodyY + 4, bodyW, bodyH);

            g2.setPaint(new GradientPaint(0, bodyY, SCROLL_LIGHT, 0, bodyY + bodyH, SCROLL_DARK));
            g2.fillRect(bodyX, bodyY, bodyW, bodyH);
            g2.setColor(INK_COLOR);
            g2.setStroke(new BasicStroke(2.2f));
            g2.drawRect(bodyX, bodyY, bodyW, bodyH);

            drawRoller(g2, 8, 4, rodW, h - 8);
            drawRoller(g2, w - rodW - 8, 4, rodW, h - 8);

            g2.setFont(ThemeManager.headingFont(48));
            FontMetrics titleFm = g2.getFontMetrics();
            int tw = titleFm.stringWidth(title);
            int tx = (w - tw) / 2;
            int ty = bodyY + 60;

            g2.setColor(INK_COLOR);
            g2.drawString(title, tx - 2, ty);
            g2.drawString(title, tx + 2, ty);
            g2.drawString(title, tx, ty - 2);
            g2.drawString(title, tx, ty + 2);

            g2.setColor(isVictory ? STAR_GOLD : CRIMSON_BTN);
            g2.drawString(title, tx, ty);

            int starSize = 22;
            int starGap = 54;
            int startX = w / 2 - starGap;
            int starY = bodyY + 98;
            for (int i = 0; i < 3; i++) {
                drawStar(g2, startX + i * starGap, starY, starSize, i < stars);
            }

            g2.setFont(ThemeManager.boldBodyFont(18));
            g2.setColor(INK_COLOR);
            int sw = g2.getFontMetrics().stringWidth(subtitle);
            g2.drawString(subtitle, (w - sw) / 2, bodyY + bodyH - 18);

            g2.dispose();
        }

        private void drawRoller(Graphics2D g2, int x, int y, int width, int height) {
            g2.setPaint(new GradientPaint(x, y, WOOD_LIGHT, x + width, y, WOOD_DARK));
            g2.fill(new RoundRectangle2D.Double(x, y, width, height, 8, 8));
            g2.setColor(INK_COLOR);
            g2.setStroke(new BasicStroke(2.0f));
            g2.draw(new RoundRectangle2D.Double(x, y, width, height, 8, 8));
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
            g2.setColor(filled ? STAR_GOLD : SCROLL_DARK);
            g2.fillPolygon(poly);
            g2.setColor(INK_COLOR);
            g2.setStroke(new BasicStroke(2f));
            g2.drawPolygon(poly);
        }
    }

    /** Timber-framed parchment metric plaque matching the dojo UI style. */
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

            int w = getWidth();
            int h = getHeight();

            g2.setPaint(new GradientPaint(0, 8, WOOD_LIGHT, 0, h - 8, WOOD_DARK));
            g2.fill(new RoundRectangle2D.Double(8, 10, w - 16, h - 20, 8, 8));
            g2.setColor(INK_COLOR);
            g2.setStroke(new BasicStroke(2.2f));
            g2.draw(new RoundRectangle2D.Double(8, 10, w - 16, h - 20, 8, 8));

            drawTimberRod(g2, 2, 4, w - 4, 12);
            drawTimberRod(g2, 2, h - 16, w - 4, 12);

            int px = 22;
            int py = 22;
            int pw = w - 44;
            int ph = h - 44;
            g2.setPaint(new GradientPaint(0, py, SCROLL_LIGHT, 0, py + ph, SCROLL_DARK));
            g2.fillRect(px, py, pw, ph);
            g2.setColor(INK_COLOR);
            g2.setStroke(new BasicStroke(1.8f));
            g2.drawRect(px, py, pw, ph);

            int iconCx = w / 2;
            int iconCy = py + Math.max(30, ph / 4);
            drawMetricIcon(g2, iconCx, iconCy);

            g2.setColor(INK_COLOR);
            FontMetrics labelFm = g2.getFontMetrics(ThemeManager.boldBodyFont(17));
            for (int size = 17; size >= 13; size--) {
                g2.setFont(ThemeManager.boldBodyFont(size));
                labelFm = g2.getFontMetrics();
                if (labelFm.stringWidth(label) <= pw - 16) {
                    break;
                }
            }
            g2.drawString(label, (w - labelFm.stringWidth(label)) / 2, iconCy + 38);

            FontMetrics valFm = g2.getFontMetrics(ThemeManager.headingFont(32));
            for (int size = 32; size >= 20; size--) {
                g2.setFont(ThemeManager.headingFont(size));
                valFm = g2.getFontMetrics();
                if (valFm.stringWidth(value) <= pw - 16) {
                    break;
                }
            }
            g2.drawString(value, (w - valFm.stringWidth(value)) / 2, iconCy + 78);

            g2.dispose();
        }

        private void drawTimberRod(Graphics2D g2, int x, int y, int width, int height) {
            g2.setPaint(new GradientPaint(x, y, WOOD_LIGHT, x, y + height, WOOD_DARK));
            g2.fill(new RoundRectangle2D.Double(x, y, width, height, 6, 6));
            g2.setColor(INK_COLOR);
            g2.setStroke(new BasicStroke(2.0f));
            g2.draw(new RoundRectangle2D.Double(x, y, width, height, 6, 6));
        }

        private void drawMetricIcon(Graphics2D g2, int cx, int cy) {
            g2.setStroke(new BasicStroke(2.0f));
            if (type == MetricType.ACCURACY) {
                g2.setColor(CRIMSON_BTN);
                g2.fillOval(cx - 17, cy - 17, 34, 34);
                g2.setColor(INK_COLOR);
                g2.drawOval(cx - 17, cy - 17, 34, 34);

                g2.setColor(SCROLL_LIGHT);
                g2.fillOval(cx - 10, cy - 10, 20, 20);
                g2.setColor(CRIMSON_BTN);
                g2.fillOval(cx - 4, cy - 4, 8, 8);

                g2.setColor(INK_COLOR);
                g2.drawLine(cx + 2, cy - 2, cx + 17, cy - 17);
            } else if (type == MetricType.AVERAGE_TIME) {
                g2.setColor(SCROLL_LIGHT);
                g2.fillOval(cx - 17, cy - 17, 34, 34);
                g2.setColor(INK_COLOR);
                g2.drawOval(cx - 17, cy - 17, 34, 34);
                g2.drawLine(cx, cy, cx, cy - 10);
                g2.drawLine(cx, cy, cx + 8, cy + 4);
            } else {
                Path2D flame = new Path2D.Double();
                flame.moveTo(cx, cy - 19);
                flame.curveTo(cx + 15, cy - 5, cx + 17, cy + 13, cx, cy + 17);
                flame.curveTo(cx - 17, cy + 13, cx - 15, cy - 5, cx, cy - 19);
                g2.setColor(new Color(224, 90, 54));
                g2.fill(flame);
                g2.setColor(INK_COLOR);
                g2.draw(flame);

                Polygon star = new Polygon();
                for (int i = 0; i < 10; i++) {
                    double angle = Math.toRadians(-90 + i * 36);
                    int r = (i % 2 == 0) ? 8 : 4;
                    star.addPoint(cx + (int) Math.round(r * Math.cos(angle)),
                            (cy + 3) + (int) Math.round(r * Math.sin(angle)));
                }
                g2.setColor(STAR_GOLD);
                g2.fillPolygon(star);
                g2.setColor(INK_COLOR);
                g2.drawPolygon(star);
            }
        }
    }
}