// OWNER: Franchesca Denise B. Manila
package com.sumurai.gui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.List;
import java.util.Objects;

/** Displays the player's recent completed battles in a dedicated screen. */
public final class HistoryPanel extends JPanel {
    private static final Color CARD_COLOR = new Color(225, 209, 177);
    private static final Color INK_COLOR = new Color(42, 34, 29);
    private static final Color BORDER_COLOR = new Color(91, 61, 43);

    public HistoryPanel(List<String> history, Runnable onBack) {
        Objects.requireNonNull(history, "history");
        Objects.requireNonNull(onBack, "onBack");

        setBackground(ThemeManager.backgroundColor());
        setBorder(BorderFactory.createEmptyBorder(22, 38, 28, 38));
        setLayout(new BorderLayout(0, 18));

        JLabel title = new JLabel("RECENT BATTLES", SwingConstants.CENTER);
        title.setForeground(ThemeManager.textColor());
        title.setFont(ThemeManager.headingFont(32));
        add(title, BorderLayout.NORTH);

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

        JTable table = new JTable(model);
        table.setRowHeight(36);
        table.setForeground(INK_COLOR);
        table.setBackground(CARD_COLOR);
        table.setGridColor(BORDER_COLOR);
        table.getTableHeader().setFont(ThemeManager.headingFont(14));
        table.getTableHeader().setForeground(INK_COLOR);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 2));
        add(history.isEmpty()
                ? createEmptyState()
                : scrollPane,
                BorderLayout.CENTER);

        JButton backButton = new JButton("HOME");
        backButton.setForeground(INK_COLOR);
        backButton.setBackground(CARD_COLOR);
        backButton.setFont(ThemeManager.headingFont(16));
        backButton.setPreferredSize(new Dimension(180, 52));
        backButton.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 2));
        backButton.setFocusPainted(false);
        backButton.addActionListener(event -> onBack.run());

        JPanel actions = new JPanel(new GridLayout(1, 1));
        actions.setOpaque(false);
        actions.add(backButton);
        add(actions, BorderLayout.SOUTH);
    }

    private JPanel createEmptyState() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CARD_COLOR);
        panel.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 2));

        JLabel message = new JLabel("No completed battles yet.", SwingConstants.CENTER);
        message.setForeground(INK_COLOR);
        message.setFont(ThemeManager.headingFont(18));
        panel.add(message, BorderLayout.CENTER);
        return panel;
    }
}
