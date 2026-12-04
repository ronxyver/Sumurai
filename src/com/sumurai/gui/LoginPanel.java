// OWNER: Franchesca Denise B. Manila
package com.sumurai.gui;

import com.sumurai.model.UserProfile;
import com.sumurai.storage.UserRepository;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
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
import java.awt.Insets;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.Arrays;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

public final class LoginPanel extends JPanel {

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
    private static final Color INPUT_BG = new Color(252, 248, 239);

    private final JTextField usernameField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);
    private final JButton loginButton = createStyledButton("LOG IN", true);
    private final JButton registerButton = createStyledButton("SIGN UP", false);
    private final JButton guestButton = createStyledButton("PLAY AS GUEST", false);

    private final UserRepository userRepository;
    private final Consumer<UserProfile> onAuthenticated;
    private boolean passwordVisible = false;

    public LoginPanel(UserRepository users, Consumer<UserProfile> onAuthenticated) {
        this.userRepository = users;
        this.onAuthenticated = onAuthenticated;

        setLayout(new GridBagLayout());
        setOpaque(true);

        GridBagConstraints root = new GridBagConstraints();
        root.gridx = 0;
        root.gridy = 0;
        root.insets = new Insets(10, 20, 5, 20);
        add(createLogoHeader(), root);

        root.gridy = 1;
        root.insets = new Insets(0, 20, 20, 20);
        add(createLoginCard(), root);

        loginButton.addActionListener(event -> authenticate(false));
        registerButton.addActionListener(event -> authenticate(true));
        guestButton.addActionListener(event -> onAuthenticated.accept(UserProfile.guest()));
        passwordField.addActionListener(event -> authenticate(false));
    }

    // ===== BACKGROUND ARTWORK =====
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        // Warm parchment sky gradient
        GradientPaint sky = new GradientPaint(0, 0, CREAM, 0, h, PARCHMENT);
        g2.setPaint(sky);
        g2.fillRect(0, 0, w, h);

        // Mt. Fuji silhouette on right
        g2.setColor(new Color(185, 173, 152, 110));
        Polygon fuji = new Polygon(
                new int[]{(int) (w * 0.62), (int) (w * 0.85), (int) (w * 0.90), (int) (w * 1.05)},
                new int[]{(int) (h * 0.58), (int) (h * 0.22), (int) (h * 0.22), (int) (h * 0.58)},
                4
        );
        g2.fill(fuji);

        // Snow cap
        g2.setColor(new Color(252, 248, 240, 180));
        Polygon snow = new Polygon(
                new int[]{(int) (w * 0.78), (int) (w * 0.85), (int) (w * 0.90), (int) (w * 0.94),
                          (int) (w * 0.89), (int) (w * 0.87), (int) (w * 0.83)},
                new int[]{(int) (h * 0.33), (int) (h * 0.22), (int) (h * 0.22), (int) (h * 0.33),
                          (int) (h * 0.30), (int) (h * 0.34), (int) (h * 0.30)},
                7
        );
        g2.fill(snow);

        // Soft traditional clouds
        g2.setColor(new Color(186, 169, 138, 95));
        g2.fillRoundRect((int) (w * 0.22), (int) (h * 0.08), 160, 18, 18, 18);
        g2.fillRoundRect((int) (w * 0.25), (int) (h * 0.11), 110, 14, 14, 14);
        g2.fillRoundRect((int) (w * 0.67), (int) (h * 0.12), 140, 18, 18, 18);

        // Seigaiha (wave) hills at bottom corners
        drawWaveHill(g2, -40, (int) (h * 0.78), 340, 260);
        drawWaveHill(g2, w - 300, (int) (h * 0.72), 360, 300);

        // Pagoda silhouette on bottom left
        drawPagoda(g2, 32, (int) (h * 0.56));

        // Cherry blossom branches in top corners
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
        // Spire
        g2.fillRect(x + 28, y - 22, 4, 24);
        // 4 tiered roofs + bodies
        for (int i = 0; i < 4; i++) {
            int tierY = y + (i * 34);
            int spread = i * 4;
            Polygon roof = new Polygon(
                    new int[]{x + 12 - spread, x + 30, x + 48 + spread},
                    new int[]{tierY + 12, tierY, tierY + 12},
                    3
            );
            g2.fill(roof);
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

                // Subtle Torii Gate silhouette behind title
                g2.setColor(new Color(186, 168, 138, 120));
                g2.fillRect(cx - 58, 12, 116, 8);
                g2.fillRect(cx - 48, 26, 96, 6);
                g2.fillRect(cx - 38, 16, 10, 74);
                g2.fillRect(cx + 28, 16, 10, 74);

                // Title text with warm shadow
                Font titleFont = new Font("Serif", Font.BOLD | Font.ITALIC, 58);
                g2.setFont(titleFont);
                String title = "SUMURAI";
                int textWidth = g2.getFontMetrics().stringWidth(title);
                int tx = cx - (textWidth / 2);

                g2.setColor(new Color(249, 240, 222));
                g2.drawString(title, tx + 3, 66);
                g2.setColor(RED);
                g2.drawString(title, tx, 63);

                // Katana underneath title
                int bladeStart = cx - 125;
                int bladeEnd = cx + 65;
                int swordY = 74;

                // Blade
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

                // Tsuba (handguard)
                g2.setColor(GOLD);
                g2.fillRoundRect(bladeEnd, swordY - 5, 7, 20, 4, 4);
                g2.setColor(NAVY_DARK);
                g2.drawRoundRect(bladeEnd, swordY - 5, 7, 20, 4, 4);

                // Tsuka (handle)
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
        header.setPreferredSize(new Dimension(460, 96));
        return header;
    }

    // ===== ORNATE PARCHMENT CARD =====
    private JPanel createLoginCard() {
        JPanel card = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int topOffset = 22; // allows LOG IN ribbon to overlap top edge
                int x = 14;
                int y = topOffset;
                int w = getWidth() - 28;
                int h = getHeight() - topOffset - 14;

                // Card base fill
                g2.setColor(new Color(251, 245, 233, 242));
                g2.fillRoundRect(x, y, w, h, 14, 14);

                // Faint Seigaiha pattern inside card
                g2.setClip(new RoundRectangle2D.Double(x + 6, y + 6, w - 12, h - 12, 10, 10));
                g2.setColor(new Color(218, 198, 162, 75));
                g2.setStroke(new BasicStroke(1.2f));
                for (int row = y; row < y + h + 30; row += 24) {
                    for (int col = x; col < x + w + 30; col += 36) {
                        int shift = ((row / 24) % 2 == 0) ? 0 : 18;
                        g2.drawArc(col + shift, row, 34, 34, 0, 180);
                        g2.drawArc(col + shift + 6, row + 6, 22, 22, 0, 180);
                    }
                }
                g2.setClip(null);

                // Double border (Outer Navy + Inner Gold)
                g2.setColor(NAVY);
                g2.setStroke(new BasicStroke(3f));
                g2.drawRoundRect(x, y, w, h, 12, 12);

                g2.setColor(GOLD);
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(x + 6, y + 6, w - 12, h - 12, 8, 8);

                // Corner key-fret ornaments
                drawCornerFret(g2, x - 4, y - 4);
                drawCornerFret(g2, x + w - 18, y - 4);
                drawCornerFret(g2, x - 4, y + h - 18);
                drawCornerFret(g2, x + w - 18, y + h - 18);

                g2.dispose();
            }

            private void drawCornerFret(Graphics2D g2, int cx, int cy) {
                g2.setColor(CREAM);
                g2.fillRect(cx, cy, 22, 22);
                g2.setColor(NAVY);
                g2.setStroke(new BasicStroke(2.2f));
                g2.drawRect(cx, cy, 22, 22);
                g2.setColor(GOLD);
                g2.drawRect(cx + 4, cy + 4, 14, 14);
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(0, 38, 28, 38));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.fill = GridBagConstraints.HORIZONTAL;

        // Top Navy "LOG IN" Ribbon Banner
        c.insets = new Insets(0, 20, 14, 20);
        card.add(createBannerHeader(), c);

        // Username Label + Field
        c.gridy++;
        c.insets = new Insets(4, 0, 4, 0);
        card.add(createFieldLabel("Username"), c);

        c.gridy++;
        c.insets = new Insets(0, 0, 12, 0);
        card.add(wrapFieldWithIcon(usernameField, false), c);

        // Password Label + Field
        c.gridy++;
        c.insets = new Insets(2, 0, 4, 0);
        card.add(createFieldLabel("Password"), c);

        c.gridy++;
        c.insets = new Insets(0, 0, 20, 0);
        card.add(wrapFieldWithIcon(passwordField, true), c);

        // Primary & Secondary Buttons
        c.gridy++;
        c.insets = new Insets(0, 0, 10, 0);
        card.add(loginButton, c);

        c.gridy++;
        c.insets = new Insets(0, 0, 10, 0);
        card.add(registerButton, c);

        c.gridy++;
        c.insets = new Insets(0, 0, 4, 0);
        card.add(guestButton, c);

        return card;
    }

    // ===== NAVY RIBBON BANNER ("LOG IN") =====
    private JComponent createBannerHeader() {
        JComponent banner = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();
                int bx = 18;
                int bw = w - 36;

                // Side diamond tabs
                g2.setColor(NAVY);
                Polygon leftTab = new Polygon(new int[]{4, 18, 18, 4}, new int[]{h / 2, 10, h - 10, h / 2}, 4);
                Polygon rightTab = new Polygon(new int[]{w - 4, w - 18, w - 18, w - 4}, new int[]{h / 2, 10, h - 10, h / 2}, 4);
                g2.fill(leftTab);
                g2.fill(rightTab);

                g2.setColor(GOLD);
                g2.setStroke(new BasicStroke(2f));
                g2.draw(leftTab);
                g2.draw(rightTab);

                // Main pill banner
                g2.setColor(NAVY);
                g2.fillRoundRect(bx, 2, bw, h - 4, 24, 24);
                g2.setColor(GOLD);
                g2.setStroke(new BasicStroke(2.2f));
                g2.drawRoundRect(bx, 2, bw, h - 4, 24, 24);

                // Gold sakura icons flanking text
                drawGoldFlower(g2, bx + 26, h / 2);
                drawGoldFlower(g2, bx + bw - 26, h / 2);

                // Banner Text
                g2.setFont(new Font("Serif", Font.BOLD, 25));
                g2.setColor(Color.WHITE);
                String label = "LOG IN";
                int textW = g2.getFontMetrics().stringWidth(label);
                int textH = g2.getFontMetrics().getAscent();
                g2.drawString(label, (w - textW) / 2, (h + textH) / 2 - 3);

                g2.dispose();
            }

            private void drawGoldFlower(Graphics2D g2, int cx, int cy) {
                g2.setColor(GOLD);
                for (int i = 0; i < 5; i++) {
                    double angle = Math.toRadians(i * 72 - 18);
                    int px = (int) (cx + Math.cos(angle) * 6);
                    int py = (int) (cy + Math.sin(angle) * 6);
                    g2.fillOval(px - 3, py - 3, 6, 6);
                }
                g2.setColor(NAVY);
                g2.fillOval(cx - 2, cy - 2, 4, 4);
            }
        };
        banner.setPreferredSize(new Dimension(280, 44));
        return banner;
    }

    private JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Serif", Font.BOLD, 17));
        label.setForeground(DARK);
        return label;
    }

    // ===== DOUBLE-BORDERED INPUT FIELD WITH RIGHT ICON =====
    private JPanel wrapFieldWithIcon(JTextField field, boolean isPassword) {
        field.setFont(new Font("Serif", Font.PLAIN, 17));
        field.setForeground(DARK);
        field.setCaretColor(NAVY);
        field.setOpaque(false);
        field.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 36));

        JPanel wrapper = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                g2.setColor(INPUT_BG);
                g2.fillRoundRect(1, 1, w - 2, h - 2, 10, 10);

                // Outer navy line + inner gold line
                g2.setColor(NAVY);
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(1, 1, w - 3, h - 3, 10, 10);

                g2.setColor(GOLD);
                g2.setStroke(new BasicStroke(1.3f));
                g2.drawRoundRect(4, 4, w - 9, h - 9, 7, 7);

                // Right-side icon (User silhouette or Eye toggle)
                int ix = w - 22;
                int iy = h / 2;
                g2.setColor(new Color(165, 130, 68));
                if (!isPassword) {
                    g2.fillOval(ix - 4, iy - 8, 8, 8);
                    g2.fillArc(ix - 7, iy + 1, 14, 11, 0, 180);
                } else {
                    g2.setStroke(new BasicStroke(1.8f));
                    g2.drawOval(ix - 8, iy - 5, 16, 10);
                    g2.fillOval(ix - 3, iy - 3, 6, 6);
                    if (passwordVisible) {
                        g2.drawLine(ix - 8, iy + 6, ix + 8, iy - 6);
                    }
                }

                g2.dispose();
            }
        };
        wrapper.setOpaque(false);
        wrapper.setPreferredSize(new Dimension(320, 42));

        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.weightx = 1.0;
        c.weighty = 1.0;
        wrapper.add(field, c);

        // Allow clicking the eye icon to show/hide password
        if (isPassword) {
            wrapper.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    if (e.getX() >= wrapper.getWidth() - 36) {
                        passwordVisible = !passwordVisible;
                        passwordField.setEchoChar(passwordVisible ? (char) 0 : '•');
                        wrapper.repaint();
                    }
                }
            });
        }

        return wrapper;
    }

    // ===== BEVELED DOUBLE-LINED BUTTONS =====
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

        button.setFont(new Font("Serif", Font.BOLD, isPrimary ? 20 : 17));
        button.setForeground(isPrimary ? Color.WHITE : DARK);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setOpaque(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(320, isPrimary ? 46 : 40));
        return button;
    }

    public void clearFields() {
        usernameField.setText("");
        passwordField.setText("");
    }

    // ===== AUTHENTICATION =====
    private void authenticate(boolean register) {
        String username = usernameField.getText().trim();
        char[] password = passwordField.getPassword();
        if (username.isEmpty() || password.length == 0) {
            ThemeManager.showMessageDialog(this, "Enter a username and password.");
            Arrays.fill(password, '\0');
            return;
        }

        setControlsEnabled(false);
        SwingWorker<UserProfile, Void> worker = new SwingWorker<UserProfile, Void>() {
            @Override
            protected UserProfile doInBackground() throws Exception {
                if (register) {
                    return userRepository.register(username, password);
                }
                Optional<UserProfile> profile = userRepository.authenticate(username, password);
                return profile.orElse(null);
            }

            @Override
            protected void done() {
                setControlsEnabled(true);
                try {
                    UserProfile profile = get();
                    if (profile == null) {
                        ThemeManager.showMessageDialog(LoginPanel.this,
                                "Account not found or password is incorrect. Sign up or play as a guest.");
                        return;
                    }
                    passwordField.setText("");
                    onAuthenticated.accept(profile);
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    showError("Account request was interrupted.");
                } catch (ExecutionException exception) {
                    Throwable cause = exception.getCause();
                    showError(cause == null ? exception.getMessage() : cause.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void setControlsEnabled(boolean enabled) {
        usernameField.setEnabled(enabled);
        passwordField.setEnabled(enabled);
        loginButton.setEnabled(enabled);
        registerButton.setEnabled(enabled);
        guestButton.setEnabled(enabled);
    }

    private void showError(String message) {
        ThemeManager.showMessageDialog(this, message, "Account error", JOptionPane.ERROR_MESSAGE);
    }
}