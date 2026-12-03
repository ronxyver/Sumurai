// OWNER: Ron Xyver Atienza
package com.sumurai.engine;

import com.sumurai.model.Difficulty;
import com.sumurai.model.MathProblem;
import com.sumurai.model.OperationType;
import com.sumurai.model.ProblemType;
import com.sumurai.model.UserProfile;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Random;

public final class ProblemGenerator {
    private static final int MAX_MULTIPLICATION_ANSWER = 99;
    private static final int[] TERMINATING_DENOMINATORS = {
        2, 4, 5, 8, 10, 20, 25, 40, 50, 100
    };

    private final Random random;

    public ProblemGenerator() {
        this(new Random());
    }

    public ProblemGenerator(Random random) {
        this.random = Objects.requireNonNull(random, "random");
    }

    public MathProblem generate(Difficulty difficulty) {
        Objects.requireNonNull(difficulty, "difficulty");
        return generateWithMaximum(difficulty.getMaxOperand());
    }

    public MathProblem generateForLevel(int level) {
        if (level < 1 || level > UserProfile.MAX_JOURNEY_STAGE) {
            throw new IllegalArgumentException("Level must be between 1 and "
                    + UserProfile.MAX_JOURNEY_STAGE + ".");
        }
        return generateWithMaximum(level * 10);
    }

    private MathProblem generateWithMaximum(int max) {
        ProblemType problemType = ProblemType.values()[random.nextInt(ProblemType.values().length)];
        switch (problemType) {
            case ADDITION:
                return generateArithmetic(max, OperationType.ADD);
            case SUBTRACTION:
                return generateArithmetic(max, OperationType.SUBTRACT);
            case MULTIPLICATION:
                return generateArithmetic(max, OperationType.MULTIPLY);
            case DIVISION:
                return generateArithmetic(max, OperationType.DIVIDE);
            case NUMERICAL_COMPARISON:
                return MathProblem.comparison(randomOperand(max), randomOperand(max));
            case FRACTION_SIMPLIFICATION:
                return generateFractionSimplification(max);
            case FRACTION_TO_DECIMAL:
                return generateFractionToDecimal(max);
            case DECIMAL_TO_FRACTION:
                return generateDecimalToFraction(max);
            default:
                throw new AssertionError(problemType);
        }
    }

    private MathProblem generateArithmetic(int max, OperationType operation) {
        int left;
        int right;

        switch (operation) {
            case ADD:
                left = randomOperand(max);
                right = randomOperand(max);
                break;
            case SUBTRACT:
                left = randomOperand(max);
                right = random.nextInt(left + 1);
                break;
            case MULTIPLY:
                left = random.nextInt(Math.min(max, MAX_MULTIPLICATION_ANSWER)) + 1;
                right = random.nextInt(Math.min(max, MAX_MULTIPLICATION_ANSWER / left)) + 1;
                break;
            case DIVIDE:
                right = randomOperand(max);
                int quotient = random.nextInt(max / right) + 1;
                left = right * quotient;
                break;
            default:
                throw new AssertionError(operation);
        }

        return new MathProblem(left, right, operation);
    }

    private MathProblem generateFractionSimplification(int max) {
        int maxReducedDenominator = max / 2;
        int reducedDenominator = random.nextInt(maxReducedDenominator - 1) + 2;
        int reducedNumerator;
        do {
            reducedNumerator = random.nextInt(reducedDenominator - 1) + 1;
        } while (greatestCommonDivisor(reducedNumerator, reducedDenominator) != 1);

        int maxMultiplier = max / reducedDenominator;
        int multiplier = random.nextInt(maxMultiplier - 1) + 2;
        return MathProblem.fractionSimplification(
                reducedNumerator * multiplier,
                reducedDenominator * multiplier);
    }

    private MathProblem generateFractionToDecimal(int max) {
        int[] denominators = supportedDenominators(max);
        int denominator = denominators[random.nextInt(denominators.length)];
        int numerator = random.nextInt(denominator - 1) + 1;
        return MathProblem.fractionToDecimal(numerator, denominator);
    }

    private MathProblem generateDecimalToFraction(int max) {
        int decimalPlacesDenominator = max >= 100 && random.nextBoolean() ? 100 : 10;
        int numerator = random.nextInt(decimalPlacesDenominator - 1) + 1;
        String decimal = BigDecimal.valueOf(numerator)
                .divide(BigDecimal.valueOf(decimalPlacesDenominator))
                .stripTrailingZeros()
                .toPlainString();
        return MathProblem.decimalToFraction(decimal);
    }

    private int[] supportedDenominators(int max) {
        int count = 0;
        for (int denominator : TERMINATING_DENOMINATORS) {
            if (denominator <= max) {
                count++;
            }
        }
        int[] supported = new int[count];
        int index = 0;
        for (int denominator : TERMINATING_DENOMINATORS) {
            if (denominator <= max) {
                supported[index++] = denominator;
            }
        }
        return supported;
    }

    private int randomOperand(int max) {
        return random.nextInt(max) + 1;
    }

    private int greatestCommonDivisor(int left, int right) {
        int a = left;
        int b = right;
        while (b != 0) {
            int remainder = a % b;
            a = b;
            b = remainder;
        }
        return a;
    }
}
