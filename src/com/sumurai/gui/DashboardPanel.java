// OWNER: Franchesca Denise B. Manila
package com.sumurai.gui;

import com.sumurai.model.BattleStats;
import com.sumurai.model.UserProfile;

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
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class DashboardPanel extends JPanel {

    // ===== PALETTE =====
    private static final Color NAVY = new Color(27, 42, 65);
    private static final Color NAVY_DARK = new Color(18, 29, 46);
    private static final Color RED = new Color(145, 35, 35);
    private static final Color RED_HOVER = new Color(168, 44, 44);
    private static final Color GOLD = new Color(212, 168, 79);
    private static final Color CREAM = new Color(249, 240, 222);
    private static final Color PARCHMENT = new Color(244, 231, 206);
    private static final Color TAB = new Color(224, 193, 134);
    private static final Color TAB_HOVER = new Color(234, 205, 148);
    private static final Color DARK = new Color(48, 36, 26);
    private static final Color CARD_FILL = new Color(251, 245, 233, 244);
    private static final Color SLOT_FILL = new Color(252, 248, 239);

    public DashboardPanel(UserProfile profile, Runnable onBack) {
        setLayout(new GridBagLayout());
        setOpaque(true);

        BattleStats stats = profile != null ? safeGetStats(profile) : null;

        String username = safeString(profile, Arrays.asList("getUsername", "getName"), "Warrior");
        int level = Math.max(1, safeInt(profile, Arrays.asList("getLevel", "getCurrentLevel"), 1));
        int exp = Math.max(0, safeInt(profile, Arrays.asList("getExperience", "getExp", "getXp"), 0));
        int nextExp = Math.max(exp + 1, safeInt(profile,
                Arrays.asList("getNextLevelExperience", "getExpToNextLevel", "getRequiredExp"), level * 100));

        int battles = Math.max(0, safeInt(stats, Arrays.asList("getBattlesPlayed", "getTotalBattles"), 0));
        int wins = Math.max(0, safeInt(stats, Arrays.asList("getWins", "getBattlesWon"), 0));
        int losses = Math.max(0, safeInt(stats, Arrays.asList("getLosses", "getBattlesLost"), 0));
        int correct = Math.max(0, safeInt(stats, Arrays.asList("getCorrectAnswers", "getTotalCorrect"), 0));
        int totalAnswered = Math.max(0, safeInt(stats, Arrays.asList("getTotalQuestions", "getAnsweredQuestions"), 0));
        int streak = Math.max(0, safeInt(stats, Arrays.asList("getLongestStreak", "getBestStreak"), 0));

        double accuracy = totalAnswered > 0
                ? (correct * 100.0) / totalAnswered
                : (battles > 0 ? Math.min(100.0, (wins * 100.0) / battles) : 0.0);

        GridBagConstraints root = new GridBagConstraints();
        root.gridx = 0;
        root.fill = GridBagConstraints.HORIZONTAL;
        root.weightx = 1.0;

        // 1. Header + Warrior Banner Strip
        root.gridy = 0;
        root.insets = new Insets(6, 28, 4, 28);
        add(createLogoHeader(), root);

        root.gridy = 1;
        root.insets = new Insets(0, 28, 12, 28);
        add(createWarriorBanner(username, level, exp, nextExp), root);

        // 2. Three-Column Triptych
        JPanel triptych = new JPanel(new GridLayout(1, 3, 14, 0));
        triptych.setOpaque(false);
        triptych.add(createCombatScroll(battles, wins, losses));
        triptych.add(createPrecisionScroll(correct, accuracy, streak));
        triptych.add(createRankScroll(level, exp, nextExp));

        root.gridy = 2;
        root.insets = new Insets(0, 28, 12, 28);
        add(triptych, root);

        // 3. Lower Progress Strip
        root.gridy = 3;
        root.insets = new Insets(0, 28, 12, 28);
        add(createProgressStrip(exp, nextExp, accuracy), root);

        // 4. Bottom Action Bar
        root.gridy = 4;
        root.anchor = GridBagConstraints.EAST;
        root.fill = GridBagConstraints.NONE;
        root.insets = new Insets(0, 28, 14, 28);
        JButton backButton = createStyledButton("BACK TO HOME", true);
        backButton.setPreferredSize(new Dimension(200, 42));
        backButton.addActionListener(event -> {
            if (onBack != null) {
                onBack.run();
            }
        });
        add(backButton, root);
    }

    // ===== BACKGROUND SCENERY =====
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        g2.setPaint(new GradientPaint(0, 0, CREAM, 0, h, PARCHMENT));
        g2.fillRect(0, 0, w, h);

        // Mt. Fuji silhouette on right
        g2.setColor(new Color(185, 173, 152, 110));
        g2.fill(new Polygon(
                new int[]{(int) (w * 0.62), (int) (w * 0.85), (int) (w * 0.90), (int) (w * 1.05)},
                new int[]{(int) (h * 0.58), (int) (h * 0.22), (int) (h * 0.22), (int) (h * 0.58)},
                4
        ));

        g2.setColor(new Color(252, 248, 240, 180));
        g2.fill(new Polygon(
                new int[]{(int) (w * 0.78), (int) (w * 0.85), (int) (w * 0.90), (int) (w * 0.94),
                          (int) (w * 0.89), (int) (w * 0.87), (int) (w * 0.83)},
                new int[]{(int) (h * 0.33), (int) (h * 0.22), (int) (h * 0.22), (int) (h * 0.33),
                          (int) (h * 0.30), (int) (h * 0.34), (int) (h * 0.30)},
                7
        ));

        // Traditional clouds
        g2.setColor(new Color(186, 169, 138, 95));
        g2.fillRoundRect((int) (w * 0.22), (int) (h * 0.08), 160, 18, 18, 18);
        g2.fillRoundRect((int) (w * 0.25), (int) (h * 0.11), 110, 14, 14, 14);
        g2.fillRoundRect((int) (w * 0.67), (int) (h * 0.12), 140, 18, 18, 18);

        // Seigaiha wave hills, pagoda, and cherry blossoms
        drawWaveHill(g2, -40, (int) (h * 0.78), 340, 260);
        drawWaveHill(g2, w - 300, (int) (h * 0.72), 360, 300);
        drawPagoda(g2, 32, (int) (h * 0.56));
        drawSakuraBranch(g2, 0, 25, true);
        drawSakuraBranch(g2, w, 25, false);

        g2.dispose();
    }

    private void drawWaveHill(Graphics2D g2, int x, int y, int width, int height) {
        g2.setColor(new Color(78, 72, 68, 210));
        g2.fillOval(x, y, width, height);

        g2.setColor(new Color(195, 182, 158, 130));
        g2.setStroke(new BasicStroke(1.3f));
        for (int row = y + 20; row < y + height; row += 22) {
            for (int col = x + 10; col < x + width - 20; col += 34) {
                int offset = ((row / 22) % 2 == 0) ? 0 : 17;
                g2.drawArc(col + offset, row, 32, 32, 0, 180);
                g2.drawArc(col + offset + 5, row + 5, 22, 22, 0, 180);
            }
        }
    }

    private void drawPagoda(Graphics2D g2, int x, int y) {
        g2.setColor(new Color(88, 75, 68, 210));
        g2.fillRect(x + 28, y - 22, 4, 24);
        for (int i = 0; i < 4; i++) {
            int tierY = y + (i * 34);
            int spread = i * 4;
            g2.fill(new Polygon(
                    new int[]{x + 12 - spread, x + 30, x + 48 + spread},
                    new int[]{tierY + 12, tierY, tierY + 12},
                    3
            ));
            g2.fillRect(x + 18 - (spread / 2), tierY + 12, 24 + spread, 22);
        }
    }

    private void drawSakuraBranch(Graphics2D g2, int startX, int startY, boolean leftToRight) {
        int dir = leftToRight ? 1 : -1;
        g2.setColor(new Color(95, 62, 52));
        g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(startX, startY, startX + (dir * 165), startY + 55);
        g2.setStroke(new BasicStroke(2.5f));
        g2.drawLine(startX + (dir * 75), startY + 25, startX + (dir * 125), startY + 5);
        g2.drawLine(startX + (dir * 110), startY + 38, startX + (dir * 150), startY + 75);

        int[][] blossoms = {
                {35, 18}, {72, 8}, {95, 32}, {132, 12}, {158, 52}, {122, 65}, {55, 42}
        };
        for (int[] b : blossoms) {
            drawBlossom(g2, startX + (dir * b[0]), startY + b[1]);
        }
    }

    private void drawBlossom(Graphics2D g2, int cx, int cy) {
        g2.setColor(new Color(224, 130, 138, 220));
        for (int i = 0; i < 5; i++) {
            double angle = Math.toRadians(i * 72);
            int px = (int) (cx + Math.cos(angle) * 7);
            int py = (int) (cy + Math.sin(angle) * 7);
            g2.fillOval(px - 5, py - 5, 10, 10);
        }
        g2.setColor(new Color(150, 45, 55));
        g2.fillOval(cx - 3, cy - 3, 6, 6);
    }

    // ===== SUMURAI TITLE + KATANA HEADER =====
    private JPanel createLogoHeader() {
        JPanel header = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int cx = w / 2;

                g2.setColor(new Color(186, 168, 138, 120));
                g2.fillRect(cx - 58, 10, 116, 8);
                g2.fillRect(cx - 48, 24, 96, 6);
                g2.fillRect(cx - 38, 14, 10, 72);
                g2.fillRect(cx + 28, 14, 10, 72);

                Font titleFont = new Font("Serif", Font.BOLD | Font.ITALIC, 52);
                g2.setFont(titleFont);
                String title = "SUMURAI";
                int tx = cx - (g2.getFontMetrics().stringWidth(title) / 2);

                g2.setColor(CREAM);
                g2.drawString(title, tx + 3, 58);
                g2.setColor(RED);
                g2.drawString(title, tx, 55);

                int bladeStart = cx - 125;
                int bladeEnd = cx + 65;
                int swordY = 66;

                Path2D blade = new Path2D.Double();
                blade.moveTo(bladeStart, swordY);
                blade.quadTo(cx - 30, swordY + 7, bladeEnd, swordY + 2);
                blade.lineTo(bladeEnd, swordY + 8);
                blade.quadTo(cx - 30, swordY + 13, bladeStart + 10, swordY + 4);
                blade.closePath();
                g2.setColor(new Color(225, 228, 232));
                g2.fill(blade);
                g2.setColor(NAVY_DARK);
                g2.setStroke(new BasicStroke(1.8f));
                g2.draw(blade);

                g2.setColor(GOLD);
                g2.fillRoundRect(bladeEnd, swordY - 5, 7, 20, 4, 4);
                g2.setColor(NAVY_DARK);
                g2.drawRoundRect(bladeEnd, swordY - 5, 7, 20, 4, 4);

                g2.setColor(NAVY_DARK);
                g2.fillRoundRect(bladeEnd + 7, swordY - 1, 88, 12, 5, 5);
                g2.setColor(GOLD);
                for (int dx = bladeEnd + 15; dx < bladeEnd + 82; dx += 11) {
                    g2.fillPolygon(
                            new int[]{dx, dx + 4, dx + 8, dx + 4},
                            new int[]{swordY + 5, swordY + 2, swordY + 5, swordY + 8},
                            4
                    );
                }

                g2.dispose();
            }
        };
        header.setOpaque(false);
        header.setPreferredSize(new Dimension(460, 84));
        return header;
    }

    // ===== WARRIOR BANNER RIBBON =====
    private JPanel createWarriorBanner(String username, int level, int exp, int nextExp) {
        JPanel bar = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                g2.setColor(NAVY);
                g2.fillRoundRect(2, 2, w - 4, h - 4, 14, 14);

                g2.setColor(GOLD);
                g2.setStroke(new BasicStroke(2.2f));
                g2.drawRoundRect(2, 2, w - 4, h - 4, 14, 14);

                g2.dispose();
            }
        };
        bar.setOpaque(false);
        bar.setPreferredSize(new Dimension(780, 46));

        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 0;
        c.insets = new Insets(0, 18, 0, 18);

        JLabel playerLbl = new JLabel("DASHBOARD  |  " + username);
        playerLbl.setFont(new Font("Serif", Font.BOLD, 18));
        playerLbl.setForeground(Color.WHITE);
        c.gridx = 0;
        c.weightx = 1.0;
        c.anchor = GridBagConstraints.WEST;
        bar.add(playerLbl, c);

        JLabel lvlLbl = new JLabel("Level " + level);
        lvlLbl.setFont(new Font("Serif", Font.BOLD, 17));
        lvlLbl.setForeground(GOLD);
        c.gridx = 1;
        c.weightx = 0.0;
        c.anchor = GridBagConstraints.EAST;
        bar.add(lvlLbl, c);

        JLabel expLbl = new JLabel("EXP: " + exp + " / " + nextExp);
        expLbl.setFont(new Font("Serif", Font.BOLD, 16));
        expLbl.setForeground(CREAM);
        c.gridx = 2;
        bar.add(expLbl, c);

        return bar;
    }

    // ===== COLUMN 1: COMBAT RECORD =====
    private JPanel createCombatScroll(int battles, int wins, int losses) {
        JPanel col = createFramedColumn("COMBAT RECORD");

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1.0;
        c.insets = new Insets(0, 0, 8, 0);
        col.add(createMetricRow("Battles Fought", String.valueOf(battles), NAVY), c);

        c.gridy = 2;
        col.add(createMetricRow("Wins", String.valueOf(wins), RED), c);

        c.gridy = 3;
        c.insets = new Insets(0, 0, 0, 0);
        col.add(createMetricRow("Losses", String.valueOf(losses), DARK), c);

        return col;
    }

    // ===== COLUMN 2: ACCURACY & STREAK =====
    private JPanel createPrecisionScroll(int correct, double accuracy, int streak) {
        JPanel col = createFramedColumn("DOJO PRECISION");

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1.0;
        c.insets = new Insets(0, 0, 8, 0);
        col.add(createMetricRow("Correct Answers", String.valueOf(correct), NAVY), c);

        c.gridy = 2;
        col.add(createMetricRow("Accuracy", String.format("%.1f%%", accuracy), RED), c);

        c.gridy = 3;
        c.insets = new Insets(0, 0, 0, 0);
        col.add(createMetricRow("Longest Streak", String.valueOf(streak), DARK), c);

        return col;
    }

    // ===== COLUMN 3: RANK & EXPERIENCE =====
    private JPanel createRankScroll(int level, int exp, int nextExp) {
        JPanel col = createFramedColumn("WARRIOR RANK");

        String rankTitle = level >= 10 ? "Grand Shogun"
                : level >= 6 ? "Blade Master"
                : level >= 3 ? " Ronin Disciple".trim()
                : "Novice Swordsman";

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1.0;
        c.insets = new Insets(0, 0, 8, 0);
        col.add(createMetricRow("Current Rank", rankTitle, RED), c);

        c.gridy = 2;
        col.add(createMetricRow("Level", String.valueOf(level), NAVY), c);

        c.gridy = 3;
        c.insets = new Insets(0, 0, 0, 0);
        col.add(createMetricRow("Experience", exp + " XP", DARK), c);

        return col;
    }

    private JPanel createFramedColumn(String heading) {
        JPanel panel = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int x = 3;
                int y = 3;
                int w = getWidth() - 6;
                int h = getHeight() - 6;

                g2.setColor(CARD_FILL);
                g2.fillRoundRect(x, y, w, h, 14, 14);

                g2.setClip(new RoundRectangle2D.Double(x + 5, y + 5, w - 10, h - 10, 10, 10));
                g2.setColor(new Color(218, 198, 162, 65));
                g2.setStroke(new BasicStroke(1.2f));
                for (int row = y; row < y + h + 24; row += 24) {
                    for (int col = x; col < x + w + 24; col += 36) {
                        int shift = ((row / 24) % 2 == 0) ? 0 : 18;
                        g2.drawArc(col + shift, row, 34, 34, 0, 180);
                        g2.drawArc(col + shift + 6, row + 6, 22, 22, 0, 180);
                    }
                }
                g2.setClip(null);

                g2.setColor(NAVY);
                g2.setStroke(new BasicStroke(2.6f));
                g2.drawRoundRect(x, y, w, h, 12, 12);

                g2.setColor(GOLD);
                g2.setStroke(new BasicStroke(1.6f));
                g2.drawRoundRect(x + 5, y + 5, w - 10, h - 10, 8, 8);

                g2.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(250, 210));
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel title = new JLabel(heading, SwingConstants.CENTER);
        title.setFont(new Font("Serif", Font.BOLD, 17));
        title.setForeground(NAVY);

        GridBagConstraints hc = new GridBagConstraints();
        hc.gridx = 0;
        hc.gridy = 0;
        hc.fill = GridBagConstraints.HORIZONTAL;
        hc.insets = new Insets(0, 0, 10, 0);
        panel.add(title, hc);

        return panel;
    }

    private JPanel createMetricRow(String label, String value, Color valueColor) {
        JPanel row = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                g2.setColor(SLOT_FILL);
                g2.fillRoundRect(1, 1, w - 2, h - 2, 8, 8);

                g2.setColor(NAVY);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(1, 1, w - 3, h - 3, 8, 8);

                g2.dispose();
            }
        };
        row.setOpaque(false);
        row.setPreferredSize(new Dimension(210, 38));

        GridBagConstraints rc = new GridBagConstraints();
        rc.gridy = 0;
        rc.insets = new Insets(0, 12, 0, 12);

        JLabel left = new JLabel(label);
        left.setFont(new Font("Serif", Font.BOLD, 14));
        left.setForeground(DARK);
        rc.gridx = 0;
        rc.weightx = 1.0;
        rc.anchor = GridBagConstraints.WEST;
        row.add(left, rc);

        JLabel right = new JLabel(value);
        right.setFont(new Font("Serif", Font.BOLD, 16));
        right.setForeground(valueColor);
        rc.gridx = 1;
        rc.weightx = 0.0;
        rc.anchor = GridBagConstraints.EAST;
        row.add(right, rc);

        return row;
    }

    // ===== LOWER EXP & ACCURACY BAR STRIP =====
    private JPanel createProgressStrip(int exp, int nextExp, double accuracy) {
        JPanel strip = new JPanel(new GridLayout(1, 2, 16, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int x = 3;
                int y = 3;
                int w = getWidth() - 6;
                int h = getHeight() - 6;

                g2.setColor(CARD_FILL);
                g2.fillRoundRect(x, y, w, h, 12, 12);

                g2.setColor(NAVY);
                g2.setStroke(new BasicStroke(2.2f));
                g2.drawRoundRect(x, y, w, h, 12, 12);

                g2.setColor(GOLD);
                g2.setStroke(new BasicStroke(1.4f));
                g2.drawRoundRect(x + 4, y + 4, w - 8, h - 8, 8, 8);

                g2.dispose();
            }
        };
        strip.setOpaque(false);
        strip.setPreferredSize(new Dimension(780, 74));
        strip.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));

        double expPct = Math.max(0.0, Math.min(100.0, (exp * 100.0) / Math.max(1, nextExp)));
        double accPct = Math.max(0.0, Math.min(100.0, accuracy));

        strip.add(createMeterBox("Next Level Progress", expPct, String.format("%d / %d XP", exp, nextExp), GOLD));
        strip.add(createMeterBox("Answer Accuracy", accPct, String.format("%.1f%%", accPct), RED));
        return strip;
    }

    private JComponent createMeterBox(String title, double pct, String valueText, Color barColor) {
        JComponent box = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                g2.setFont(new Font("Serif", Font.BOLD, 14));
                g2.setColor(DARK);
                g2.drawString(title, 2, 14);

                g2.setColor(NAVY);
                String val = valueText;
                int vw = g2.getFontMetrics().stringWidth(val);
                g2.drawString(val, w - vw - 2, 14);

                int barY = 22;
                int barH = Math.max(14, h - barY - 4);
                g2.setColor(new Color(228, 212, 182));
                g2.fillRoundRect(1, barY, w - 2, barH, 8, 8);

                int fillW = (int) ((w - 6) * (Math.max(0.0, Math.min(100.0, pct)) / 100.0));
                if (fillW > 0) {
                    g2.setColor(barColor);
                    g2.fillRoundRect(3, barY + 2, fillW, barH - 4, 6, 6);
                }

                g2.setColor(NAVY);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(1, barY, w - 2, barH, 8, 8);

                g2.dispose();
            }
        };
        return box;
    }

    // ===== STYLED BUTTON =====
    private JButton createStyledButton(String text, boolean isPrimary) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();
                boolean hover = getModel().isRollover();

                Color bg = isPrimary
                        ? (hover ? RED_HOVER : RED)
                        : (hover ? TAB_HOVER : TAB);
                Color outerBorder = isPrimary ? new Color(95, 22, 22) : new Color(138, 106, 54);
                Color innerBorder = isPrimary ? GOLD : new Color(246, 232, 198);

                g2.setColor(bg);
                g2.fillRoundRect(1, 1, w - 2, h - 2, 10, 10);

                g2.setColor(outerBorder);
                g2.setStroke(new BasicStroke(2.2f));
                g2.drawRoundRect(1, 1, w - 3, h - 3, 10, 10);

                g2.setColor(innerBorder);
                g2.setStroke(new BasicStroke(1.4f));
                g2.drawRoundRect(4, 4, w - 9, h - 9, 7, 7);

                g2.dispose();
                super.paintComponent(g);
            }
        };

        button.setFont(new Font("Serif", Font.BOLD, 16));
        button.setForeground(isPrimary ? Color.WHITE : DARK);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setOpaque(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    // ===== SAFE MODEL READERS =====
    private BattleStats safeGetStats(UserProfile p) {
        Object res = invokeFirst(p, Collections.singletonList("getStats"));
        return (res instanceof BattleStats) ? (BattleStats) res : null;
    }

    private String safeString(Object target, List<String> methodNames, String fallback) {
        Object res = invokeFirst(target, methodNames);
        if (res != null) {
            String s = res.toString().trim();
            if (!s.isEmpty()) {
                return s;
            }
        }
        return fallback;
    }

    private int safeInt(Object target, List<String> methodNames, int fallback) {
        Object res = invokeFirst(target, methodNames);
        if (res instanceof Number) {
            return ((Number) res).intValue();
        }
        return fallback;
    }

    private Object invokeFirst(Object target, List<String> methodNames) {
        if (target == null) return null;
        for (String name : methodNames) {
            try {
                Method m = target.getClass().getMethod(name);
                m.setAccessible(true);
                return m.invoke(target);
            } catch (Exception ignored) {
                // Try next method candidate
            }
        }
        return null;
    }
}