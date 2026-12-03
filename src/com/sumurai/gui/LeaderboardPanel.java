// OWNER: Franchesca Denise B. Manila
package com.sumurai.gui;

import com.sumurai.leaderboard.LeaderboardCategory;
import com.sumurai.leaderboard.LeaderboardEntry;
import com.sumurai.leaderboard.LeaderboardService;
import com.sumurai.model.UserProfile;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.lang.reflect.Method;
import java.util.*;
import java.util.List;

public final class LeaderboardPanel extends JPanel {

    // ===== PALETTE =====
    private static final Color PARCHMENT = new Color(246, 235, 213);
    private static final Color PARCHMENT_LIGHT = new Color(252, 246, 232);
    private static final Color ROW_ALT = new Color(238, 222, 192);
    private static final Color SCROLL_BORDER = new Color(72, 46, 32);
    private static final Color SCROLL_ROLL = new Color(214, 184, 146);
    private static final Color SCROLL_ROLL_DARK = new Color(156, 122, 86);
    private static final Color CRIMSON = new Color(156, 34, 34);
    private static final Color CRIMSON_ACTIVE = new Color(182, 42, 42);
    private static final Color CRIMSON_INACTIVE = new Color(128, 36, 36);
    private static final Color INK = new Color(26, 24, 22);
    private static final Color HIGHLIGHT_BORDER = new Color(168, 42, 36);

    private static final class PlayerRecord {
        final String username;
        final int level;
        final int stars;
        final double accuracy;
        final double averageTime;
        final boolean accuracyAvailable;
        final boolean timingAvailable;

        PlayerRecord(LeaderboardEntry entry) {
            this.username = entry.getUsername();
            this.level = entry.getLevel();
            this.stars = resolveStars(entry);
            this.accuracy = entry.getAccuracy();
            this.averageTime = entry.getAverageTime();
            this.accuracyAvailable = entry.hasAccuracyData();
            this.timingAvailable = entry.hasTimingData();
        }

        private static int resolveStars(LeaderboardEntry entry) {
            for (String methodName : Arrays.asList("getStars", "getTotalStars", "getStarCount")) {
                try {
                    Method m = entry.getClass().getMethod(methodName);
                    m.setAccessible(true);
                    Object val = m.invoke(entry);
                    if (val instanceof Number) {
                        return ((Number) val).intValue();
                    }
                } catch (Exception ignored) {
                    // Fallback to level-based estimate when no star getter exists
                }
            }
            return Math.max(0, entry.getLevel() * 2);
        }
    }

    private final LeaderboardService service;
    private final List<UserProfile> profiles;
    private final String currentUsername;
    private final Runnable onBack;

    private List<PlayerRecord> shownPlayers = new ArrayList<>();
    private int currentUserRank = -1;
    private int totalRankedPlayers = 0;

    private JTable leaderboardTable;
    private DefaultTableModel tableModel;
    private JLabel rankSummaryLabel;

    private JButton highestButton;
    private JButton accuracyButton;
    private JButton fastestButton;

    // ===== CONSTRUCTORS =====

    public LeaderboardPanel(List<UserProfile> profiles, Runnable onBack) {
        this(profiles, null, onBack);
    }

    public LeaderboardPanel(List<UserProfile> profiles, String currentUsername, Runnable onBack) {
        this.profiles = profiles != null ? profiles : Collections.emptyList();
        this.service = LeaderboardService.fromProfiles(this.profiles);
        this.currentUsername = currentUsername;
        this.onBack = Objects.requireNonNull(onBack, "onBack");

        setLayout(new BorderLayout());
        setOpaque(true);
        setBackground(PARCHMENT);

        add(createMainCanvas(), BorderLayout.CENTER);

        displayLeaderboard(LeaderboardCategory.HIGHEST_LEVEL);
    }

    // ===== MAIN SCENERY + SCROLL CONTAINER =====
    private JPanel createMainCanvas() {
        JPanel canvas = new JPanel(new BorderLayout(0, 8)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawBambooAndSakuraBackdrop((Graphics2D) g, getWidth(), getHeight());
            }
        };
        canvas.setOpaque(false);
        canvas.setBorder(BorderFactory.createEmptyBorder(14, 24, 14, 24));

        canvas.add(createScrollTitleAndTabs(), BorderLayout.NORTH);
        canvas.add(createParchmentScrollTable(), BorderLayout.CENTER);
        canvas.add(createBottomRankBar(), BorderLayout.SOUTH);

