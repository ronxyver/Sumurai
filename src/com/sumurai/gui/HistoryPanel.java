// OWNER: Franchesca Denise B. Manila
package com.sumurai.gui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/** Recent battle history screen aligned to the Sumurai dojo scroll & tatami concept. */
public final class HistoryPanel extends JPanel {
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
    private static final Color ROW_ALT = new Color(242, 231, 208);
    private static final Color INK_COLOR = new Color(34, 24, 24);
    private static final Color GOLD_FILL = new Color(242, 201, 76);
    private static final Color VICTORY_TEXT = new Color(46, 125, 50);
    private static final Color DEFEAT_TEXT = new Color(168, 34, 42);
    private static final Color CRIMSON_BTN = new Color(168, 34, 42);

    public HistoryPanel(List<String> history, Runnable onBack) {
        Objects.requireNonNull(history, "history");
        Objects.requireNonNull(onBack, "onBack");

        setLayout(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(26, 56, 22, 56));

        HangingScrollBanner header = new HangingScrollBanner("Recent Battles");
        header.setPreferredSize(new Dimension(500, 84));

        JPanel headerWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        headerWrapper.setOpaque(false);
        headerWrapper.add(header);
        add(headerWrapper, BorderLayout.NORTH);

        String[] columns = {"Outcome", "Turns", "Completed"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (String record : history) {
            String[] fields = record.split(" \u2014 ", -1);
            if (fields.length == 3) {
                model.addRow(new Object[]{
                        fields[0],
                        fields[1].replace(" turns", ""),
                        fields[2]
                });
            }
        }

        WoodenScrollFrame contentFrame = new WoodenScrollFrame();
        contentFrame.setLayout(new BorderLayout());
        contentFrame.setBorder(BorderFactory.createEmptyBorder(22, 22, 22, 22));

        if (history.isEmpty()) {
            contentFrame.add(createEmptyState(), BorderLayout.CENTER);
        } else {
            JTable table = createStyledTable(model);
            JScrollPane scrollPane = new JScrollPane(table);
            scrollPane.setBorder(BorderFactory.createLineBorder(INK_COLOR, 2));
            scrollPane.getViewport().setBackground(SCROLL_LIGHT);
            scrollPane.setOpaque(false);
            contentFrame.add(scrollPane, BorderLayout.CENTER);
        }

        JPanel centerWrapper = new JPanel(new BorderLayout());
        centerWrapper.setOpaque(false);
        centerWrapper.setBorder(BorderFactory.createEmptyBorder(0, 32, 4, 32));
        centerWrapper.add(contentFrame, BorderLayout.CENTER);
        add(centerWrapper, BorderLayout.CENTER);

        JButton backButton = createStyledButton("Home");
        backButton.addActionListener(event -> onBack.run());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 4));
        actions.setOpaque(false);
        actions.add(backButton);
        add(actions, BorderLayout.SOUTH);
    }

    private JTable createStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(40);
        table.setFont(ThemeManager.bodyFont(16));
        table.setForeground(INK_COLOR);
        table.setBackground(SCROLL_LIGHT);
        table.setGridColor(new Color(204, 184, 150));
        table.setShowVerticalLines(false);
        table.setRowSelectionAllowed(false);
        table.setFocusable(false);

        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(0, 42));
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(
                        tbl, value, isSelected, hasFocus, row, column);
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setFont(ThemeManager.headingFont(17));
                label.setForeground(SCROLL_LIGHT);
                label.setBackground(WOOD_MID);
                label.setOpaque(true);
                label.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, INK_COLOR));
                return label;
            }
        });

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(
                        tbl, value, isSelected, hasFocus, row, column);
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setBackground(row % 2 == 0 ? SCROLL_LIGHT : ROW_ALT);
                label.setOpaque(true);

                String text = value == null ? "" : value.toString();
                if (column == 0) {
                    label.setFont(ThemeManager.boldBodyFont(16));
                    String upper = text.toUpperCase(Locale.ROOT);
                    if (upper.contains("WIN") || upper.contains("VICTORY")) {
                        label.setForeground(VICTORY_TEXT);
                    } else if (upper.contains("LOSS") || upper.contains("DEFEAT")) {
                        label.setForeground(DEFEAT_TEXT);
                    } else {
                        label.setForeground(INK_COLOR);
                    }
                } else {
                    label.setFont(ThemeManager.bodyFont(16));
                    label.setForeground(INK_COLOR);
                }
                return label;
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }

        return table;
    }

    private JPanel createEmptyState() {
        JPanel panel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, SCROLL_LIGHT, 0, getHeight(), SCROLL_DARK));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createLineBorder(INK_COLOR, 2));

        JLabel message = new JLabel("No completed battles yet.", SwingConstants.CENTER);
        message.setForeground(INK_COLOR);
        message.setFont(ThemeManager.headingFont(22));
        panel.add(message, BorderLayout.CENTER);
        return panel;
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

        g2.setPaint(new GradientPaint(0, beamH, DOJO_WALL_TOP, 0, floorY, DOJO_WALL_BOTTOM));
        g2.fillRect(0, 0, w, floorY);

        int sunR = Math.max(52, Math.min(76, w / 13));
        g2.setColor(SUN_DISC);
        g2.fillOval((int) (w * 0.22) - sunR, (int) (floorY * 0.44) - sunR, sunR * 2, sunR * 2);

        drawBambooBackdrop(g2, w, floorY);

        g2.setPaint(new GradientPaint(0, 0, WOOD_LIGHT, 0, beamH, WOOD_DARK));
        g2.fillRect(0, 0, w, beamH);
        g2.setColor(INK_COLOR);
        g2.setStroke(new BasicStroke(2.2f));
        g2.drawLine(0, beamH, w, beamH);

        g2.setPaint(new GradientPaint(0, floorY - deckH, WOOD_MID, 0, floorY, WOOD_DARK));
        g2.fillRect(0, floorY - deckH, w, deckH);
        g2.setColor(WOOD_LIGHT);
        g2.fillRect(0, floorY - deckH + 2, w, 3);
        g2.setColor(INK_COLOR);
        g2.drawLine(0, floorY - deckH, w, floorY - deckH);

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

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Color base = CRIMSON_BTN;
                if (getModel().isPressed()) {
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

                g2.setColor(Color.WHITE);
                g2.setFont(ThemeManager.headingFont(18));
                FontMetrics fm = g2.getFontMetrics();
                int tw = fm.stringWidth(getText());
                int tx = (w - tw) / 2;
                int ty = (h + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(getText(), tx, ty);
                g2.dispose();
            }
        };
        button.setFont(ThemeManager.headingFont(18));
        button.setPreferredSize(new Dimension(180, 48));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    /** Hanging parchment scroll header with vertical wooden end-rollers matching BattlePanel. */
    private static final class HangingScrollBanner extends JComponent {
        private final String title;

        HangingScrollBanner(String title) {
            this.title = title;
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
            int bodyY = 8;
            int bodyH = h - 16;

            g2.setColor(new Color(30, 20, 12, 55));
            g2.fillRect(bodyX + 3, bodyY + 4, bodyW, bodyH);

            g2.setPaint(new GradientPaint(0, bodyY, SCROLL_LIGHT, 0, bodyY + bodyH, SCROLL_DARK));
            g2.fillRect(bodyX, bodyY, bodyW, bodyH);
            g2.setColor(INK_COLOR);
            g2.setStroke(new BasicStroke(2.2f));
            g2.drawRect(bodyX, bodyY, bodyW, bodyH);

            drawRoller(g2, 8, 2, rodW, h - 4);
            drawRoller(g2, w - rodW - 8, 2, rodW, h - 4);

            g2.setFont(ThemeManager.headingFont(34));
            FontMetrics fm = g2.getFontMetrics();
            int tw = fm.stringWidth(title);
            int tx = (w - tw) / 2;
            int ty = bodyY + (bodyH + fm.getAscent() - fm.getDescent()) / 2;

            g2.setColor(INK_COLOR);
            g2.drawString(title, tx - 2, ty);
            g2.drawString(title, tx + 2, ty);
            g2.drawString(title, tx, ty - 2);
            g2.drawString(title, tx, ty + 2);

            g2.setColor(GOLD_FILL);
            g2.drawString(title, tx, ty);

            g2.dispose();
        }

        private void drawRoller(Graphics2D g2, int x, int y, int width, int height) {
            g2.setPaint(new GradientPaint(x, y, WOOD_LIGHT, x + width, y, WOOD_DARK));
            g2.fill(new RoundRectangle2D.Double(x, y, width, height, 8, 8));
            g2.setColor(INK_COLOR);
            g2.setStroke(new BasicStroke(2.0f));
            g2.draw(new RoundRectangle2D.Double(x, y, width, height, 8, 8));
        }
    }

    private static final class WoodenScrollFrame extends JPanel {
        WoodenScrollFrame() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            g2.setPaint(new GradientPaint(0, 10, WOOD_LIGHT, 0, h - 10, WOOD_DARK));
            g2.fill(new RoundRectangle2D.Double(8, 10, w - 16, h - 20, 8, 8));
            g2.setColor(INK_COLOR);
            g2.setStroke(new BasicStroke(2.2f));
            g2.draw(new RoundRectangle2D.Double(8, 10, w - 16, h - 20, 8, 8));

            drawTimberRod(g2, 2, 4, w - 4, 12);
            drawTimberRod(g2, 2, h - 16, w - 4, 12);

            g2.dispose();
        }

        private void drawTimberRod(Graphics2D g2, int x, int y, int width, int height) {
            g2.setPaint(new GradientPaint(x, y, WOOD_LIGHT, x, y + height, WOOD_DARK));
            g2.fill(new RoundRectangle2D.Double(x, y, width, height, 6, 6));
            g2.setColor(INK_COLOR);
            g2.setStroke(new BasicStroke(2.0f));
            g2.draw(new RoundRectangle2D.Double(x, y, width, height, 6, 6));
        }
    }
}