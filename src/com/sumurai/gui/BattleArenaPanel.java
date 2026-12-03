// OWNER: Franchesca Denise B. Manila
package com.sumurai.gui;

import com.sumurai.model.BasicAttack;
import com.sumurai.model.Buff;
import com.sumurai.model.Debuff;
import com.sumurai.model.Heal;
import com.sumurai.model.Move;
import com.sumurai.model.Shield;
import com.sumurai.model.SpecialAttack;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ExecutionException;

/** Renders the full-bleed dojo battle scene and character sprite animations. */
public final class BattleArenaPanel extends JPanel {
    private static final int ANIMATION_FRAME_DELAY = 180;
    private static final int SPECIAL_ATTACK_FRAME_DELAY = 45;
    private static final int SPECIAL_ATTACK_FRAME_COUNT = 81;
    private static final int SPECIAL_ATTACK_FRAME_WIDTH = 400;
    private static final int SPECIAL_ATTACK_FRAME_HEIGHT = 226;
    private static final int PLAYER_SPRITE_FRAME_SIZE = 64;
    private static final int PLAYER_SPRITE_FRAME_COUNT = 6;
    private static final int PLAYER_SPRITE_SCALE = 3;
    private static final int GENERATED_SPRITE_FRAME_SIZE = 160;
    private static final int GENERATED_SPRITE_COLUMNS = 16;
    private static final int GENERATED_SPRITE_ROWS = 9;
    private static final int GENERATED_SPRITE_FRAME_DELAY = 83;
    private static final int GENERATED_SPRITE_DISPLAY_SIZE = 240;

    private static final Color WOOD_DARK = new Color(62, 37, 22);
    private static final Color WOOD_MID = new Color(102, 64, 40);
    private static final Color WOOD_LIGHT = new Color(142, 95, 60);
    private static final Color DOJO_WALL_TOP = new Color(243, 236, 224);
    private static final Color DOJO_WALL_BOTTOM = new Color(230, 222, 200);
    private static final Color SUN_DISC = new Color(198, 66, 66, 185);
    private static final Color BAMBOO_STALK = new Color(148, 170, 128, 165);
    private static final Color BAMBOO_JOINT = new Color(114, 138, 96, 195);
    private static final Color GROUND_SHADOW = new Color(40, 24, 14, 85);

    private final JLabel playerSprite = new JLabel();
    private final JLabel opponentSprite = new JLabel();
    private int centerObstructionX = -1;
    private int centerObstructionWidth = 0;

    private final JPanel fighters = new JPanel(null) {
        @Override
        public void doLayout() {
            int w = getWidth();
            int h = getHeight();
            int deckH = 18;
            int deckY = h - deckH;
            int spriteHeight = Math.max(96, deckY - 60);

            int leftLaneCenter = playerLaneCenter(w);
            int rightLaneCenter = opponentLaneCenter(w);

            int laneWidth = Math.max(260, Math.min(300, w / 3));
            playerSprite.setBounds(leftLaneCenter - laneWidth / 2, deckY - spriteHeight + 4,
                    laneWidth, spriteHeight);
            opponentSprite.setBounds(rightLaneCenter - laneWidth / 2, deckY - spriteHeight + 4,
                    laneWidth, spriteHeight);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            int beamH = 14;
            int deckH = 18;
            int deckY = h - deckH;

            // Warm cream dojo wall
            g2.setPaint(new GradientPaint(0, beamH, DOJO_WALL_TOP, 0, deckY, DOJO_WALL_BOTTOM));
            g2.fillRect(0, 0, w, deckY);

            // Subtle red sun disc on the left behind the bamboo grove
            int sunRadius = Math.max(46, Math.min(72, w / 14));
            int sunX = centerObstructionWidth > 0
                    ? Math.max(24, centerObstructionX - sunRadius)
                    : (int) (w * 0.24);
            int sunY = (int) (deckY * 0.44);
            g2.setColor(SUN_DISC);
            g2.fillOval(sunX - sunRadius, sunY - sunRadius, sunRadius * 2, sunRadius * 2);

            // Bamboo grove framing the left and right edges
            drawBambooBackdrop(g2, w, deckY);

            // Top timber ceiling beam
            g2.setPaint(new GradientPaint(0, 0, WOOD_LIGHT, 0, beamH, WOOD_DARK));
            g2.fillRect(0, 0, w, beamH);
            g2.setColor(WOOD_DARK);
            g2.setStroke(new BasicStroke(2.2f));
            g2.drawLine(0, beamH, w, beamH);

            // Bottom wooden dojo stage ledge
            g2.setPaint(new GradientPaint(0, deckY, WOOD_MID, 0, h, WOOD_DARK));
            g2.fillRect(0, deckY, w, deckH);
            g2.setColor(WOOD_LIGHT);
            g2.fillRect(0, deckY + 2, w, 3);
            g2.setColor(WOOD_DARK);
            g2.drawLine(0, deckY, w, deckY);
            g2.drawLine(0, deckY + 6, w, deckY + 6);

            // Contact shadows directly beneath both fighters' feet
            int leftLaneCenter = playerLaneCenter(w);
            int rightLaneCenter = opponentLaneCenter(w);

            int shadowW = 92;
            int shadowH = 12;
            int shadowY = deckY - 6;
            g2.setColor(GROUND_SHADOW);
            g2.fillOval(leftLaneCenter - shadowW / 2, shadowY, shadowW, shadowH);
            g2.fillOval(rightLaneCenter - shadowW / 2, shadowY, shadowW, shadowH);

            g2.dispose();
        }
    };

