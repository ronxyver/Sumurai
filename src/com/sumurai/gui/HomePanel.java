// OWNER: Franchesca Denise B. Manila
package com.sumurai.gui;

import com.sumurai.model.BattleStats;
import com.sumurai.model.UserProfile;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingConstants;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.util.Objects;
import java.util.function.IntConsumer;

/** Three-panel home screen containing journey navigation, stages, and profile widgets. */
public final class HomePanel extends JPanel {
    private static final Color SIDEBAR_BG = new Color(250, 244, 232);
    private static final Color SIDEBAR_DIVIDER = new Color(218, 200, 170);
    private static final Color PARCHMENT_TOP = new Color(248, 241, 227);
    private static final Color PARCHMENT_BOTTOM = new Color(239, 225, 198);
    private static final Color CARD_BG = new Color(252, 248, 239);
    private static final Color CARD_BORDER = new Color(214, 194, 160);
    private static final Color CRIMSON = new Color(162, 36, 36);
    private static final Color CRIMSON_DARK = new Color(108, 20, 20);
    private static final Color CRIMSON_HOVER = new Color(242, 224, 212);
    private static final Color GOLD = new Color(218, 165, 48);
    private static final Color INK = new Color(30, 26, 23);
    private static final Color MUTED_INK = new Color(98, 84, 70);
    private static final Color SCROLL_BODY = new Color(236, 218, 186);
    private static final Color SCROLL_ROLL = new Color(214, 184, 144);
    private static final Color SCROLL_BORDER = new Color(96, 66, 44);

    public HomePanel(UserProfile profile, Runnable onPlay, Runnable onDashboard,
                     Runnable onLeaderboard) {
        this(profile, level -> onPlay.run(), onPlay, onDashboard, onLeaderboard,
                () -> { });
    }

    public HomePanel(UserProfile profile, IntConsumer onLevelSelected, Runnable onPractice,
                     Runnable onDashboard, Runnable onLeaderboard, Runnable onHistory) {
        this(profile, onLevelSelected, onPractice, onDashboard, onLeaderboard, onHistory,
                () -> { });
    }

    public HomePanel(UserProfile profile, IntConsumer onLevelSelected, Runnable onPractice,
                     Runnable onDashboard, Runnable onLeaderboard, Runnable onHistory,
                     Runnable onExit) {
        Objects.requireNonNull(profile, "profile");
        Objects.requireNonNull(onLevelSelected, "onLevelSelected");
        Objects.requireNonNull(onPractice, "onPractice");
        Objects.requireNonNull(onDashboard, "onDashboard");
        Objects.requireNonNull(onLeaderboard, "onLeaderboard");
        Objects.requireNonNull(onHistory, "onHistory");
        Objects.requireNonNull(onExit, "onExit");

        setLayout(new BorderLayout(0, 0));
        setOpaque(true);

        add(createSidebar(onPractice, onDashboard, onLeaderboard, onHistory, onExit), BorderLayout.WEST);
        add(createJourney(profile, onLevelSelected), BorderLayout.CENTER);
        add(createWidgets(profile, onDashboard), BorderLayout.EAST);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        g2.setPaint(new GradientPaint(0, 0, PARCHMENT_TOP, w, h, PARCHMENT_BOTTOM));
        g2.fillRect(0, 0, w, h);

        // Subtle warm paper grain lines
        g2.setColor(new Color(180, 155, 120, 14));
        for (int y = 0; y < h; y += 6) {
            g2.drawLine(0, y, w, y);
        }

        // Soft crimson sun watermark behind the center-left header
        g2.setColor(new Color(176, 48, 38, 20));
        g2.fillOval((int) (w * 0.14), -70, 220, 220);

        g2.dispose();
    }

