package fuzzyregressionestimation;

import java.math.BigInteger;

public class ExactMatrixUtils {

    public static boolean isSingular(double[][] A) {
        int n = A.length;

        if (n == 0) {
            throw new IllegalArgumentException("Matrix must not be empty.");
        }

        BigInteger[][] M = new BigInteger[n][n];

        // Convert entries to exact integers.
        // The input data have two decimal places.
        for (int i = 0; i < n; i++) {

            if (A[i].length != n) {
                throw new IllegalArgumentException("Matrix must be square.");
            }

            for (int j = 0; j < n; j++) {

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

        // Bareiss fraction-free elimination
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
}
