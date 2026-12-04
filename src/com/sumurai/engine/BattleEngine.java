// OWNER: Ron Xyver Atienza
package com.sumurai.engine;

import com.sumurai.model.Apprentice;
import com.sumurai.model.BattleOutcome;
import com.sumurai.model.BasicAttack;
import com.sumurai.model.Buff;
import com.sumurai.model.Debuff;
import com.sumurai.model.Emperor;
import com.sumurai.model.GameCharacter;
import com.sumurai.model.Heal;
import com.sumurai.model.InvalidAnswerException;
import com.sumurai.model.MathProblem;
import com.sumurai.model.Move;
import com.sumurai.model.Opponent;
import com.sumurai.model.Player;
import com.sumurai.model.Ronin;
import com.sumurai.model.Shield;
import com.sumurai.model.Shogun;
import com.sumurai.model.SpecialAttack;
import com.sumurai.model.UserProfile;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;

public final class BattleEngine {
    private static final int SLOWEST_OPPONENT_MOVE_INTERVAL_MS = 10_000;
    private static final int FASTEST_OPPONENT_MOVE_INTERVAL_MS = 5_000;
    private static final long SPECIAL_ATTACK_COOLDOWN_NANOS = 2_000_000_000L;
    private static final long HEAL_SHIELD_COOLDOWN_NANOS = 15_000_000_000L;
    private static final long STATUS_MOVE_COOLDOWN_NANOS = 5_000_000_000L;
    private static final List<Move> OPPONENT_MOVES = Collections.unmodifiableList(
            Arrays.<Move>asList(
                    new BasicAttack(12),
                    new SpecialAttack(22),
                    new Heal(18),
                    new Shield(15),
                    new Buff(5, 3),
                    new Debuff(4, 3)));

    private final ProblemGenerator problemGenerator;
    private final Random opponentMoveRandom;
    private final Map<Class<? extends Move>, Long> moveCooldownUntilNanos =
            new HashMap<Class<? extends Move>, Long>();
    private Player player;
    private Opponent opponent;
    private MathProblem currentProblem;
    private BattleOutcome outcome = BattleOutcome.IN_PROGRESS;
    private int turns;
    private int bonusDamage;
    private int bonusDamageTurns;
    private int opponentBonusDamage;
    private int opponentBonusDamageTurns;
    private int reducedOpponentDamage;
    private int reducedOpponentDamageTurns;
    private int reducedPlayerDamage;
    private int reducedPlayerDamageTurns;
    private int battleLevel = 1;
    private boolean levelScaledQuestions;
    private boolean progressionBattle;
    private boolean battleRecorded;
    private long problemStartedAtNanos;

    public BattleEngine(ProblemGenerator problemGenerator) {
        this(problemGenerator, new Random());
    }

    public BattleEngine(ProblemGenerator problemGenerator, Random opponentMoveRandom) {
        this.problemGenerator = Objects.requireNonNull(problemGenerator, "problemGenerator");
        this.opponentMoveRandom = Objects.requireNonNull(opponentMoveRandom, "opponentMoveRandom");
    }

    public static Opponent createOpponentForLevel(int level) {
        if (level < 1 || level > UserProfile.MAX_JOURNEY_STAGE) {
            throw new IllegalArgumentException("Level must be between 1 and "
                    + UserProfile.MAX_JOURNEY_STAGE + ".");
        }
        if (level <= 25) {
            return new Apprentice();
        }
        if (level <= 60) {
            return new Ronin();
        }
        if (level <= 80) {
            return new Shogun();
        }
        return new Emperor();
    }

    public static List<Move> createStandardMoves() {
        return Collections.unmodifiableList(Arrays.<Move>asList(
                new BasicAttack(12),
                new SpecialAttack(22),
                new Shield(15),
                new Heal(18),
                new Buff(5, 3),
                new Debuff(4, 3)));
    }

    public MathProblem startBattle(Player player, Opponent opponent) {
        return startBattle(player, opponent, 1, false, false);
    }

    public MathProblem startBattle(Player player, Opponent opponent, int level) {
        return startBattle(player, opponent, level, true, true);
    }

    public MathProblem startPracticeBattle(Player player, Opponent opponent, int level) {
        return startBattle(player, opponent, level, false, true);
    }

    /** Replaces the unanswered problem without consuming a turn or recording an answer. */
    public MathProblem requestNewProblem() {
        ensureBattleActive();
        currentProblem = generateNextProblem();
        problemStartedAtNanos = System.nanoTime();
        return currentProblem;
    }

    /** Returns the opponent's repeat interval for the current battle level. */
    public int getOpponentMoveIntervalMillis() {
        double progress = (battleLevel - 1.0) / (UserProfile.MAX_JOURNEY_STAGE - 1.0);
        return (int) Math.round(SLOWEST_OPPONENT_MOVE_INTERVAL_MS
                - progress * (SLOWEST_OPPONENT_MOVE_INTERVAL_MS
                - FASTEST_OPPONENT_MOVE_INTERVAL_MS));
    }

