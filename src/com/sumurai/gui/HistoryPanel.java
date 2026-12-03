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
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;
import java.util.Objects;

public final class HistoryPanel extends JPanel {
    private static final Color PARCHMENT_BG = new Color(0xF6, 0xEA, 0xCF);
    private static final Color PARCHMENT_ALT = new Color(0xEB, 0xDC, 0xBC);
    private static final Color PARCHMENT_SHADOW = new Color(0xE0, 0xCE, 0xAA);
    private static final Color WOOD_PRIMARY = new Color(0x5A, 0x3A, 0x22);
    private static final Color WOOD_DARK = new Color(0x3B, 0x23, 0x13);
    private static final Color INK_COLOR = new Color(0x22, 0x1C, 0x18);
    private static final Color GOLD_FILL = new Color(0xDC, 0xB3, 0x42);
    private static final Color VICTORY_TEXT = new Color(0x2E, 0x7D, 0x32);
    private static final Color DEFEAT_TEXT = new Color(0xB3, 0x26, 0x24);
    private static final Color CRIMSON_BTN = new Color(0xB3, 0x26, 0x24);
    private static final Color DOJO_WALL = new Color(0x46, 0x3A, 0x32);
    private static final Color DOJO_BEAM = new Color(0x2B, 0x21, 0x1B);
    private static final Color SHOJI_PAPER = new Color(0xD8, 0xD0, 0xC1);

    public HistoryPanel(List<String> history, Runnable onBack) {
        Objects.requireNonNull(history, "history");
        Objects.requireNonNull(onBack, "onBack");

        setLayout(new BorderLayout(0, 18));
        setBorder(BorderFactory.createEmptyBorder(20, 60, 28, 60));

        HangingScrollBanner header = new HangingScrollBanner("Recent Battles");
        header.setPreferredSize(new Dimension(520, 96));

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
        contentFrame.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        if (history.isEmpty()) {
            contentFrame.add(createEmptyState(), BorderLayout.CENTER);
        } else {
            JTable table = createStyledTable(model);
            JScrollPane scrollPane = new JScrollPane(table);
            scrollPane.setBorder(BorderFactory.createLineBorder(WOOD_DARK, 2));
            scrollPane.getViewport().setBackground(PARCHMENT_BG);
            scrollPane.setOpaque(false);
            contentFrame.add(scrollPane, BorderLayout.CENTER);
        }

        JPanel centerWrapper = new JPanel(new BorderLayout());
        centerWrapper.setOpaque(false);
        centerWrapper.setBorder(BorderFactory.createEmptyBorder(0, 40, 0, 40));
        centerWrapper.add(contentFrame, BorderLayout.CENTER);
        add(centerWrapper, BorderLayout.CENTER);

        JButton backButton = createStyledButton("Home");
        backButton.addActionListener(event -> onBack.run());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        actions.setOpaque(false);
        actions.add(backButton);
        add(actions, BorderLayout.SOUTH);
    }

