// OWNER: Franchesca Denise B. Manila
package com.sumurai.gui;

import com.sumurai.model.UserProfile;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JViewport;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.util.Objects;
import java.util.function.IntConsumer;

/** Renders the winding crimson hex stage path with scroll and mouse-drag navigation. */
public final class LevelPathPanel extends JPanel {
    private static final int STAGE_COUNT = Math.max(1, UserProfile.MAX_JOURNEY_STAGE);
    private static final int STAGE_SPACING_Y = 128;
    private static final int TOP_PADDING = 54;
    private static final int NODE_WIDTH = 74;
    private static final int NODE_HEIGHT = 76;

    // Crimson, Gold & Parchment Palette aligned with ThemeManager
    private static final Color CRIMSON_TOP = new Color(145, 35, 35);
    private static final Color CRIMSON_HOVER = new Color(172, 44, 44);
    private static final Color CRIMSON_SIDE = new Color(96, 20, 20);
    private static final Color CRIMSON_OUTLINE = new Color(72, 46, 32);
    private static final Color GOLD_ACCENT = new Color(212, 168, 79);

    private static final Color LOCKED_TOP = new Color(214, 198, 174);
    private static final Color LOCKED_SIDE = new Color(172, 154, 130);
    private static final Color LOCKED_OUTLINE = new Color(142, 124, 102);

    private static final Color PATH_LINE = new Color(214, 196, 168);
    private static final Color PATH_DOT = new Color(192, 172, 144);
    private static final Color CARD_BORDER = new Color(214, 194, 160);

