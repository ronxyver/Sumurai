// OWNER: Ron Xyver Atienza
package com.sumurai.model;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Objects;

public final class MathProblem {
    private static final BigInteger TEN = BigInteger.TEN;
    private static final String DECIMAL_ANSWER_PATTERN = "[+-]?(?:\\d+(?:\\.\\d*)?|\\.\\d+)";

    private final ProblemType problemType;
    private final int leftOperand;
    private final int rightOperand;
    private final OperationType operation;
    private final int correctAnswer;
    private final String prompt;
    private final String correctTextAnswer;

    public MathProblem(int leftOperand, int rightOperand, OperationType operation) {
        this.operation = Objects.requireNonNull(operation, "operation");
        this.problemType = ProblemType.fromOperation(operation);
        this.leftOperand = leftOperand;
        this.rightOperand = rightOperand;
        this.correctAnswer = operation.calculate(leftOperand, rightOperand);
        this.prompt = leftOperand + " " + operation.getSymbol() + " " + rightOperand + " = ?";
        this.correctTextAnswer = Integer.toString(correctAnswer);
    }

    private MathProblem(ProblemType problemType, String prompt, String correctTextAnswer) {
        this.problemType = Objects.requireNonNull(problemType, "problemType");
        this.leftOperand = 0;
        this.rightOperand = 0;
        this.operation = null;
        this.correctAnswer = 0;
        this.prompt = Objects.requireNonNull(prompt, "prompt");
        this.correctTextAnswer = Objects.requireNonNull(correctTextAnswer, "correctTextAnswer");
    }

    public static MathProblem comparison(int left, int right) {
        String answer = left < right ? "<" : left > right ? ">" : "=";
        return new MathProblem(ProblemType.NUMERICAL_COMPARISON,
                "Compare " + left + " __ " + right,
                answer);
    }

    public static MathProblem fractionSimplification(int numerator, int denominator) {
        if (numerator <= 0 || denominator <= 0) {
            throw new IllegalArgumentException("Fraction terms must be positive.");
        }
        int divisor = greatestCommonDivisor(numerator, denominator);
        if (divisor <= 1) {
            throw new IllegalArgumentException("Fraction must not already be simplified.");
        }
        String answer = (numerator / divisor) + "/" + (denominator / divisor);
        return new MathProblem(ProblemType.FRACTION_SIMPLIFICATION,
                "Simplify " + numerator + "/" + denominator,
                answer);
    }

    public static MathProblem fractionToDecimal(int numerator, int denominator) {
        if (numerator <= 0 || denominator <= 0) {
            throw new IllegalArgumentException("Fraction terms must be positive.");
        }
        String answer;
        try {
            answer = new BigDecimal(BigInteger.valueOf(numerator))
                    .divide(new BigDecimal(BigInteger.valueOf(denominator)))
                    .stripTrailingZeros()
                    .toPlainString();
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException(
                    "Fraction must have an exact terminating decimal.", exception);
        }
        return new MathProblem(ProblemType.FRACTION_TO_DECIMAL,
                "Convert " + numerator + "/" + denominator + " to decimal",
                answer);
    }

    public static MathProblem decimalToFraction(String decimal) {
        String value = requireDecimal(decimal);
        BigDecimal decimalValue = new BigDecimal(value);
        if (decimalValue.signum() <= 0) {
            throw new IllegalArgumentException("Decimal must be positive.");
        }
        BigInteger numerator = decimalValue.unscaledValue();
        BigInteger denominator;
        if (decimalValue.scale() < 0) {
            numerator = numerator.multiply(TEN.pow(-decimalValue.scale()));
            denominator = BigInteger.ONE;
        } else {
            denominator = TEN.pow(decimalValue.scale());
        }
        BigInteger divisor = numerator.gcd(denominator);
        String answer = numerator.divide(divisor) + "/" + denominator.divide(divisor);
        return new MathProblem(ProblemType.DECIMAL_TO_FRACTION,
                "Convert " + value + " to fraction",
                answer);
    }

    public ProblemType getProblemType() {
        return problemType;
    }