    private JTable createStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(42);
        table.setFont(new Font("SansSerif", Font.PLAIN, 18));
        table.setForeground(INK_COLOR);
        table.setBackground(PARCHMENT_BG);
        table.setGridColor(new Color(0xC8, 0xB6, 0x96));
        table.setShowVerticalLines(false);
        table.setRowSelectionAllowed(false);
        table.setFocusable(false);

        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(0, 44));
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(
                        tbl, value, isSelected, hasFocus, row, column);
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setFont(new Font("SansSerif", Font.BOLD, 18));
                label.setForeground(PARCHMENT_BG);
                label.setBackground(WOOD_PRIMARY);
                label.setOpaque(true);
                label.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, WOOD_DARK));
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
                label.setBackground(row % 2 == 0 ? PARCHMENT_BG : PARCHMENT_ALT);
                label.setOpaque(true);

                String text = value == null ? "" : value.toString();
                if (column == 0) {
                    label.setFont(new Font("SansSerif", Font.BOLD, 18));
                    String upper = text.toUpperCase();
                    if (upper.contains("WIN") || upper.contains("VICTORY")) {
                        label.setForeground(VICTORY_TEXT);
                    } else if (upper.contains("LOSS") || upper.contains("DEFEAT")) {
                        label.setForeground(DEFEAT_TEXT);
                    } else {
                        label.setForeground(INK_COLOR);
                    }
                } else {
                    label.setFont(new Font("SansSerif", Font.PLAIN, 18));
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
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(PARCHMENT_BG);
        panel.setBorder(BorderFactory.createLineBorder(WOOD_DARK, 2));

        JLabel message = new JLabel("No completed battles yet.", SwingConstants.CENTER);
        message.setForeground(INK_COLOR);
        message.setFont(new Font("SansSerif", Font.BOLD, 22));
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
                    base = new Color(0xC9, 0x33, 0x30);
                }

                g2.setColor(base);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);

                g2.setColor(WOOD_DARK);
                g2.setStroke(new BasicStroke(2.5f));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 14, 14);

                g2.setColor(Color.WHITE);
                g2.setFont(getFont());
                int tw = g2.getFontMetrics().stringWidth(getText());
                int tx = (getWidth() - tw) / 2;
                int ty = (getHeight() + g2.getFontMetrics().getAscent() - g2.getFontMetrics().getDescent()) / 2;
                g2.drawString(getText(), tx, ty);
                g2.dispose();
            }
        };
        button.setFont(new Font("SansSerif", Font.BOLD, 20));
        button.setPreferredSize(new Dimension(190, 52));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        return button;
    }

    private static final class HangingScrollBanner extends JComponent {
        private final String title;

        HangingScrollBanner(String title) {
            this.title = title;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            int rodY = 8;
            int rodH = 12;
            g2.setColor(WOOD_PRIMARY);
            g2.fillRoundRect(10, rodY, w - 20, rodH, 8, 8);
            g2.setColor(WOOD_DARK);
            g2.setStroke(new BasicStroke(2.5f));
            g2.drawRoundRect(10, rodY, w - 20, rodH, 8, 8);

            g2.fillRoundRect(4, rodY - 3, 14, rodH + 6, 4, 4);
            g2.fillRoundRect(w - 18, rodY - 3, 14, rodH + 6, 4, 4);

            int bodyX = 44;
            int bodyW = w - 88;
            int bodyY = rodY + rodH;
            int bodyH = h - bodyY - 6;

            g2.setColor(PARCHMENT_BG);
            g2.fillRect(bodyX, bodyY, bodyW, bodyH);
            g2.setColor(WOOD_DARK);
            g2.drawRect(bodyX, bodyY, bodyW, bodyH);

            int rollW = 22;
            g2.setColor(PARCHMENT_SHADOW);
            g2.fillRoundRect(bodyX - rollW + 2, bodyY - 3, rollW, bodyH + 6, 12, 12);
            g2.fillRoundRect(bodyX + bodyW - 2, bodyY - 3, rollW, bodyH + 6, 12, 12);
            g2.setColor(WOOD_DARK);
            g2.drawRoundRect(bodyX - rollW + 2, bodyY - 3, rollW, bodyH + 6, 12, 12);
            g2.drawRoundRect(bodyX + bodyW - 2, bodyY - 3, rollW, bodyH + 6, 12, 12);

            g2.setFont(new Font("SansSerif", Font.BOLD, 36));
            int tw = g2.getFontMetrics().stringWidth(title);
            int tx = (w - tw) / 2;
            int ty = bodyY + (bodyH + g2.getFontMetrics().getAscent() - g2.getFontMetrics().getDescent()) / 2;

            g2.setColor(WOOD_DARK);
            g2.drawString(title, tx - 2, ty);
            g2.drawString(title, tx + 2, ty);
            g2.drawString(title, tx, ty - 2);
            g2.drawString(title, tx, ty + 2);

            g2.setColor(GOLD_FILL);
            g2.drawString(title, tx, ty);

            g2.dispose();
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

            g2.dispose();
        }
    }
}