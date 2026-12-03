// OWNER: Ron Xyver Atienza
package com.sumurai.model;

import java.util.Objects;

public enum ProblemType {
    ADDITION,
    SUBTRACTION,
    MULTIPLICATION,
    DIVISION,
    NUMERICAL_COMPARISON,
    FRACTION_SIMPLIFICATION,
    FRACTION_TO_DECIMAL,
    DECIMAL_TO_FRACTION;

    public static ProblemType fromOperation(OperationType operation) {
        Objects.requireNonNull(operation, "operation");
        switch (operation) {
            case ADD:
                return ADDITION;
            case SUBTRACT:
                return SUBTRACTION;
            case MULTIPLY:
                return MULTIPLICATION;
            case DIVIDE:
                return DIVISION;
            default:
                throw new AssertionError(operation);
        }
    }

    public boolean isArithmetic() {
        return this == ADDITION || this == SUBTRACTION
                || this == MULTIPLICATION || this == DIVISION;
    }
}
