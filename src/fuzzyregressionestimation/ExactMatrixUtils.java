<<<<<<< HEAD
=======

>>>>>>> 11b352ecec4cb4254b269a98cbed8fbc4ad68c5b
package fuzzyregressionestimation;

import java.math.BigInteger;

public class ExactMatrixUtils {

    public static boolean isSingular(double[][] A) {
<<<<<<< HEAD
        int n = A.length;

        if (n == 0) {
            throw new IllegalArgumentException("Matrix must not be empty.");
=======

        int n = A.length;

        if (n == 0) {
            throw new IllegalArgumentException(
                    "Matrix must not be empty.");
>>>>>>> 11b352ecec4cb4254b269a98cbed8fbc4ad68c5b
        }

        BigInteger[][] M = new BigInteger[n][n];

        // Convert entries to exact integers.
        // The input data have two decimal places.
        for (int i = 0; i < n; i++) {

            if (A[i].length != n) {
<<<<<<< HEAD
                throw new IllegalArgumentException("Matrix must be square.");
=======
                throw new IllegalArgumentException(
                        "Matrix must be square.");
>>>>>>> 11b352ecec4cb4254b269a98cbed8fbc4ad68c5b
            }

            for (int j = 0; j < n; j++) {

                double scaledValue = A[i][j] * 100.0;
                long integerValue = Math.round(scaledValue);

                if (!Double.isFinite(scaledValue)
                        || Math.abs(scaledValue - integerValue) > 1e-4) {
<<<<<<< HEAD
=======

>>>>>>> 11b352ecec4cb4254b269a98cbed8fbc4ad68c5b
                    throw new IllegalArgumentException(
                            "Value is not compatible with two-decimal precision: "
                            + A[i][j]);
                }

                M[i][j] = BigInteger.valueOf(integerValue);
            }
        }

<<<<<<< HEAD
        // Bareiss fraction-free elimination
=======
        // Bareiss fraction-free elimination.
>>>>>>> 11b352ecec4cb4254b269a98cbed8fbc4ad68c5b
        BigInteger previousPivot = BigInteger.ONE;

        for (int k = 0; k < n - 1; k++) {

            int pivotRow = k;

            while (pivotRow < n
                    && M[pivotRow][k].signum() == 0) {
                pivotRow++;
            }

            if (pivotRow == n) {
                return true;
            }

            if (pivotRow != k) {
                BigInteger[] temp = M[k];
                M[k] = M[pivotRow];
                M[pivotRow] = temp;
            }

            BigInteger pivot = M[k][k];

            for (int i = k + 1; i < n; i++) {

                for (int j = k + 1; j < n; j++) {

                    BigInteger numerator =
                            M[i][j].multiply(pivot)
                            .subtract(M[i][k].multiply(M[k][j]));

                    BigInteger[] division =
                            numerator.divideAndRemainder(previousPivot);

                    if (division[1].signum() != 0) {
                        throw new ArithmeticException(
                                "Non-exact division in Bareiss elimination.");
                    }

                    M[i][j] = division[0];
                }

                M[i][k] = BigInteger.ZERO;
            }

            previousPivot = pivot;
        }

        return M[n - 1][n - 1].signum() == 0;
    }
<<<<<<< HEAD
=======

    /**
     * Tests whether all rows of a rectangular matrix are
     * linearly independent using exact integer arithmetic.
     *
     * Returns true if the matrix has full row rank.
     *
     * The matrix may have fewer rows than columns.
     */
    public static boolean hasFullRowRank(double[][] A) {

        int rows = A.length;

        if (rows == 0) {
            throw new IllegalArgumentException(
                    "Matrix must not be empty.");
        }

        int columns = A[0].length;

        if (columns == 0 || rows > columns) {
            throw new IllegalArgumentException(
                    "Invalid matrix dimensions for full row rank.");
        }

        BigInteger[][] M = new BigInteger[rows][columns];

        // Convert entries to exact integers.
        for (int i = 0; i < rows; i++) {

            if (A[i].length != columns) {
                throw new IllegalArgumentException(
                        "Matrix rows must have equal lengths.");
            }

            for (int j = 0; j < columns; j++) {

                double scaledValue = A[i][j] * 100.0;
                long integerValue = Math.round(scaledValue);

                if (!Double.isFinite(scaledValue)
                        || Math.abs(scaledValue - integerValue) > 1e-4) {

                    throw new IllegalArgumentException(
                            "Value is not compatible with two-decimal precision: "
                            + A[i][j]);
                }

                M[i][j] = BigInteger.valueOf(integerValue);
            }
        }

        int rank = 0;

        for (int col = 0;
                col < columns && rank < rows;
                col++) {

            // Find a nonzero pivot.
            int pivotRow = rank;

            while (pivotRow < rows
                    && M[pivotRow][col].signum() == 0) {
                pivotRow++;
            }

            if (pivotRow == rows) {
                continue;
            }

            // Swap rows if necessary.
            if (pivotRow != rank) {
                BigInteger[] temp = M[rank];
                M[rank] = M[pivotRow];
                M[pivotRow] = temp;
            }

            BigInteger pivot = M[rank][col];

            // Eliminate entries below the pivot.
            for (int i = rank + 1; i < rows; i++) {

                BigInteger factor = M[i][col];

                if (factor.signum() == 0) {
                    continue;
                }

                for (int j = col + 1; j < columns; j++) {

                    M[i][j] =
                            M[i][j].multiply(pivot)
                            .subtract(M[rank][j].multiply(factor));
                }

                M[i][col] = BigInteger.ZERO;

                // Reduce the row by its GCD.
                // This is an exact nonzero row scaling.
                BigInteger gcd = BigInteger.ZERO;

                for (int j = col + 1; j < columns; j++) {
                    gcd = gcd.gcd(M[i][j].abs());
                }

                if (gcd.compareTo(BigInteger.ONE) > 0) {

                    for (int j = col + 1; j < columns; j++) {
                        M[i][j] = M[i][j].divide(gcd);
                    }
                }
            }

            rank++;
        }

        return rank == rows;
    }
>>>>>>> 11b352ecec4cb4254b269a98cbed8fbc4ad68c5b
}