        return canvas;
    }

    private JPanel createScrollTitleAndTabs() {
        JPanel top = new JPanel(new GridBagLayout());
        top.setOpaque(false);

        JPanel banner = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawScrollBox((Graphics2D) g, getWidth(), getHeight(), 14);
            }
        };
        banner.setOpaque(false);
        banner.setPreferredSize(new Dimension(420, 56));

        JLabel titleLbl = new JLabel("Hall of Samurai", SwingConstants.CENTER);
        titleLbl.setFont(new Font("Serif", Font.BOLD, 30));
        titleLbl.setForeground(INK);
        banner.add(titleLbl);

        JPanel tabRow = new JPanel(new GridLayout(1, 3, 10, 0));
        tabRow.setOpaque(false);
        tabRow.setPreferredSize(new Dimension(470, 38));

        highestButton = createCategoryButton("Highest Level");
        accuracyButton = createCategoryButton("Best Accuracy");
        fastestButton = createCategoryButton("Fastest Average");

        highestButton.addActionListener(e -> displayLeaderboard(LeaderboardCategory.HIGHEST_LEVEL));
        accuracyButton.addActionListener(e -> displayLeaderboard(LeaderboardCategory.BEST_ACCURACY));
        fastestButton.addActionListener(e -> displayLeaderboard(LeaderboardCategory.FASTEST_AVERAGE));

        tabRow.add(highestButton);
        tabRow.add(accuracyButton);
        tabRow.add(fastestButton);

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.insets = new Insets(0, 0, 8, 0);
        top.add(banner, c);

        c.gridy = 1;
        c.insets = new Insets(0, 0, 2, 0);
        top.add(tabRow, c);

        return top;
    }

    private JButton createCategoryButton(String text) {
        JButton button = new JButton(text) {
            private boolean active = false;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();
                boolean hover = getModel().isRollover();

                Color fill = active
                        ? CRIMSON_ACTIVE
                        : (hover ? CRIMSON : CRIMSON_INACTIVE);

                g2.setColor(fill);
                g2.fillRoundRect(1, 1, w - 2, h - 2, 7, 7);

                g2.setColor(SCROLL_BORDER);
                g2.setStroke(new BasicStroke(1.6f));
                g2.drawRoundRect(1, 1, w - 3, h - 3, 7, 7);

                if (active) {
                    g2.setColor(new Color(248, 224, 165, 160));
                    g2.setStroke(new BasicStroke(1.1f));
                    g2.drawRoundRect(3, 3, w - 7, h - 7, 5, 5);
                }

                g2.setFont(new Font("SansSerif", Font.BOLD, 14));
                g2.setColor(Color.WHITE);
                FontMetrics fm = g2.getFontMetrics();
                int tx = (w - fm.stringWidth(getText())) / 2;
                int ty = (h + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(getText(), tx, ty);

                g2.dispose();
            }

            @Override
            public void setSelected(boolean b) {
                super.setSelected(b);
                this.active = b;
                repaint();
            }
        };

        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setOpaque(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void styleTab(JButton button, boolean selected) {
        button.setSelected(selected);
    }

    // ===== PARCHMENT SCROLL TABLE =====
    private JPanel createParchmentScrollTable() {
        JPanel scrollWrapper = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawScrollBox((Graphics2D) g, getWidth(), getHeight(), 16);
            }
        };
        scrollWrapper.setOpaque(false);
        scrollWrapper.setBorder(BorderFactory.createEmptyBorder(8, 22, 10, 22));

        String[] columns = {
                "Rank",
                "Player",
                "Level",
                "Stars",
                "Accuracy"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        leaderboardTable = new JTable(tableModel);
        leaderboardTable.setRowHeight(42);
        leaderboardTable.setBackground(PARCHMENT);
        leaderboardTable.setGridColor(new Color(208, 190, 158));
        leaderboardTable.setShowHorizontalLines(true);
        leaderboardTable.setShowVerticalLines(false);
        leaderboardTable.setRowSelectionAllowed(false);
        leaderboardTable.setIntercellSpacing(new Dimension(0, 1));

        JTableHeader header = leaderboardTable.getTableHeader();
        header.setBackground(PARCHMENT_LIGHT);
        header.setForeground(INK);
        header.setReorderingAllowed(false);
        header.setResizingAllowed(false);
        header.setFont(new Font("SansSerif", Font.BOLD, 17));
        header.setPreferredSize(new Dimension(0, 40));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, SCROLL_BORDER));

        RowRenderer renderer = new RowRenderer();
        for (int i = 0; i < leaderboardTable.getColumnCount(); i++) {
            leaderboardTable.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }

        leaderboardTable.getColumnModel().getColumn(0).setPreferredWidth(90);
        leaderboardTable.getColumnModel().getColumn(1).setPreferredWidth(240);
        leaderboardTable.getColumnModel().getColumn(2).setPreferredWidth(110);
        leaderboardTable.getColumnModel().getColumn(3).setPreferredWidth(110);
        leaderboardTable.getColumnModel().getColumn(4).setPreferredWidth(140);

        JScrollPane scrollPane = new JScrollPane(leaderboardTable);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.getViewport().setBackground(PARCHMENT);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        scrollWrapper.add(scrollPane, BorderLayout.CENTER);
        return scrollWrapper;
    }

    // ===== BOTTOM RANK BAR =====
    private JPanel createBottomRankBar() {
        JPanel bottom = new JPanel(new GridBagLayout());
        bottom.setOpaque(false);

        JPanel pill = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();
                g2.setColor(PARCHMENT_LIGHT);
                g2.fillRoundRect(1, 1, w - 2, h - 2, 8, 8);
                g2.setColor(SCROLL_BORDER);
                g2.setStroke(new BasicStroke(1.8f));
                g2.drawRoundRect(1, 1, w - 3, h - 3, 8, 8);
                g2.dispose();
            }
        };
        pill.setOpaque(false);
        pill.setPreferredSize(new Dimension(250, 34));

        rankSummaryLabel = new JLabel("Your rank: -", SwingConstants.CENTER);
        rankSummaryLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        rankSummaryLabel.setForeground(INK);
        pill.add(rankSummaryLabel);

        JButton backBtn = new JButton("Back") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();
                g2.setColor(getModel().isRollover() ? CRIMSON_ACTIVE : CRIMSON);
                g2.fillRoundRect(1, 1, w - 2, h - 2, 7, 7);
                g2.setColor(SCROLL_BORDER);
                g2.setStroke(new BasicStroke(1.6f));
                g2.drawRoundRect(1, 1, w - 3, h - 3, 7, 7);

                g2.setFont(new Font("SansSerif", Font.BOLD, 14));
                g2.setColor(Color.WHITE);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(), (w - fm.stringWidth(getText())) / 2,
                        (h + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        };
        backBtn.setPreferredSize(new Dimension(92, 34));
        backBtn.setContentAreaFilled(false);
        backBtn.setBorderPainted(false);
        backBtn.setFocusPainted(false);
        backBtn.setOpaque(false);
        backBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        backBtn.addActionListener(e -> onBack.run());

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.weightx = 1.0;
        c.anchor = GridBagConstraints.CENTER;
        bottom.add(pill, c);

        c.gridx = 1;
        c.weightx = 0.0;
        c.anchor = GridBagConstraints.EAST;
        c.insets = new Insets(0, 12, 0, 0);
        bottom.add(backBtn, c);

        return bottom;
    }

    // ===== DISPLAY & RANK SYNC =====
    private void displayLeaderboard(LeaderboardCategory category) {
        List<PlayerRecord> sortedPlayers = new ArrayList<>();
        for (LeaderboardEntry entry : service.getRanked(category)) {
            sortedPlayers.add(new PlayerRecord(entry));
        }

        tableModel.setRowCount(0);
        int limit = Math.min(8, sortedPlayers.size());
        shownPlayers = new ArrayList<>(sortedPlayers.subList(0, limit));

        for (int i = 0; i < limit; i++) {
            PlayerRecord player = shownPlayers.get(i);
            tableModel.addRow(new Object[]{
                    i + 1,
                    player.username,
                    player.level,
                    player.stars,
                    formatCategoryValue(category, player)
            });
        }

        styleTab(highestButton, category == LeaderboardCategory.HIGHEST_LEVEL);
        styleTab(accuracyButton, category == LeaderboardCategory.BEST_ACCURACY);
        styleTab(fastestButton, category == LeaderboardCategory.FASTEST_AVERAGE);

        updatePlayerRank(sortedPlayers);
        leaderboardTable.repaint();
    }

    private static String formatCategoryValue(LeaderboardCategory category, PlayerRecord player) {
        if (category == LeaderboardCategory.FASTEST_AVERAGE) {
            return player.timingAvailable
                    ? String.format(Locale.ROOT, "%.2f s", player.averageTime)
                    : accuracyText(player);
        }
        return accuracyText(player);
    }

    private static String accuracyText(PlayerRecord player) {
        return player.accuracyAvailable
                ? String.format(Locale.ROOT, "%.0f%%", player.accuracy)
                : "-";
    }

    private void updatePlayerRank(List<PlayerRecord> sortedPlayers) {
        totalRankedPlayers = sortedPlayers.size();
        currentUserRank = -1;

        if (currentUsername != null && !currentUsername.isBlank()) {
            for (int i = 0; i < sortedPlayers.size(); i++) {
                if (sortedPlayers.get(i).username != null
                        && sortedPlayers.get(i).username.equalsIgnoreCase(currentUsername)) {
                    currentUserRank = i + 1;
                    break;
                }
            }
        }

        if (currentUserRank > 0) {
            rankSummaryLabel.setText("Your rank: " + currentUserRank + " of " + totalRankedPlayers);
        } else {
            rankSummaryLabel.setText("Your rank: - of " + Math.max(totalRankedPlayers, 1));
        }
    }

    // ===== ROW RENDERER WITH RIBBON MEDALS & "YOU" TAG =====
    private final class RowRenderer extends DefaultTableCellRenderer {
        private boolean highlightRow = false;
        private boolean showYouBadge = false;

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {

            super.getTableCellRendererComponent(table, value, false, false, row, column);

            setIcon(null);
            setBorder(null);
            setHorizontalAlignment(SwingConstants.CENTER);
            setForeground(INK);
            setFont(new Font("SansSerif", Font.BOLD, 18));
            setOpaque(true);

            boolean isCurrentUser = currentUsername != null
                    && !currentUsername.isBlank()
                    && row < shownPlayers.size()
                    && shownPlayers.get(row).username != null
                    && shownPlayers.get(row).username.equalsIgnoreCase(currentUsername);

            highlightRow = isCurrentUser;
            showYouBadge = isCurrentUser && column == table.getColumnCount() - 1;

            setBackground(row % 2 == 0 ? PARCHMENT : ROW_ALT);

            if (column == 0 && value instanceof Integer) {
                int rank = (Integer) value;
                if (rank <= 3) {
                    setText("");
                    setIcon(new RibbonMedalIcon(rank));
                }
            }

            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (!highlightRow && !showYouBadge) {
                return;
            }

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            if (highlightRow) {
                g2.setColor(HIGHLIGHT_BORDER);
                g2.setStroke(new BasicStroke(2f));
                g2.drawLine(0, 1, w, 1);
                g2.drawLine(0, h - 2, w, h - 2);
            }

            if (showYouBadge) {
                String tag = "You";
                g2.setFont(new Font("SansSerif", Font.BOLD, 11));
                FontMetrics fm = g2.getFontMetrics();
                int bw = fm.stringWidth(tag) + 12;
                int bh = 18;
                int bx = w - bw - 12;
                int by = (h - bh) / 2;

                g2.setColor(CRIMSON);
                g2.fillRoundRect(bx, by, bw, bh, 4, 4);
                g2.setColor(Color.WHITE);
                g2.drawString(tag, bx + (bw - fm.stringWidth(tag)) / 2, by + (bh + fm.getAscent() - fm.getDescent()) / 2);
            }

            g2.dispose();
        }
    }

    // ===== RIBBON MEDAL ICON (RANKS 1-3) =====
    private static final class RibbonMedalIcon implements Icon {
        private static final int W = 30;
        private static final int H = 36;
        private final int rank;

        RibbonMedalIcon(int rank) {
            this.rank = rank;
        }

        @Override
        public int getIconWidth() {
            return W;
        }

        @Override
        public int getIconHeight() {
            return H;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int cx = x + W / 2;
            int cy = y + 12;
            int r = 10;

            g2.setColor(CRIMSON);
            g2.fillPolygon(new int[]{cx - 8, cx - 2, cx - 5}, new int[]{cy + 7, cy + 7, y + H - 2}, 3);
            g2.fillPolygon(new int[]{cx + 2, cx + 8, cx + 5}, new int[]{cy + 7, cy + 7, y + H - 2}, 3);
            g2.setColor(INK);
            g2.setStroke(new BasicStroke(1.3f));
            g2.drawPolygon(new int[]{cx - 8, cx - 2, cx - 5}, new int[]{cy + 7, cy + 7, y + H - 2}, 3);
            g2.drawPolygon(new int[]{cx + 2, cx + 8, cx + 5}, new int[]{cy + 7, cy + 7, y + H - 2}, 3);

            Color fill;
            if (rank == 1) {
                fill = new Color(240, 190, 50);
            } else if (rank == 2) {
                fill = new Color(205, 210, 220);
            } else {
                fill = new Color(205, 130, 70);
            }

            g2.setColor(fill);
            g2.fillOval(cx - r, cy - r, r * 2, r * 2);
            g2.setColor(INK);
            g2.setStroke(new BasicStroke(1.6f));
            g2.drawOval(cx - r, cy - r, r * 2, r * 2);

            g2.setFont(new Font("SansSerif", Font.BOLD, 12));
            FontMetrics fm = g2.getFontMetrics();
            String num = String.valueOf(rank);
            g2.drawString(num, cx - fm.stringWidth(num) / 2, cy + (fm.getAscent() - fm.getDescent()) / 2);

            g2.dispose();
        }
    }

    // ===== SCROLL CONTAINER & BAMBOO/SAKURA BACKDROP =====
    private void drawScrollBox(Graphics2D g2, int w, int h, int rollWidth) {
        Graphics2D g = (Graphics2D) g2.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int x = rollWidth / 2 + 2;
        int y = 3;
        int bw = w - rollWidth - 4;
        int bh = h - 6;

        if (bw <= 10 || bh <= 10) {
            g.dispose();
            return;
        }

        g.setPaint(new GradientPaint(0, y, PARCHMENT_LIGHT, 0, y + bh, PARCHMENT));
        g.fill(new RoundRectangle2D.Double(x, y, bw, bh, 4, 4));

        g.setColor(SCROLL_ROLL);
        g.fillRoundRect(2, y + 1, rollWidth, bh - 2, 7, 7);
        g.fillRoundRect(w - rollWidth - 2, y + 1, rollWidth, bh - 2, 7, 7);

        g.setColor(SCROLL_ROLL_DARK);
        g.setStroke(new BasicStroke(1.4f));
        g.drawRoundRect(2, y + 1, rollWidth, bh - 2, 7, 7);
        g.drawRoundRect(w - rollWidth - 2, y + 1, rollWidth, bh - 2, 7, 7);

        g.setColor(SCROLL_BORDER);
        g.setStroke(new BasicStroke(2f));
        g.draw(new RoundRectangle2D.Double(x, y, bw, bh, 4, 4));

        g.dispose();
    }

    private void drawBambooAndSakuraBackdrop(Graphics2D g2, int w, int h) {
        Graphics2D g = (Graphics2D) g2.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g.setPaint(new GradientPaint(0, 0, PARCHMENT_LIGHT, 0, h, new Color(228, 212, 182)));
        g.fillRect(0, 0, w, h);

        int[] stalkXs = {24, 52, 82, 114, 148, 182};
        for (int i = 0; i < stalkXs.length; i++) {
            int sx = stalkXs[i];
            int sw = (i % 2 == 0) ? 10 : 8;
            g.setColor(new Color(118, 142, 106, 95));
            g.fillRect(sx, 0, sw, h);

            g.setColor(new Color(84, 108, 74, 130));
            for (int ny = 48; ny < h; ny += 72) {
                g.drawLine(sx - 2, ny, sx + sw + 2, ny);
            }

            g.setColor(new Color(96, 124, 84, 135));
            g.fillOval(sx - 10, 26 + (i * 9) % 40, 22, 6);
            g.fillOval(sx + 6, 42 + (i * 13) % 40, 22, 6);
        }

        g.setColor(new Color(96, 64, 54, 165));
        g.setStroke(new BasicStroke(3.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(w, 18, w - 210, 62);
        g.drawLine(w - 95, 36, w - 160, 12);

        int[][] blossoms = {
                {35, 22}, {75, 42}, {115, 24}, {150, 52}, {185, 36}, {135, 68}, {60, 68}
        };
        for (int[] b : blossoms) {
            int bx = w - b[0];
            int by = b[1];
            g.setColor(new Color(235, 165, 174, 200));
            for (int p = 0; p < 5; p++) {
                double ang = Math.toRadians(p * 72);
                g.fillOval((int) (bx + Math.cos(ang) * 6) - 4, (int) (by + Math.sin(ang) * 6) - 4, 8, 8);
            }
            g.setColor(new Color(168, 78, 92, 200));
            g.fillOval(bx - 2, by - 2, 4, 4);
        }

        g.dispose();
    }
}