    // ===== LEFT RAIL =====
    private JPanel createSidebar(Runnable onPractice, Runnable onDashboard,
                                 Runnable onLeaderboard, Runnable onHistory,
                                 Runnable onExit) {
        JPanel sidebar = new JPanel(new BorderLayout(0, 14)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(SIDEBAR_BG);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(SIDEBAR_DIVIDER);
                g2.fillRect(getWidth() - 2, 0, 2, getHeight());
                g2.dispose();
            }
        };
        sidebar.setOpaque(false);
        sidebar.setPreferredSize(new Dimension(196, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(16, 14, 16, 16));

        JComponent brand = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Crimson sun behind the "AI" in SUMURAI
                g2.setColor(new Color(176, 42, 38, 210));
                g2.fillOval(114, 2, 42, 42);

                g2.setFont(new Font("SansSerif", Font.BOLD, 25));
                g2.setColor(INK);
                g2.drawString("SUMURAI", 4, 32);
                g2.dispose();
            }
        };
        brand.setPreferredSize(new Dimension(170, 46));
        sidebar.add(brand, BorderLayout.NORTH);

        JPanel buttons = new JPanel(new GridLayout(6, 1, 0, 8));
        buttons.setOpaque(false);

        String[] labels = {"Journey", "Practice", "History", "Leaderboard", "Profile", "Exit"};
        for (int index = 0; index < labels.length; index++) {
            final String label = labels[index];
            JButton button = createNavigationButton(label, index == 0, index);
            button.addActionListener(event -> {
                switch (label) {
                    case "Journey":
                        break;
                    case "Practice":
                        onPractice.run();
                        break;
                    case "History":
                        onHistory.run();
                        break;
                    case "Leaderboard":
                        onLeaderboard.run();
                        break;
                    case "Profile":
                        onDashboard.run();
                        break;
                    case "Exit":
                        onExit.run();
                        break;
                    default:
                        throw new AssertionError(label);
                }
            });
            buttons.add(button);
        }

        sidebar.add(buttons, BorderLayout.CENTER);
        return sidebar;
    }

    // ===== CENTER JOURNEY =====
    private JPanel createJourney(UserProfile profile, IntConsumer onLevelSelected) {
        JPanel journey = new JPanel(new BorderLayout(0, 14));
        journey.setOpaque(false);
        journey.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 14));

        journey.add(createChapterCard(profile), BorderLayout.NORTH);

        // Open parchment canvas (no boxed border) matching the inspo layout
        JPanel pathContainer = new JPanel(new BorderLayout(0, 6));
        pathContainer.setOpaque(false);

        JComponent sectionDivider = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();
                String title = "Introduction";

                g2.setFont(new Font("SansSerif", Font.BOLD, 16));
                FontMetrics fm = g2.getFontMetrics();
                int textW = fm.stringWidth(title);
                int centerX = w / 2;
                int textY = (h + fm.getAscent() - fm.getDescent()) / 2;

                g2.setColor(CARD_BORDER);
                g2.setStroke(new BasicStroke(1.2f));
                int lineY = h / 2;
                g2.drawLine(24, lineY, centerX - textW / 2 - 16, lineY);
                g2.drawLine(centerX + textW / 2 + 16, lineY, w - 24, lineY);

                g2.setColor(INK);
                g2.drawString(title, centerX - textW / 2, textY);
                g2.dispose();
            }
        };
        sectionDivider.setPreferredSize(new Dimension(0, 28));

        LevelPathPanel levelPath = new LevelPathPanel(profile, onLevelSelected);
        levelPath.setOpaque(false);

        pathContainer.add(sectionDivider, BorderLayout.NORTH);
        pathContainer.add(levelPath, BorderLayout.CENTER);
        journey.add(pathContainer, BorderLayout.CENTER);

        return journey;
    }

    private JPanel createChapterCard(UserProfile profile) {
        JPanel chapter = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD_BG);
                g2.fillRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 10, 10);
                g2.setColor(CARD_BORDER);
                g2.setStroke(new BasicStroke(1.4f));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 10, 10);
                g2.dispose();
            }
        };
        chapter.setOpaque(false);
        chapter.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.anchor = GridBagConstraints.WEST;
        c.weightx = 1.0;

        JLabel breadcrumb = new JLabel("DOJO \u203A Bushido, Chapter 1");
        breadcrumb.setForeground(MUTED_INK);
        breadcrumb.setFont(new Font("SansSerif", Font.BOLD, 12));
        chapter.add(breadcrumb, c);

        c.gridy = 1;
        c.insets = new Insets(3, 0, 2, 0);
        JLabel heading = new JLabel("INTRODUCTION");
        heading.setForeground(INK);
        heading.setFont(new Font("SansSerif", Font.BOLD, 20));
        chapter.add(heading, c);

        c.gridy = 2;
        c.insets = new Insets(2, 0, 0, 0);
        JLabel description = new JLabel(
                "Welcome, " + profile.getUsername() + ". Win each battle to unlock the next stage.");
        description.setForeground(MUTED_INK);
        description.setFont(new Font("SansSerif", Font.PLAIN, 13));
        chapter.add(description, c);

        return chapter;
    }

    // ===== RIGHT WIDGETS =====
    private JPanel createWidgets(UserProfile profile, Runnable onDashboard) {
        JPanel widgets = new JPanel(new GridBagLayout());
        widgets.setOpaque(false);
        widgets.setPreferredSize(new Dimension(264, 0));
        widgets.setBorder(BorderFactory.createEmptyBorder(16, 6, 16, 16));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1.0;
        c.insets = new Insets(0, 0, 12, 0);
        widgets.add(createLevelScrollCard(profile), c);

        c.gridy = 1;
        c.fill = GridBagConstraints.BOTH;
        c.weighty = 1.0;
        c.insets = new Insets(0, 0, 0, 0);
        widgets.add(createStatsWidget(profile.getStats(), onDashboard), c);

        return widgets;
    }

    private JPanel createLevelScrollCard(UserProfile profile) {
        JPanel card = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();
                int rollW = 10;

                // Warm aged-scroll body matching inspo
                g2.setColor(SCROLL_BODY);
                g2.fill(new RoundRectangle2D.Double(rollW / 2.0, 3, w - rollW, h - 6, 4, 4));

                // Left & right scroll wooden rollers
                g2.setColor(SCROLL_ROLL);
                g2.fillRoundRect(1, 1, rollW, h - 2, 6, 6);
                g2.fillRoundRect(w - rollW - 1, 1, rollW, h - 2, 6, 6);

                g2.setColor(SCROLL_BORDER);
                g2.setStroke(new BasicStroke(1.4f));
                g2.draw(new RoundRectangle2D.Double(rollW / 2.0, 3, w - rollW, h - 6, 4, 4));
                g2.drawRoundRect(1, 1, rollW, h - 2, 6, 6);
                g2.drawRoundRect(w - rollW - 1, 1, rollW, h - 2, 6, 6);

                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(11, 20, 13, 20));

        boolean isMax = profile.getLevel() >= UserProfile.MAX_PLAYER_LEVEL;
        long xpAtLevelStart = (long) (profile.getLevel() - 1) * 100L;
        long xpIntoLevel = Math.max(0, profile.getExperience() - xpAtLevelStart);
        int clampedXp = (int) Math.min(100, xpIntoLevel);

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1.0;

        JLabel levelLbl = new JLabel(isMax ? "Level 100 - MAX" : "Level " + profile.getLevel());
        levelLbl.setForeground(INK);
        levelLbl.setFont(new Font("SansSerif", Font.BOLD, 16));
        card.add(levelLbl, c);

        c.gridy = 1;
        c.insets = new Insets(2, 0, 8, 0);
        String subText = isMax
                ? profile.getUsername() + "   Max Level"
                : profile.getUsername() + "   " + (100 - clampedXp) + " XP to go";
        JLabel subLbl = new JLabel(subText);
        subLbl.setForeground(MUTED_INK);
        subLbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        card.add(subLbl, c);

        JProgressBar experience = new JProgressBar(0, 100) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();
                g2.setColor(new Color(220, 198, 164));
                g2.fillRoundRect(0, 0, w, h, 8, 8);

                double ratio = getMaximum() > 0 ? getValue() / (double) getMaximum() : 0.0;
                int fillW = (int) Math.round((w - 4) * Math.max(0.0, Math.min(1.0, ratio)));
                if (fillW > 0) {
                    g2.setColor(CRIMSON);
                    g2.fillRoundRect(2, 2, fillW, h - 4, 6, 6);
                }

                g2.setColor(SCROLL_BORDER);
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawRoundRect(0, 0, w - 1, h - 1, 8, 8);

                String txt = getString();
                if (txt != null) {
                    g2.setFont(new Font("SansSerif", Font.BOLD, 11));
                    g2.setColor(fillW > w / 2 ? Color.WHITE : INK);
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(txt, (w - fm.stringWidth(txt)) / 2, (h + fm.getAscent() - fm.getDescent()) / 2);
                }
                g2.dispose();
            }
        };
        experience.setOpaque(false);
        experience.setBorderPainted(false);
        experience.setValue(isMax ? 100 : clampedXp);
        experience.setString(isMax ? "MAX LEVEL" : clampedXp + " / 100 XP");
        experience.setStringPainted(true);
        experience.setPreferredSize(new Dimension(0, 20));

        c.gridy = 2;
        c.insets = new Insets(0, 0, 0, 0);
        card.add(experience, c);

        return card;
    }

    private JPanel createStatsWidget(BattleStats stats, Runnable onDashboard) {
        JPanel card = createWidgetCard("PROFILE STATS", "View", onDashboard);
        JPanel lines = new JPanel(new GridLayout(4, 1, 0, 8));
        lines.setOpaque(false);
        lines.add(createStatLine("Battles", Integer.toString(stats.getBattlesPlayed())));
        lines.add(createStatLine("Wins", Integer.toString(stats.getWins())));
        lines.add(createStatLine("Draws", Integer.toString(stats.getDraws())));
        lines.add(createStatLine("Correct answers", Integer.toString(stats.getCorrectAnswers())));
        card.add(lines, BorderLayout.CENTER);
        return card;
    }

    private JPanel createStatLine(String title, String value) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);

        JLabel left = new JLabel(title);
        left.setForeground(MUTED_INK);
        left.setFont(new Font("SansSerif", Font.BOLD, 13));

        JLabel right = new JLabel(value);
        right.setForeground(INK);
        right.setFont(new Font("SansSerif", Font.BOLD, 14));

        row.add(left, BorderLayout.WEST);
        row.add(right, BorderLayout.EAST);
        return row;
    }

    private JPanel createWidgetCard(String title, String actionLabel, Runnable onAction) {
        JPanel card = new JPanel(new BorderLayout(0, 12)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD_BG);
                g2.fillRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 10, 10);
                g2.setColor(CARD_BORDER);
                g2.setStroke(new BasicStroke(1.4f));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 10, 10);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);

        JLabel heading = new JLabel(title);
        heading.setForeground(INK);
        heading.setFont(new Font("SansSerif", Font.BOLD, 14));
        topRow.add(heading, BorderLayout.WEST);

        if (actionLabel != null && onAction != null) {
            JButton actionBtn = new JButton(actionLabel);
            actionBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
            actionBtn.setForeground(CRIMSON);
            actionBtn.setContentAreaFilled(false);
            actionBtn.setBorderPainted(false);
            actionBtn.setFocusPainted(false);
            actionBtn.setOpaque(false);
            actionBtn.setMargin(new Insets(0, 0, 0, 0));
            actionBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            actionBtn.addActionListener(e -> onAction.run());
            topRow.add(actionBtn, BorderLayout.EAST);
        }

        card.add(topRow, BorderLayout.NORTH);
        return card;
    }

    private JButton createNavigationButton(String text, boolean selected, int iconIndex) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();
                boolean hover = getModel().isRollover();
                boolean pressed = getModel().isPressed();

                if (selected) {
                    g2.setColor(pressed ? CRIMSON_DARK : CRIMSON);
                    g2.fillRoundRect(1, 1, w - 2, h - 2, 8, 8);
                    g2.setColor(CRIMSON_DARK);
                    g2.setStroke(new BasicStroke(1.4f));
                    g2.drawRoundRect(1, 1, w - 3, h - 3, 8, 8);
                } else if (pressed) {
                    g2.setColor(new Color(230, 206, 190));
                    g2.fillRoundRect(1, 1, w - 2, h - 2, 8, 8);
                } else if (hover) {
                    g2.setColor(CRIMSON_HOVER);
                    g2.fillRoundRect(1, 1, w - 2, h - 2, 8, 8);
                }

                drawNavIcon(g2, iconIndex, 18, h / 2, selected);

                g2.setFont(new Font("SansSerif", Font.BOLD, 14));
                g2.setColor(selected ? Color.WHITE : INK);
                FontMetrics fm = g2.getFontMetrics();
                int ty = (h + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(getText(), 38, ty);

                g2.dispose();
            }
        };
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setOpaque(false);
        button.setMargin(new Insets(8, 12, 8, 8));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void drawNavIcon(Graphics2D g2, int index, int cx, int cy, boolean selected) {
        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (index) {
            case 0: // Torii gate
                g2.setColor(selected ? new Color(255, 215, 130) : CRIMSON);
                g2.drawLine(cx - 8, cy - 6, cx + 8, cy - 6);
                g2.drawLine(cx - 6, cy - 2, cx + 6, cy - 2);
                g2.drawLine(cx - 4, cy - 6, cx - 4, cy + 7);
                g2.drawLine(cx + 4, cy - 6, cx + 4, cy + 7);
                break;
            case 1: // Crossed katanas
                g2.setColor(INK);
                g2.drawLine(cx - 6, cy - 6, cx + 6, cy + 6);
                g2.drawLine(cx + 6, cy - 6, cx - 6, cy + 6);
                g2.setColor(GOLD);
                g2.drawLine(cx - 4, cy + 2, cx - 2, cy + 4);
                g2.drawLine(cx + 4, cy + 2, cx + 2, cy + 4);
                break;
            case 2: // Scroll/ledger
                g2.setColor(SCROLL_ROLL);
                g2.fillRect(cx - 6, cy - 6, 12, 12);
                g2.setColor(INK);
                g2.drawRect(cx - 6, cy - 6, 12, 12);
                g2.drawLine(cx - 3, cy - 2, cx + 3, cy - 2);
                g2.drawLine(cx - 3, cy + 2, cx + 3, cy + 2);
                break;
            case 3: // Gold trophy
                g2.setColor(GOLD);
                g2.fillRoundRect(cx - 5, cy - 6, 10, 7, 3, 3);
                g2.fillRect(cx - 2, cy + 1, 4, 4);
                g2.fillRect(cx - 4, cy + 5, 8, 2);
                g2.setColor(INK);
                g2.drawRoundRect(cx - 5, cy - 6, 10, 7, 3, 3);
                break;
            default: // Samurai kabuto emblem
                g2.setColor(CRIMSON);
                g2.fillArc(cx - 6, cy - 6, 12, 12, 0, 180);
                g2.setColor(GOLD);
                g2.drawLine(cx - 4, cy - 5, cx, cy - 2);
                g2.drawLine(cx + 4, cy - 5, cx, cy - 2);
                g2.setColor(INK);
                g2.drawOval(cx - 5, cy - 2, 10, 8);
                break;
        }
    }
}