package com.lunarsonic.sle_solver_bot.domain.math;

import com.lunarsonic.sle_solver_bot.app.exceptions.SolverException;
import com.lunarsonic.sle_solver_bot.domain.model.Matrix;
import com.lunarsonic.sle_solver_bot.domain.dto.ResultForSimpleIterationMethod;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Component
public class SimpleIterationMethod extends Solver {
    public ResultForSimpleIterationMethod solve(Matrix matrix, int maxIterations, double epsilon) {
        int n = matrix.getSize();
        double[][] aOriginal = matrix.getA();
        double[] bOriginal = matrix.getB();
        ResultForSimpleIterationMethod permutation = permuteMatrix(aOriginal, bOriginal);
        double[][] a = permutation.getMatrixAfterPermutation();
        double[] b = permutation.getBAfterPermutaion();
        for (int i = 0; i < n; i++) {
            if (Math.abs(a[i][i]) < 1e-12) {
                throw new SolverException("на главной диагонали в строке " + (i + 1) + " оказался ноль. Метод неприменим");
            }
        }
        if (!isDiagonallyDominant(a)) {
            throw new SolverException("невозможно достичь диагонального преобладания");
        }
        double[] prevX = new double[n];
        double[] curX = new double[n];

        List<double[]> iterationVectors = new ArrayList<>();
        List<double[]> errorVectors = new ArrayList<>();

        int iteration = 0;
        double norm = 0;

        while (iteration < maxIterations) {
            iteration++;
            for (int i = 0; i < n; i++) {
                double sum = 0;
                for (int j = 0; j < n; j++) {
                    if (j != i) {
                        sum += a[i][j] * prevX[j];
                    }
                }
                curX[i] = (b[i] - sum) / a[i][i];
            }
            double[] errorVector = new double[n];
            for (int i = 0; i < n; i++) {
                errorVector[i] = Math.abs(curX[i] - prevX[i]);
            }
            norm = calculateNorm(curX, prevX);
            iterationVectors.add(Arrays.copyOf(curX, n));
            errorVectors.add(errorVector);
            if (norm < epsilon) {
                break;
            }
            System.arraycopy(curX, 0, prevX, 0, n);
        }
        boolean isConverged = norm < epsilon;
        return new ResultForSimpleIterationMethod(curX, iteration, norm, isConverged, iterationVectors, errorVectors);
    }

    private ResultForSimpleIterationMethod permuteMatrix(double[][] a, double[] b) {
        int n = a.length;
        double[][] permutedA = new double[n][n];
        double[] permutedB = new double[n];
        boolean[] usedRows = new boolean[n];

        for (int i = 0; i < n; i++) {
            int bestRow = -1;
            double maxValue = -1;
            for (int row = 0; row < n; row++) {
                if (!usedRows[row] && Math.abs(a[row][i]) > maxValue) {
                    maxValue = Math.abs(a[row][i]);
                    bestRow = row;
                }
            }
            permutedA[i] = Arrays.copyOf(a[bestRow], n);
            permutedB[i] = b[bestRow];
            usedRows[bestRow] = true;
        }
        ResultForSimpleIterationMethod result = new ResultForSimpleIterationMethod(new double[n], 0, 0, false, new ArrayList<>(), new ArrayList<>());
        result.setWasPermuted(true);
        result.setMatrixAfterPermutation(permutedA);
        result.setBAfterPermutaion(permutedB);
        return result;
    }

    private boolean isDiagonallyDominant(double[][] a) {
        int n = a.length;
        boolean hasStrict = false;
        for (int i = 0; i < n; i++) {
            double sum = 0;
            for (int j = 0; j < n; j++) {
                if (i != j) sum += Math.abs(a[i][j]);
            }
            double diag = Math.abs(a[i][i]);
            if (diag < sum) return false;
            if (diag > sum) hasStrict = true;
        }
        return hasStrict;
    }

    private double calculateNorm(double[] x1, double[] x2) {
        double max = 0;
        for (int i = 0; i < x1.length; i++) {
            max = Math.max(max, Math.abs(x1[i] - x2[i]));
        }
        return max;
    }
}