    private final SpecialAttackOverlay specialAttackOverlay = new SpecialAttackOverlay();
    private final List<BufferedImage> specialAttackFrames = new ArrayList<>();
    private final Map<String, ImageIcon[][]> characterSpriteSheets = new HashMap<>();
    private final Map<String, ImageIcon> fallbackSpriteIcons = new HashMap<>();
    private ImageIcon[][] playerMoveFrames;
    private final JLayeredPane fighterLayers = new JLayeredPane() {
        @Override
        public void doLayout() {
            fighters.setBounds(0, 0, getWidth(), getHeight());
            specialAttackOverlay.setBounds(0, 0, getWidth(), getHeight());
        }
    };
    private final Timer animationTimer;
    private String opponentFolderName;
    private int animationStep;
    private int opponentIdleFrame;
    private boolean animationsStopped;

    public BattleArenaPanel(String opponentName) {
        String displayName = opponentName == null || opponentName.trim().isEmpty()
                ? "Apprentice"
                : opponentName.trim();
        this.opponentFolderName = displayName.toLowerCase(Locale.ROOT);
        setOpaque(true);
        setLayout(new BorderLayout());

        playerSprite.setHorizontalAlignment(SwingConstants.CENTER);
        playerSprite.setVerticalAlignment(SwingConstants.BOTTOM);
        playerSprite.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));

        opponentSprite.setHorizontalAlignment(SwingConstants.CENTER);
        opponentSprite.setVerticalAlignment(SwingConstants.BOTTOM);
        opponentSprite.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));

        fighters.setOpaque(false);
        fighters.add(playerSprite);
        fighters.add(opponentSprite);

        animationTimer = new Timer(ANIMATION_FRAME_DELAY, event -> advanceAnimation());
        animationTimer.setRepeats(true);
        fighterLayers.setLayout(null);
        specialAttackOverlay.setOpaque(false);
        specialAttackOverlay.setVisible(false);
        fighterLayers.add(fighters, JLayeredPane.DEFAULT_LAYER);
        fighterLayers.add(specialAttackOverlay, JLayeredPane.PALETTE_LAYER);
        add(fighterLayers, BorderLayout.CENTER);
        setIdle();
        preloadCharacterSpriteSheet("player");
        preloadCharacterSpriteSheet(opponentFolderName);
        if (!hasGeneratedSpriteSheet("player")) {
            preloadPlayerMoveFrames();
            preloadSpecialAttackFrames();
        }
    }

    /** Keeps background framing clear of the upper-center question scroll. */
    public void setCenterObstructionBounds(int x, int width) {
        this.centerObstructionX = x;
        this.centerObstructionWidth = width;
        fighters.revalidate();
        fighters.repaint();
    }

    private int playerLaneCenter(int width) {
        return width / 2 - fighterCenterOffset(width);
    }

    private int opponentLaneCenter(int width) {
        return width / 2 + fighterCenterOffset(width);
    }

    private int fighterCenterOffset(int width) {
        return Math.min(95, Math.max(60, (int) Math.round(width * 0.075)));
    }

    private void drawBambooBackdrop(Graphics2D g2, int width, int floorY) {
        int[] xPositions = {
                18, 42, 68, 96, 132, 168, 206, 244,
                width - 248, width - 210, width - 172, width - 134, width - 98, width - 70, width - 44, width - 20
        };
        int[] widths = {8, 11, 7, 10, 8, 12, 7, 9, 9, 7, 12, 8, 10, 7, 11, 8};

        for (int i = 0; i < xPositions.length; i++) {
            int x = xPositions[i];
            if (x < 0 || x > width) {
                continue;
            }
            if (centerObstructionWidth > 0
                    && x > centerObstructionX + 12
                    && x < centerObstructionX + centerObstructionWidth - 12) {
                continue;
            }
            int stalkW = widths[i];
            g2.setColor(BAMBOO_STALK);
            g2.fillRect(x, 14, stalkW, floorY - 14);

            g2.setColor(BAMBOO_JOINT);
            int nodeSpacing = 52 + (i % 3) * 14;
            for (int y = 14 + nodeSpacing; y < floorY - 10; y += nodeSpacing) {
                g2.fillRect(x - 1, y, stalkW + 2, 3);
            }
        }
    }

    public void playPlayerMove(Move move) {
        Objects.requireNonNull(move, "move");
        String animation = animationFor(move);
        boolean opponentShouldBeHurt =
                move instanceof BasicAttack || move instanceof SpecialAttack;
        startAnimation("player", animation,
                opponentShouldBeHurt ? "hurt" : null);
    }

    public ImageIcon moveIcon(Move move) {
        Objects.requireNonNull(move, "move");
        String animation = animationFor(move);
        String iconAnimation = "specialAttack".equals(animation)
                && !characterSpriteSheets.containsKey("player")
                && playerMoveFrames == null ? "attack" : animation;
        return loadSprite("player", iconAnimation, 1);
    }

    public void playPlayerHurt() {
        startAnimation("player", "hurt", null);
    }

    public void playOpponentAttack() {
        startAnimation("player", "hurt", "attack");
    }

    public void playOpponentMove(Move move) {
        Objects.requireNonNull(move, "move");
        boolean playerShouldBeHurt =
                move instanceof BasicAttack || move instanceof SpecialAttack;
        startAnimation("player", playerShouldBeHurt ? "hurt" : "idle",
                animationFor(move));
    }

    public void setIdle() {
        if (animationsStopped) {
            return;
        }
        animationTimer.stop();
        animationTimer.setDelay(ANIMATION_FRAME_DELAY);
        animationStep = 0;
        opponentIdleFrame = 0;
        currentPlayerAnimation = "idle";
        currentOpponentAnimation = null;
        specialAttackOverlay.setVisible(false);
        playerSprite.setVisible(true);
        setSprite(playerSprite, "player", "idle", 1);
        setSprite(opponentSprite, opponentFolderName, "idle", 1);
        if (hasGeneratedIdleAnimation("player")
                || hasGeneratedIdleAnimation(opponentFolderName)) {
            animationTimer.setDelay(GENERATED_SPRITE_FRAME_DELAY);
            animationTimer.start();
        }
    }

    public void stopAnimations() {
        animationsStopped = true;
        animationTimer.stop();
        characterSpriteSheets.clear();
        fallbackSpriteIcons.clear();
        playerMoveFrames = null;
        specialAttackFrames.clear();
        playerSprite.setIcon(null);
        opponentSprite.setIcon(null);
        specialAttackOverlay.setFrame(null);
    }

    private void startAnimation(String playerFolder, String playerAnimation,
                                String opponentAnimation) {
        if (animationsStopped) {
            return;
        }
        animationTimer.stop();
        animationStep = 0;
        advanceAnimation(playerFolder, playerAnimation, opponentAnimation);
        boolean usingFullSpecialAnimation = "specialAttack".equals(playerAnimation)
                && !characterSpriteSheets.containsKey("player")
                && playerMoveFrames == null && !specialAttackFrames.isEmpty();
        animationTimer.setDelay(usingFullSpecialAnimation
                ? SPECIAL_ATTACK_FRAME_DELAY : animationFrameDelay());
        animationTimer.start();
    }

    private String currentPlayerAnimation;
    private String currentOpponentAnimation;

    private void advanceAnimation(String playerFolder, String playerAnimation,
                                  String opponentAnimation) {
        currentPlayerAnimation = playerAnimation;
        currentOpponentAnimation = opponentAnimation;
        if ("specialAttack".equals(playerAnimation)
                && !characterSpriteSheets.containsKey("player")
                && playerMoveFrames == null) {
            if (specialAttackFrames.isEmpty()) {
                specialAttackOverlay.setVisible(false);
                playerSprite.setVisible(true);
                playerSprite.setIcon(loadSprite("player", "attack", 1));
            } else {
                playerSprite.setVisible(false);
                specialAttackOverlay.setFrame(specialAttackFrames.get(0));
                specialAttackOverlay.setVisible(true);
            }
            if (opponentAnimation != null) {
                setSprite(opponentSprite, opponentFolderName, opponentAnimation, 1);
            } else {
                setSprite(opponentSprite, opponentFolderName, "idle", 1);
            }
            return;
        }
        specialAttackOverlay.setVisible(false);
        playerSprite.setVisible(true);
        setSprite(playerSprite, playerFolder, playerAnimation, 1);
        if (opponentAnimation != null) {
            setSprite(opponentSprite, opponentFolderName, opponentAnimation, 1);
        } else {
            setSprite(opponentSprite, opponentFolderName, "idle", 1);
        }
    }

    private void advanceAnimation() {
        if (animationsStopped) {
            return;
        }
        if ("idle".equals(currentPlayerAnimation) && currentOpponentAnimation == null) {
            if (!hasGeneratedIdleAnimation("player")
                    && !hasGeneratedIdleAnimation(opponentFolderName)) {
                setIdle();
                return;
            }
            animationStep = (animationStep + 1) % GENERATED_SPRITE_COLUMNS;
            if (hasGeneratedIdleAnimation("player")) {
                setSprite(playerSprite, "player", "idle", animationStep + 1);
            }
            advanceOpponentIdleFrame();
            return;
        }

        animationStep++;
        if ("specialAttack".equals(currentPlayerAnimation)
                && !characterSpriteSheets.containsKey("player")
                && playerMoveFrames == null && !specialAttackFrames.isEmpty()) {
            if (animationStep >= specialAttackFrames.size()) {
                setIdle();
                return;
            }
            specialAttackOverlay.setFrame(specialAttackFrames.get(animationStep));
            return;
        }
        if (animationStep >= actionFrameCount()) {
            setIdle();
            return;
        }
        setSprite(playerSprite, "player", currentPlayerAnimation, animationStep + 1);
        if (currentOpponentAnimation != null) {
            setSprite(opponentSprite, opponentFolderName, currentOpponentAnimation,
                    animationStep + 1);
        } else {
            advanceOpponentIdleFrame();
        }
    }

    private void advanceOpponentIdleFrame() {
        opponentIdleFrame++;
        if (hasGeneratedIdleAnimation(opponentFolderName)) {
            opponentIdleFrame %= GENERATED_SPRITE_COLUMNS;
            setSprite(opponentSprite, opponentFolderName, "idle", opponentIdleFrame + 1);
        } else {
            setSprite(opponentSprite, opponentFolderName, "idle",
                    Math.floorMod(opponentIdleFrame, 2) + 1);
        }
    }

    private void setSprite(JLabel label, String character, String animation, int frame) {
        label.setIcon(loadSprite(character, animation, frame));
    }

    private ImageIcon loadSprite(String character, String animation, int frame) {
        int row = spriteSheetRow(animation);
        ImageIcon[][] sheet = characterSpriteSheets.get(character);
        if (sheet != null && row >= 0) {
            int column = Math.max(0, Math.min(GENERATED_SPRITE_COLUMNS - 1, frame - 1));
            return sheet[row][column];
        }
        int legacyRow = legacyPlayerSpriteSheetRow(animation);
        if ("player".equals(character) && playerMoveFrames != null && legacyRow >= 0) {
            int column = Math.floorMod(frame - 1, PLAYER_SPRITE_FRAME_COUNT);
            return playerMoveFrames[legacyRow][column];
        }
        String assetAnimation = "basicAttack".equals(animation) ? "attack" : animation;
        int assetFrame = Math.floorMod(frame - 1, 2) + 1;
        String resourcePath = "/images/sprites/" + character + "/" + assetAnimation
                + "/" + assetAnimation + "_" + assetFrame + ".png";
        ImageIcon cached = fallbackSpriteIcons.get(resourcePath);
        if (cached != null) {
            return cached;
        }
        URL resource = getClass().getResource(resourcePath);
        ImageIcon raw = resource != null
                ? new ImageIcon(resource)
                : new ImageIcon("assets" + resourcePath);
        if (raw.getIconWidth() > 0 && raw.getIconHeight() > 0 && raw.getIconHeight() < 150) {
            double scale = 165.0 / raw.getIconHeight();
            int scaledW = (int) Math.round(raw.getIconWidth() * scale);
            int scaledH = (int) Math.round(raw.getIconHeight() * scale);
            Image scaled = raw.getImage().getScaledInstance(scaledW, scaledH, Image.SCALE_DEFAULT);
            raw = new ImageIcon(scaled);
        }
        fallbackSpriteIcons.put(resourcePath, raw);
        return raw;
    }

    private int spriteSheetRow(String animation) {
        if (animation == null) {
            return -1;
        }
        switch (animation) {
            case "idle":
                return 0;
            case "basicAttack":
                return 1;
            case "attack":
                return 2;
            case "specialAttack":
                return 3;
            case "shield":
                return 4;
            case "heal":
                return 5;
            case "buff":
                return 6;
            case "debuff":
                return 7;
            case "hurt":
                return 8;
            default:
                return -1;
        }
    }

    private int legacyPlayerSpriteSheetRow(String animation) {
        switch (animation) {
            case "basicAttack":
            case "attack":
                return 0;
            case "specialAttack":
                return 1;
            case "shield":
                return 2;
            case "heal":
                return 3;
            case "buff":
                return 4;
            case "debuff":
                return 5;
            default:
                return -1;
        }
    }

    private int actionFrameCount() {
        int playerRow = spriteSheetRow(currentPlayerAnimation);
        int playerFrames = characterSpriteSheets.containsKey("player") && playerRow >= 0
                ? GENERATED_SPRITE_COLUMNS
                : legacyPlayerSpriteSheetRow(currentPlayerAnimation) >= 0
                        && playerMoveFrames != null
                        ? PLAYER_SPRITE_FRAME_COUNT : 6;
        int opponentRow = spriteSheetRow(currentOpponentAnimation);
        int opponentFrames = characterSpriteSheets.containsKey(opponentFolderName)
                && opponentRow >= 0
                ? GENERATED_SPRITE_COLUMNS : 6;
        return Math.max(playerFrames, opponentFrames);
    }

    private int animationFrameDelay() {
        if (hasGeneratedAnimation("player", currentPlayerAnimation)
                || hasGeneratedAnimation(opponentFolderName, currentOpponentAnimation)
                || ("idle".equals(currentPlayerAnimation)
                        && currentOpponentAnimation == null
                        && (hasGeneratedIdleAnimation("player")
                                || hasGeneratedIdleAnimation(opponentFolderName)))) {
            return GENERATED_SPRITE_FRAME_DELAY;
        }
        return ANIMATION_FRAME_DELAY;
    }

    private boolean hasGeneratedAnimation(String character, String animation) {
        return animation != null
                && characterSpriteSheets.containsKey(character)
                && spriteSheetRow(animation) >= 0;
    }

    private boolean hasGeneratedIdleAnimation(String character) {
        return hasGeneratedAnimation(character, "idle");
    }

    private String animationFor(Move move) {
        if (move instanceof BasicAttack) {
            return "basicAttack";
        }
        if (move instanceof SpecialAttack) {
            return "specialAttack";
        }
        if (move instanceof Heal) {
            return "heal";
        }
        if (move instanceof Shield) {
            return "shield";
        }
        if (move instanceof Buff) {
            return "buff";
        }
        if (move instanceof Debuff) {
            return "debuff";
        }
        throw new IllegalArgumentException("Unsupported move type: "
                + move.getClass().getName());
    }

    private void preloadCharacterSpriteSheet(String character) {
        SwingWorker<BufferedImage[][], Void> loader =
                new SwingWorker<BufferedImage[][], Void>() {
                    @Override
                    protected BufferedImage[][] doInBackground() throws IOException {
                        return loadCharacterSpriteSheet(character);
                    }

                    @Override
                    protected void done() {
                        final BufferedImage[][] frames;
                        try {
                            frames = get();
                        } catch (InterruptedException exception) {
                            Thread.currentThread().interrupt();
                            throw new IllegalStateException(
                                    "Interrupted while loading the " + character
                                            + " sprite sheet.",
                                    exception);
                        } catch (ExecutionException exception) {
                            throw new IllegalStateException(
                                    "Unable to load the " + character + " sprite sheet.",
                                    exception.getCause());
                        }
                        if (frames == null || animationsStopped) {
                            return;
                        }
                        ImageIcon[][] icons =
                                new ImageIcon[GENERATED_SPRITE_ROWS][GENERATED_SPRITE_COLUMNS];
                        for (int row = 0; row < GENERATED_SPRITE_ROWS; row++) {
                            for (int column = 0; column < GENERATED_SPRITE_COLUMNS; column++) {
                                icons[row][column] = new ImageIcon(frames[row][column]);
                            }
                        }
                        characterSpriteSheets.put(character, icons);
                        refreshCharacterSprites(character);
                    }
                };
        loader.execute();
    }

    private boolean hasGeneratedSpriteSheet(String character) {
        String fileName = character + "_spritesheet_2560x1440.png";
        String[] resourcePaths = {
            "/images/sprites/" + character + "/" + fileName,
            "/images/sprites/" + fileName
        };
        for (String resourcePath : resourcePaths) {
            if (getClass().getResource(resourcePath) != null
                    || new File("assets" + resourcePath).isFile()) {
                return true;
            }
        }
        return false;
    }

    private BufferedImage[][] loadCharacterSpriteSheet(String character) throws IOException {
        String fileName = character + "_spritesheet_2560x1440.png";
        String[] resourcePaths = {
            "/images/sprites/" + character + "/" + fileName,
            "/images/sprites/" + fileName
        };
        URL resource = null;
        File file = null;
        for (String resourcePath : resourcePaths) {
            URL candidateResource = getClass().getResource(resourcePath);
            File candidateFile = new File("assets" + resourcePath);
            if (candidateResource != null || candidateFile.isFile()) {
                resource = candidateResource;
                file = candidateFile;
                break;
            }
        }
        if (resource == null && file == null) {
            return null;
        }
        BufferedImage sheet = resource == null
                ? ImageIO.read(file)
                : ImageIO.read(resource);
        int expectedWidth = GENERATED_SPRITE_FRAME_SIZE * GENERATED_SPRITE_COLUMNS;
        int expectedHeight = GENERATED_SPRITE_FRAME_SIZE * GENERATED_SPRITE_ROWS;
        if (sheet == null || sheet.getWidth() != expectedWidth
                || sheet.getHeight() != expectedHeight) {
            throw new IOException(character + " sprite sheet must be "
                    + expectedWidth + "x" + expectedHeight + " pixels.");
        }

        BufferedImage[][] frames =
                new BufferedImage[GENERATED_SPRITE_ROWS][GENERATED_SPRITE_COLUMNS];
        for (int row = 0; row < GENERATED_SPRITE_ROWS; row++) {
            for (int column = 0; column < GENERATED_SPRITE_COLUMNS; column++) {
                BufferedImage source = sheet.getSubimage(
                        column * GENERATED_SPRITE_FRAME_SIZE,
                        row * GENERATED_SPRITE_FRAME_SIZE,
                        GENERATED_SPRITE_FRAME_SIZE,
                        GENERATED_SPRITE_FRAME_SIZE);
                frames[row][column] = scaleGeneratedSprite(source);
            }
        }
        sheet.flush();
        return frames;
    }

    private BufferedImage scaleGeneratedSprite(BufferedImage source) {
        BufferedImage scaled = new BufferedImage(
                GENERATED_SPRITE_DISPLAY_SIZE,
                GENERATED_SPRITE_DISPLAY_SIZE,
                BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = scaled.createGraphics();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            graphics.drawImage(source, 0, 0,
                    GENERATED_SPRITE_DISPLAY_SIZE,
                    GENERATED_SPRITE_DISPLAY_SIZE,
                    null);
        } finally {
            graphics.dispose();
        }
        return scaled;
    }

    private void refreshCharacterSprites(String character) {
        if (animationsStopped) {
            return;
        }
        if ("player".equals(character)) {
            specialAttackOverlay.setVisible(false);
            playerSprite.setVisible(true);
            setSprite(playerSprite, "player", currentPlayerAnimation,
                    animationStep + 1);
        } else if (character.equals(opponentFolderName)) {
            String animation = currentOpponentAnimation == null
                    ? "idle" : currentOpponentAnimation;
            setSprite(opponentSprite, opponentFolderName, animation, animationStep + 1);
        }

        if (animationTimer.isRunning()) {
            animationTimer.setDelay(animationFrameDelay());
        } else if ("idle".equals(currentPlayerAnimation)
                && currentOpponentAnimation == null
                && (hasGeneratedIdleAnimation("player")
                        || hasGeneratedIdleAnimation(opponentFolderName))) {
            animationStep = 0;
            animationTimer.setDelay(GENERATED_SPRITE_FRAME_DELAY);
            animationTimer.start();
        }
    }

    private void preloadSpecialAttackFrames() {
        SwingWorker<List<BufferedImage>, Void> loader =
                new SwingWorker<List<BufferedImage>, Void>() {
                    @Override
                    protected List<BufferedImage> doInBackground() throws IOException {
                        return loadSpecialAttackFrames();
                    }

                    @Override
                    protected void done() {
                        try {
                            List<BufferedImage> frames = get();
                            if (animationsStopped) {
                                return;
                            }
                            specialAttackFrames.addAll(frames);
                        } catch (InterruptedException exception) {
                            Thread.currentThread().interrupt();
                            throw new IllegalStateException(
                                    "Interrupted while loading special attack frames.",
                                    exception);
                        } catch (ExecutionException exception) {
                            throw new IllegalStateException(
                                    "Unable to load the special attack animation.",
                                    exception.getCause());
                        }
                        if ("specialAttack".equals(currentPlayerAnimation)
                                && !animationsStopped
                                && !characterSpriteSheets.containsKey("player")
                                && playerMoveFrames == null
                                && !specialAttackFrames.isEmpty()) {
                            animationStep = 0;
                            playerSprite.setVisible(false);
                            specialAttackOverlay.setFrame(specialAttackFrames.get(0));
                            specialAttackOverlay.setVisible(true);
                            animationTimer.setDelay(SPECIAL_ATTACK_FRAME_DELAY);
                            animationTimer.start();
                        }
                    }
                };
        loader.execute();
    }

    private void preloadPlayerMoveFrames() {
        SwingWorker<BufferedImage[][], Void> loader =
                new SwingWorker<BufferedImage[][], Void>() {
                    @Override
                    protected BufferedImage[][] doInBackground() throws IOException {
                        return loadPlayerMoveFrames();
                    }

                    @Override
                    protected void done() {
                        try {
                            BufferedImage[][] frames = get();
                            if (animationsStopped) {
                                return;
                            }
                            if (frames == null) {
                                return;
                            }
                            playerMoveFrames =
                                    new ImageIcon[PLAYER_SPRITE_FRAME_COUNT]
                                            [PLAYER_SPRITE_FRAME_COUNT];
                            for (int row = 0; row < PLAYER_SPRITE_FRAME_COUNT; row++) {
                                for (int column = 0; column < PLAYER_SPRITE_FRAME_COUNT; column++) {
                                    playerMoveFrames[row][column] =
                                            new ImageIcon(frames[row][column]);
                                }
                            }
                        } catch (InterruptedException exception) {
                            Thread.currentThread().interrupt();
                            throw new IllegalStateException(
                                    "Interrupted while loading the player sprite sheet.",
                                    exception);
                        } catch (ExecutionException exception) {
                            throw new IllegalStateException(
                                    "Unable to load the player sprite sheet.",
                                    exception.getCause());
                        }
                        refreshCharacterSprites("player");
                    }
                };
        loader.execute();
    }

    private BufferedImage[][] loadPlayerMoveFrames() throws IOException {
        String resourcePath =
                "/images/sprites/player/apprentice_samurai_spritesheet.png";
        URL resource = getClass().getResource(resourcePath);
        File file = new File("assets" + resourcePath);
        if (resource == null && !file.isFile()) {
            return null;
        }
        BufferedImage sheet = resource == null ? ImageIO.read(file) : ImageIO.read(resource);
        if (sheet == null
                || sheet.getWidth() != PLAYER_SPRITE_FRAME_SIZE * PLAYER_SPRITE_FRAME_COUNT
                || sheet.getHeight() != PLAYER_SPRITE_FRAME_SIZE * PLAYER_SPRITE_FRAME_COUNT) {
            throw new IOException("Player sprite sheet must be a 384x384 image.");
        }

        BufferedImage[][] frames =
                new BufferedImage[PLAYER_SPRITE_FRAME_COUNT][PLAYER_SPRITE_FRAME_COUNT];
        for (int row = 0; row < PLAYER_SPRITE_FRAME_COUNT; row++) {
            for (int column = 0; column < PLAYER_SPRITE_FRAME_COUNT; column++) {
                BufferedImage frame = sheet.getSubimage(
                        column * PLAYER_SPRITE_FRAME_SIZE,
                        row * PLAYER_SPRITE_FRAME_SIZE,
                        PLAYER_SPRITE_FRAME_SIZE,
                        PLAYER_SPRITE_FRAME_SIZE);
                frames[row][column] = scalePixelArt(frame);
            }
        }
        sheet.flush();
        return frames;
    }

    private BufferedImage scalePixelArt(BufferedImage source) {
        int scaledSize = PLAYER_SPRITE_FRAME_SIZE * PLAYER_SPRITE_SCALE;
        BufferedImage scaled = new BufferedImage(
                scaledSize, scaledSize, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = scaled.createGraphics();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            graphics.drawImage(source, 0, 0, scaledSize, scaledSize, null);
        } finally {
            graphics.dispose();
        }
        return scaled;
    }

    private List<BufferedImage> loadSpecialAttackFrames() throws IOException {
        List<BufferedImage> frames = new ArrayList<>(SPECIAL_ATTACK_FRAME_COUNT);
        for (int frame = 1; frame <= SPECIAL_ATTACK_FRAME_COUNT; frame++) {
            String resourcePath = String.format(Locale.ROOT,
                    "/images/sprites/player/specialAttack/ezgif-frame-%03d.png", frame);
            URL resource = getClass().getResource(resourcePath);
            File file = new File("assets" + resourcePath);
            if (resource == null && !file.isFile()) {
                if (frame == 1) {
                    return frames;
                }
                throw new IOException("Missing special attack frame " + frame + ".");
            }
            BufferedImage source = resource == null ? ImageIO.read(file) : ImageIO.read(resource);
            if (source == null) {
                throw new IOException("Unable to decode special attack frame " + frame + ".");
            }
            BufferedImage transparentFrame = removeLightBackground(source);
            BufferedImage scaledFrame = new BufferedImage(
                    SPECIAL_ATTACK_FRAME_WIDTH, SPECIAL_ATTACK_FRAME_HEIGHT,
                    BufferedImage.TYPE_INT_ARGB);
            Graphics2D graphics = scaledFrame.createGraphics();
            try {
                graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                        RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                graphics.drawImage(transparentFrame, 0, 0,
                        SPECIAL_ATTACK_FRAME_WIDTH, SPECIAL_ATTACK_FRAME_HEIGHT, null);
            } finally {
                graphics.dispose();
                source.flush();
                transparentFrame.flush();
            }
            frames.add(scaledFrame);
        }
        return frames;
    }

    private BufferedImage removeLightBackground(BufferedImage source) {
        int width = source.getWidth();
        int height = source.getHeight();
        int[] pixels = source.getRGB(0, 0, width, height, null, 0, width);
        int[] backgroundQueue = new int[pixels.length];
        int queueEnd = 0;

        for (int x = 0; x < width; x++) {
            queueEnd = addBackgroundPixel(x, pixels, backgroundQueue, queueEnd);
            queueEnd = addBackgroundPixel((height - 1) * width + x,
                    pixels, backgroundQueue, queueEnd);
        }
        for (int y = 1; y < height - 1; y++) {
            queueEnd = addBackgroundPixel(y * width, pixels, backgroundQueue, queueEnd);
            queueEnd = addBackgroundPixel(y * width + width - 1,
                    pixels, backgroundQueue, queueEnd);
        }

        int queueStart = 0;
        while (queueStart < queueEnd) {
            int index = backgroundQueue[queueStart++];
            int x = index % width;
            int y = index / width;
            for (int offsetY = -1; offsetY <= 1; offsetY++) {
                int neighborY = y + offsetY;
                if (neighborY < 0 || neighborY >= height) {
                    continue;
                }
                for (int offsetX = -1; offsetX <= 1; offsetX++) {
                    int neighborX = x + offsetX;
                    if ((offsetX == 0 && offsetY == 0)
                            || neighborX < 0 || neighborX >= width) {
                        continue;
                    }
                    queueEnd = addBackgroundPixel(
                            neighborY * width + neighborX,
                            pixels, backgroundQueue, queueEnd);
                }
            }
        }

        BufferedImage result = new BufferedImage(
                width, height, BufferedImage.TYPE_INT_ARGB);
        result.setRGB(0, 0, width, height, pixels, 0, width);
        return result;
    }

    private int addBackgroundPixel(int index, int[] pixels, int[] queue, int queueEnd) {
        int pixel = pixels[index];
        if ((pixel >>> 24) == 0 || !isLightBackground(pixel)) {
            return queueEnd;
        }
        pixels[index] = pixel & 0x00ffffff;
        queue[queueEnd] = index;
        return queueEnd + 1;
    }

    private boolean isLightBackground(int pixel) {
        int red = (pixel >>> 16) & 0xff;
        int green = (pixel >>> 8) & 0xff;
        int blue = pixel & 0xff;
        int minimum = Math.min(red, Math.min(green, blue));
        int maximum = Math.max(red, Math.max(green, blue));
        return minimum >= 230 && maximum - minimum <= 28;
    }

    private final class SpecialAttackOverlay extends JPanel {
        private BufferedImage frame;

        private void setFrame(BufferedImage frame) {
            this.frame = frame;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            if (frame == null || getWidth() <= 0 || getHeight() <= 0) {
                return;
            }

            double scale = Math.min(getWidth() / (double) frame.getWidth(),
                    getHeight() / (double) frame.getHeight());
            int width = (int) Math.round(frame.getWidth() * scale);
            int height = (int) Math.round(frame.getHeight() * scale);
            int x = (getWidth() - width) / 2 - width / 4;
            int y = (getHeight() - height) / 2;
            graphics.drawImage(frame, x, y, width, height, this);
        }
    }
}