    public LevelPathPanel(UserProfile profile, IntConsumer onLevelSelected) {
        Objects.requireNonNull(profile, "profile");
        Objects.requireNonNull(onLevelSelected, "onLevelSelected");
        setOpaque(false);
        setLayout(new BorderLayout(0, 8));

        int highestUnlocked = Math.max(1,
                Math.min(STAGE_COUNT, profile.getHighestUnlockedStage()));

        // Subtle progress header aligned with parchment theme
        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        heading.setBorder(BorderFactory.createEmptyBorder(0, 8, 2, 8));

        JLabel title = new JLabel("Bushido Trail");
        title.setForeground(ThemeManager.mutedTextColor());
        title.setFont(ThemeManager.boldBodyFont(12));

        JLabel progress = new JLabel(highestUnlocked
                + " / " + STAGE_COUNT + " stages unlocked");
        progress.setForeground(ThemeManager.mutedTextColor());
        progress.setFont(ThemeManager.boldBodyFont(12));

        heading.add(title, BorderLayout.WEST);
        heading.add(progress, BorderLayout.EAST);
        add(heading, BorderLayout.NORTH);

        PathTrack track = new PathTrack(highestUnlocked);
        DragScroller dragScroller = new DragScroller(track);
        track.addMouseListener(dragScroller);
        track.addMouseMotionListener(dragScroller);
        track.addMouseWheelListener(dragScroller);

        for (int stage = 1; stage <= STAGE_COUNT; stage++) {
            final int selectedStage = stage;
            boolean unlocked = stage <= highestUnlocked;
            boolean isCurrent = stage == highestUnlocked;

            HexStageButton node = new HexStageButton(stage, unlocked, isCurrent);
            node.setToolTipText(unlocked
                    ? "Start Stage " + stage
                    : "Win Stage " + (stage - 1) + " to unlock this stage.");
            node.addActionListener(event -> {
                if (!dragScroller.wasDragged()) {
                    onLevelSelected.accept(selectedStage);
                }
            });
            node.addMouseListener(dragScroller);
            node.addMouseMotionListener(dragScroller);
            node.addMouseWheelListener(dragScroller);
            track.addNode(stage, node);

            JLabel label = new JLabel("Stage " + stage, SwingConstants.CENTER);
            label.setFont(ThemeManager.boldBodyFont(12));
            label.setForeground(unlocked ? ThemeManager.textColor() : ThemeManager.mutedTextColor());
            label.addMouseListener(dragScroller);
            label.addMouseMotionListener(dragScroller);
            label.addMouseWheelListener(dragScroller);
            track.addStageLabel(stage, label);
        }

        JScrollPane scrollPane = new JScrollPane(track,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.getVerticalScrollBar().setUnitIncrement(24);
        scrollPane.addMouseWheelListener(dragScroller);
        add(scrollPane, BorderLayout.CENTER);

        // Auto-scroll to the player's current unlocked stage once laid out
        SwingUtilities.invokeLater(() -> {
            track.doLayout();
            JViewport viewport = scrollPane.getViewport();
            int extentH = viewport.getExtentSize().height;
            if (extentH <= 0) {
                extentH = scrollPane.getHeight();
            }
            int stageCenterY = getStageCenterY(highestUnlocked);
            int maxViewY = Math.max(0, track.getPreferredSize().height - extentH);
            int viewY = Math.max(0, Math.min(maxViewY, stageCenterY - extentH / 2));
            viewport.setViewPosition(new Point(0, viewY));
        });
    }

    /** Computes the winding horizontal offset so nodes curve like a trail. */
    private static int getStageCenterX(int stage, int panelWidth) {
        int centerX = Math.max(220, panelWidth) / 2;
        double wave = Math.sin((stage - 1) * 0.85) * 64.0;
        return (int) Math.round(centerX + wave);
    }

    private static int getStageCenterY(int stage) {
        return TOP_PADDING + (stage - 1) * STAGE_SPACING_Y + NODE_HEIGHT / 2;
    }

    /** Transparent canvas painting the winding parchment trail and positioning nodes. */
    private static final class PathTrack extends JPanel {
        private final int highestUnlocked;
        private final HexStageButton[] nodes = new HexStageButton[STAGE_COUNT + 1];
        private final JLabel[] labels = new JLabel[STAGE_COUNT + 1];

        private PathTrack(int highestUnlocked) {
            this.highestUnlocked = highestUnlocked;
            setLayout(null);
            setOpaque(false);
            int totalHeight = TOP_PADDING + STAGE_COUNT * STAGE_SPACING_Y + 40;
            setPreferredSize(new Dimension(420, totalHeight));
        }

        private void addNode(int stage, HexStageButton node) {
            nodes[stage] = node;
            add(node);
        }

        private void addStageLabel(int stage, JLabel label) {
            labels[stage] = label;
            add(label);
        }

        @Override
        public void doLayout() {
            int w = getWidth();
            for (int stage = 1; stage <= STAGE_COUNT; stage++) {
                int cx = getStageCenterX(stage, w);
                int cy = getStageCenterY(stage);

                if (nodes[stage] != null) {
                    nodes[stage].setBounds(cx - NODE_WIDTH / 2, cy - NODE_HEIGHT / 2,
                            NODE_WIDTH, NODE_HEIGHT);
                }
                if (labels[stage] != null) {
                    labels[stage].setBounds(cx - 50, cy + NODE_HEIGHT / 2 + 2, 100, 18);
                }
            }
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();

            // 1. Draw the connecting parchment stepping-stone trail
            g.setStroke(new BasicStroke(6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int stage = 1; stage < STAGE_COUNT; stage++) {
                int x1 = getStageCenterX(stage, w);
                int y1 = getStageCenterY(stage);
                int x2 = getStageCenterX(stage + 1, w);
                int y2 = getStageCenterY(stage + 1);

                g.setColor(stage < highestUnlocked ? new Color(198, 174, 140) : PATH_LINE);
                g.drawLine(x1, y1, x2, y2);

                // Decorative trail dots between stages
                g.setColor(PATH_DOT);
                for (double t : new double[]{0.44, 0.50, 0.56}) {
                    int dx = (int) Math.round(x1 + (x2 - x1) * t);
                    int dy = (int) Math.round(y1 + (y2 - y1) * t);
                    g.fillOval(dx - 2, dy - 2, 4, 4);
                }
            }

            // 2. Draw floating "START" badge above the player's current unlocked stage
            if (highestUnlocked >= 1 && highestUnlocked <= STAGE_COUNT) {
                int cx = getStageCenterX(highestUnlocked, w);
                int cy = getStageCenterY(highestUnlocked);
                drawStartBadge(g, cx, cy - NODE_HEIGHT / 2 - 28);
            }

            g.dispose();
        }

        private void drawStartBadge(Graphics2D g, int centerX, int topY) {
            String text = "START";
            g.setFont(ThemeManager.boldBodyFont(12));
            FontMetrics fm = g.getFontMetrics();
            int padX = 14;
            int badgeW = fm.stringWidth(text) + padX * 2;
            int badgeH = 26;
            int x = centerX - badgeW / 2;

            // Subtle drop shadow
            g.setColor(new Color(60, 45, 30, 35));
            g.fillRoundRect(x, topY + 2, badgeW, badgeH, 10, 10);

            // Light parchment pill background
            g.setColor(ThemeManager.parchmentLightColor());
            g.fillRoundRect(x, topY, badgeW, badgeH, 10, 10);

            // Border
            g.setColor(CARD_BORDER);
            g.setStroke(new BasicStroke(1.4f));
            g.drawRoundRect(x, topY, badgeW, badgeH, 10, 10);

            // Small downward pointer triangle
            Polygon pointer = new Polygon(
                    new int[]{centerX - 5, centerX + 5, centerX},
                    new int[]{topY + badgeH, topY + badgeH, topY + badgeH + 5},
                    3
            );
            g.setColor(ThemeManager.parchmentLightColor());
            g.fillPolygon(pointer);
            g.setColor(CARD_BORDER);
            g.drawLine(centerX - 5, topY + badgeH, centerX, topY + badgeH + 5);
            g.drawLine(centerX + 5, topY + badgeH, centerX, topY + badgeH + 5);

            // Crimson START label
            g.setColor(CRIMSON_TOP);
            int textY = topY + (badgeH + fm.getAscent() - fm.getDescent()) / 2;
            g.drawString(text, centerX - fm.stringWidth(text) / 2, textY);
        }
    }

    /** Custom 3D extruded crimson/parchment hexagonal stage button. */
    private static final class HexStageButton extends JButton {
        private final int stage;
        private final boolean unlocked;
        private final boolean isCurrent;

        private HexStageButton(int stage, boolean unlocked, boolean isCurrent) {
            super(Integer.toString(stage));
            this.stage = stage;
            this.unlocked = unlocked;
            this.isCurrent = isCurrent;

            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setEnabled(unlocked);
            if (unlocked) {
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }
        }

        private Polygon createHexagon(int cx, int cy, int rx, int ry) {
            int[] xs = new int[6];
            int[] ys = new int[6];
            for (int i = 0; i < 6; i++) {
                double angle = Math.toRadians(60 * i - 90);
                xs[i] = cx + (int) Math.round(rx * Math.cos(angle));
                ys[i] = cy + (int) Math.round(ry * Math.sin(angle));
            }
            return new Polygon(xs, ys, 6);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            int cx = w / 2;
            int depth = 9;
            boolean pressed = unlocked && getModel().isPressed();
            boolean hover = unlocked && getModel().isRollover();

            int topCenterY = (h - depth) / 2 + (pressed ? 4 : 0);
            int rx = 31;
            int ry = 27;

            // Soft ground shadow
            g.setColor(new Color(60, 42, 26, 40));
            g.fillOval(cx - rx + 2, topCenterY + ry - 2, (rx - 2) * 2, 14);

            // 3D Extruded Bottom Lip
            Polygon baseHex = createHexagon(cx, (h - depth) / 2 + depth, rx, ry);
            g.setColor(unlocked ? CRIMSON_SIDE : LOCKED_SIDE);
            g.fillPolygon(baseHex);
            g.setColor(unlocked ? CRIMSON_OUTLINE : LOCKED_OUTLINE);
            g.setStroke(new BasicStroke(1.6f));
            g.drawPolygon(baseHex);

            // Top Face Hexagon
            Polygon topHex = createHexagon(cx, topCenterY, rx, ry);
            Color fill = !unlocked
                    ? LOCKED_TOP
                    : (hover ? CRIMSON_HOVER : CRIMSON_TOP);
            g.setColor(fill);
            g.fillPolygon(topHex);

            // Inner decorative emblem ring
            Polygon innerHex = createHexagon(cx, topCenterY, rx - 6, ry - 5);
            g.setColor(unlocked ? new Color(255, 220, 160, 75) : new Color(255, 255, 255, 60));
            g.setStroke(new BasicStroke(1.2f));
            g.drawPolygon(innerHex);

            // Top outline
            g.setColor(unlocked ? CRIMSON_OUTLINE : LOCKED_OUTLINE);
            g.setStroke(new BasicStroke(1.6f));
            g.drawPolygon(topHex);

            // Stage Number
            g.setFont(new Font("SansSerif", Font.BOLD, 16));
            g.setColor(unlocked ? (isCurrent ? GOLD_ACCENT : Color.WHITE) : ThemeManager.mutedTextColor());
            String label = Integer.toString(stage);
            FontMetrics fm = g.getFontMetrics();
            int tx = cx - fm.stringWidth(label) / 2;
            int ty = topCenterY + (fm.getAscent() - fm.getDescent()) / 2;
            g.drawString(label, tx, ty);

            g.dispose();
        }
    }

    /** Supports vertical click-and-drag scrolling plus mouse wheel scrolling. */
    private static final class DragScroller extends MouseAdapter {
        private final JPanel track;
        private JViewport viewport;
        private int pressY;
        private int initialViewY;
        private boolean dragging;

        private DragScroller(JPanel track) {
            this.track = track;
        }

        @Override
        public void mousePressed(MouseEvent event) {
            viewport = (JViewport) SwingUtilities.getAncestorOfClass(JViewport.class, track);
            pressY = SwingUtilities.convertPoint(
                    (Component) event.getSource(), event.getPoint(), track).y;
            initialViewY = viewport == null ? 0 : viewport.getViewPosition().y;
            dragging = false;
        }

        @Override
        public void mouseDragged(MouseEvent event) {
            if (viewport == null) {
                return;
            }
            int currentY = SwingUtilities.convertPoint(
                    (Component) event.getSource(), event.getPoint(), track).y;
            int delta = pressY - currentY;
            if (Math.abs(delta) > 4) {
                dragging = true;
            }
            if (dragging) {
                int maxViewY = Math.max(0, viewport.getView().getHeight()
                        - viewport.getExtentSize().height);
                int nextY = Math.max(0, Math.min(maxViewY, initialViewY + delta));
                viewport.setViewPosition(new Point(0, nextY));
            }
        }

        @Override
        public void mouseWheelMoved(MouseWheelEvent event) {
            if (viewport == null) {
                viewport = (JViewport) SwingUtilities.getAncestorOfClass(JViewport.class, track);
            }
            if (viewport == null) {
                return;
            }
            int delta = event.getWheelRotation() * 44;
            int maxViewY = Math.max(0, viewport.getView().getHeight()
                    - viewport.getExtentSize().height);
            int nextY = Math.max(0, Math.min(maxViewY,
                    viewport.getViewPosition().y + delta));
            viewport.setViewPosition(new Point(0, nextY));
            event.consume();
        }

        @Override
        public void mouseReleased(MouseEvent event) {
            if (dragging) {
                SwingUtilities.invokeLater(() -> dragging = false);
            }
        }

        private boolean wasDragged() {
            return dragging;
        }
    }
}