    /** Selects and applies one random opponent move. */
    public Move performOpponentMove() {
        ensureBattleActive();
        Move move = OPPONENT_MOVES.get(opponentMoveRandom.nextInt(OPPONENT_MOVES.size()));
        if (move instanceof BasicAttack || move instanceof SpecialAttack) {
            opponentAttack(move);
        } else if (move instanceof Heal) {
            opponent.heal(move.getPower());
        } else if (move instanceof Shield) {
            opponent.addShield(move.getPower());
        } else if (move instanceof Buff) {
            Buff buff = (Buff) move;
            opponentBonusDamage = buff.getMagnitude();
            opponentBonusDamageTurns = buff.getRemainingTurns();
        } else if (move instanceof Debuff) {
            Debuff debuff = (Debuff) move;
            reducedPlayerDamage = debuff.getMagnitude();
            reducedPlayerDamageTurns = debuff.getRemainingTurns();
        } else {
            throw new IllegalArgumentException("Unsupported opponent move type: "
                    + move.getClass().getName());
        }

        if (!player.isAlive()) {
            finish(BattleOutcome.OPPONENT_WON);
        }
        return move;
    }

    private MathProblem startBattle(Player player, Opponent opponent, int level,
                                    boolean progressionBattle, boolean levelScaledQuestions) {
        if (level < 1 || level > UserProfile.MAX_JOURNEY_STAGE) {
            throw new IllegalArgumentException("Level must be between 1 and "
                    + UserProfile.MAX_JOURNEY_STAGE + ".");
        }
        this.player = Objects.requireNonNull(player, "player");
        this.opponent = Objects.requireNonNull(opponent, "opponent");
        if (level > player.getProfile().getHighestUnlockedStage()) {
            throw new IllegalArgumentException("That stage is locked.");
        }
        this.opponent.resetForBattle();
        this.battleLevel = level;
        this.progressionBattle = progressionBattle;
        this.levelScaledQuestions = levelScaledQuestions;
        this.turns = 0;
        this.bonusDamage = 0;
        this.bonusDamageTurns = 0;
        this.opponentBonusDamage = 0;
        this.opponentBonusDamageTurns = 0;
        this.reducedOpponentDamage = 0;
        this.reducedOpponentDamageTurns = 0;
        this.reducedPlayerDamage = 0;
        this.reducedPlayerDamageTurns = 0;
        this.moveCooldownUntilNanos.clear();
        this.battleRecorded = false;
        this.outcome = BattleOutcome.IN_PROGRESS;
        this.currentProblem = generateNextProblem();
        this.problemStartedAtNanos = System.nanoTime();
        return currentProblem;
    }

    public BattleOutcome submitAnswer(String answer, Move move) throws InvalidAnswerException {
        ensureBattleActive();
        Objects.requireNonNull(move, "move");
        validateMove(move);
        if (!isMoveReady(move)) {
            throw new IllegalStateException(move.getName() + " is on cooldown.");
        }
        try {
            currentProblem.validateAnswer(answer);
        } catch (IllegalArgumentException exception) {
            throw new InvalidAnswerException(exception.getMessage(), exception);
        }

        turns++;
        boolean correct = currentProblem.isCorrect(answer);
        long answerTimeMillis = Math.max(1,
                (System.nanoTime() - problemStartedAtNanos) / 1_000_000L);
        player.getProfile().getStats().recordAnswer(correct, answerTimeMillis);
        if (correct) {
            applyMove(move);
        }
        startMoveCooldown(move);

        if (!player.isAlive()) {
            finish(BattleOutcome.OPPONENT_WON);
        } else if (!opponent.isAlive()) {
            finish(BattleOutcome.PLAYER_WON);
        } else {
            currentProblem = generateNextProblem();
            problemStartedAtNanos = System.nanoTime();
        }
        return outcome;
    }

    public BattleOutcome endBattleByTimeout() {
        ensureBattleActive();
        finish(BattleOutcome.OPPONENT_WON);
        return outcome;
    }

    public BattleOutcome endBattleByForfeit() {
        ensureBattleActive();
        finish(BattleOutcome.OPPONENT_WON);
        return outcome;
    }

    public MathProblem getCurrentProblem() {
        return currentProblem;
    }

    public Player getPlayer() {
        return player;
    }

    public Opponent getOpponent() {
        return opponent;
    }

    public BattleOutcome getOutcome() {
        return outcome;
    }

    public int getTurns() {
        return turns;
    }

    public boolean isMoveReady(Move move) {
        Objects.requireNonNull(move, "move");
        validateMove(move);
        long readyAtNanos = moveCooldownUntilNanos.containsKey(move.getClass())
                ? moveCooldownUntilNanos.get(move.getClass())
                : 0L;
        if (System.nanoTime() < readyAtNanos) {
            return false;
        }
        return !isMoveEffectActive(move);
    }

    public long getMoveCooldownRemainingMillis(Move move) {
        Objects.requireNonNull(move, "move");
        validateMove(move);
        long readyAtNanos = moveCooldownUntilNanos.containsKey(move.getClass())
                ? moveCooldownUntilNanos.get(move.getClass())
                : 0L;
        long remainingNanos = Math.max(0L, readyAtNanos - System.nanoTime());
        return (remainingNanos + 999_999L) / 1_000_000L;
    }