    public int getLeftOperand() {
        ensureArithmeticProblem();
        return leftOperand;
    }

    public int getRightOperand() {
        ensureArithmeticProblem();
        return rightOperand;
    }

    public OperationType getOperation() {
        ensureArithmeticProblem();
        return operation;
    }

    public String getPrompt() {
        return prompt;
    }

    public boolean isCorrect(int answer) {
        return isCorrect(Integer.toString(answer));
    }

    public boolean isCorrect(String answer) {
        try {
            validateAnswer(answer);
            String value = answer.trim();
            switch (problemType) {
                case ADDITION:
                case SUBTRACTION:
                case MULTIPLICATION:
                case DIVISION:
                    return Integer.parseInt(value) == correctAnswer;
                case NUMERICAL_COMPARISON:
                    return correctTextAnswer.equals(value);
                case FRACTION_SIMPLIFICATION:
                case DECIMAL_TO_FRACTION:
                    Fraction fraction = parseFraction(value);
                    return fraction.numerator.gcd(fraction.denominator).equals(BigInteger.ONE)
                            && correctTextAnswer.equals(fraction.toString());
                case FRACTION_TO_DECIMAL:
                    return new BigDecimal(value)
                            .compareTo(new BigDecimal(correctTextAnswer)) == 0;
                default:
                    throw new AssertionError(problemType);
            }
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    public void validateAnswer(String answer) {
        if (answer == null || answer.trim().isEmpty()) {
            throw new IllegalArgumentException("Answer is required.");
        }
        String value = answer.trim();
        switch (problemType) {
            case ADDITION:
            case SUBTRACTION:
            case MULTIPLICATION:
            case DIVISION:
                try {
                    Integer.parseInt(value);
                } catch (NumberFormatException exception) {
                    throw new IllegalArgumentException(
                            "Enter a whole-number answer.", exception);
                }
                break;
            case NUMERICAL_COMPARISON:
                if (!"<".equals(value) && !">".equals(value) && !"=".equals(value)) {
                    throw new IllegalArgumentException("Enter <, >, or =.");
                }
                break;
            case FRACTION_SIMPLIFICATION:
            case DECIMAL_TO_FRACTION:
                parseFraction(value);
                break;
            case FRACTION_TO_DECIMAL:
                requireDecimal(value);
                break;
            default:
                throw new AssertionError(problemType);
        }
    }

    public int getCorrectAnswer() {
        ensureArithmeticProblem();
        return correctAnswer;
    }

    private void ensureArithmeticProblem() {
        if (!problemType.isArithmetic()) {
            throw new IllegalStateException("This problem does not use integer arithmetic operands.");
        }
    }

    private static String requireDecimal(String decimal) {
        if (decimal == null || !decimal.trim().matches(DECIMAL_ANSWER_PATTERN)) {
            throw new IllegalArgumentException("Enter a decimal number.");
        }
        return decimal.trim();
    }

    private static Fraction parseFraction(String value) {
        String[] parts = value.split("/", -1);
        if (parts.length != 2) {
            throw new IllegalArgumentException("Enter a fraction as numerator/denominator.");
        }
        try {
            BigInteger numerator = new BigInteger(parts[0].trim());
            BigInteger denominator = new BigInteger(parts[1].trim());
            if (denominator.signum() <= 0) {
                throw new IllegalArgumentException("Fraction denominator must be positive.");
            }
            return new Fraction(numerator, denominator);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    "Enter a fraction as numerator/denominator.", exception);
        }
    }

    private static int greatestCommonDivisor(int left, int right) {
        int a = left;
        int b = right;
        while (b != 0) {
            int remainder = a % b;
            a = b;
            b = remainder;
        }
        return a;
    }

    private static final class Fraction {
        private final BigInteger numerator;
        private final BigInteger denominator;

        private Fraction(BigInteger numerator, BigInteger denominator) {
            this.numerator = numerator;
            this.denominator = denominator;
        }

        @Override
        public String toString() {
            return numerator + "/" + denominator;
        }
    }
}