    public boolean isMoveEffectActive(Move move) {
        Objects.requireNonNull(move, "move");
        validateMove(move);
        if (move instanceof Buff) {
            return bonusDamageTurns > 0;
        }
        if (move instanceof Debuff) {
            return reducedOpponentDamageTurns > 0;
        }
        return false;
    }

    public int getPlayerBuffTurns() {
        return bonusDamageTurns;
    }

    public int getPlayerDebuffTurns() {
        return reducedPlayerDamageTurns;
    }

    public int getOpponentBuffTurns() {
        return opponentBonusDamageTurns;
    }

    public int getOpponentDebuffTurns() {
        return reducedOpponentDamageTurns;
    }

    private void applyMove(Move move) {
        if (move instanceof BasicAttack || move instanceof SpecialAttack) {
            long totalDamage = (long) move.getPower()
                    + (bonusDamageTurns > 0 ? bonusDamage : 0)
                    - (reducedPlayerDamageTurns > 0 ? reducedPlayerDamage : 0);
            int damage = (int) Math.max(1, Math.min(Integer.MAX_VALUE, totalDamage));
            opponent.takeDamage(damage);
            reduceBonusDuration();
            reducePlayerDebuffDuration();
        } else if (move instanceof Heal) {
            player.heal(move.getPower());
        } else if (move instanceof Shield) {
            player.addShield(move.getPower());
        } else if (move instanceof Buff) {
            Buff buff = (Buff) move;
            bonusDamage = buff.getMagnitude();
            bonusDamageTurns = buff.getRemainingTurns();
        } else if (move instanceof Debuff) {
            Debuff debuff = (Debuff) move;
            reducedOpponentDamage = debuff.getMagnitude();
            reducedOpponentDamageTurns = debuff.getRemainingTurns();
        } else {
            throw new IllegalArgumentException("Unsupported move type: " + move.getClass().getName());
        }
    }

    private void startMoveCooldown(Move move) {
        long cooldownNanos;
        if (move instanceof SpecialAttack) {
            cooldownNanos = SPECIAL_ATTACK_COOLDOWN_NANOS;
        } else if (move instanceof Heal || move instanceof Shield) {
            cooldownNanos = HEAL_SHIELD_COOLDOWN_NANOS;
        } else if (move instanceof Buff || move instanceof Debuff) {
            cooldownNanos = STATUS_MOVE_COOLDOWN_NANOS;
        } else {
            return;
        }
        moveCooldownUntilNanos.put(move.getClass(), System.nanoTime() + cooldownNanos);
    }

    private void opponentAttack(Move move) {
        long totalDamage = move.getPower()
                + (opponentBonusDamageTurns > 0 ? opponentBonusDamage : 0)
                - (reducedOpponentDamageTurns > 0 ? reducedOpponentDamage : 0);
        int damage = (int) Math.max(1, Math.min(Integer.MAX_VALUE, totalDamage));
        player.takeDamage(damage);
        reduceOpponentBuffDuration();
        reduceDebuffDuration();
    }

    private void reduceOpponentBuffDuration() {
        if (opponentBonusDamageTurns > 0 && --opponentBonusDamageTurns == 0) {
            opponentBonusDamage = 0;
        }
    }

    private void reducePlayerDebuffDuration() {
        if (reducedPlayerDamageTurns > 0 && --reducedPlayerDamageTurns == 0) {
            reducedPlayerDamage = 0;
        }
    }

    private void reduceDebuffDuration() {
        if (reducedOpponentDamageTurns > 0) {
            reducedOpponentDamageTurns--;
            if (reducedOpponentDamageTurns == 0) {
                reducedOpponentDamage = 0;
            }
        }
    }

    private void reduceBonusDuration() {
        if (bonusDamageTurns > 0 && --bonusDamageTurns == 0) {
            bonusDamage = 0;
        }
    }

    private MathProblem generateNextProblem() {
        return levelScaledQuestions
                ? problemGenerator.generateForLevel(battleLevel)
                : problemGenerator.generate(opponent.getDifficulty());
    }

    private void finish(BattleOutcome finalOutcome) {
        outcome = finalOutcome;
        if (!battleRecorded) {
            player.getProfile().getStats().recordBattle(finalOutcome);
            if (finalOutcome == BattleOutcome.PLAYER_WON) {
                player.getProfile().addExperience(25);
                if (progressionBattle) {
                    player.getProfile().recordStageVictory(battleLevel);
                }
            }
            battleRecorded = true;
        }
    }

    private void ensureBattleActive() {
        if (player == null || opponent == null || outcome != BattleOutcome.IN_PROGRESS) {
            throw new IllegalStateException("There is no active battle.");
        }
    }

    private void validateMove(Move move) {
        if (!(move instanceof BasicAttack)
                && !(move instanceof SpecialAttack)
                && !(move instanceof Heal)
                && !(move instanceof Shield)
                && !(move instanceof Buff)
                && !(move instanceof Debuff)) {
            throw new IllegalArgumentException("Unsupported move type: " + move.getClass().getName());
        }
    }
}
