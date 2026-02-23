package com.lunarsonic.sle_solver_bot.domain.math;

import com.lunarsonic.sle_solver_bot.app.exceptions.SolverException;
import com.lunarsonic.sle_solver_bot.domain.model.Matrix;
import com.lunarsonic.sle_solver_bot.domain.dto.ResultForGaussianMethod;
import org.springframework.stereotype.Component;

@Component
public class GaussianEliminationMethod extends Solver {
    private static final double epsilon = 1e-10;

    public ResultForGaussianMethod solve(Matrix matrix) {
        int n = matrix.getSize();
        double[][] a = new double[n][n];
        double[] b = new double[n];

        for (int i = 0; i < n; i++) {
            System.arraycopy(matrix.getA()[i], 0, a[i], 0, n);
            b[i] = matrix.getB()[i];
        }
        int swapCount = forwardElimination(a, b, n);
        ResultForGaussianMethod resultForGaussianMethod = new ResultForGaussianMethod(n);

        resultForGaussianMethod.setTriangleMatrix(copyMatrix(a));
        resultForGaussianMethod.setChangedB(b.clone());

        resultForGaussianMethod.setDeterminant(calculateDeterminant(a, swapCount));
        if (Math.abs(resultForGaussianMethod.getDeterminant()) < epsilon) {
            throw new SolverException("детерминант матрицы равен 0");
        }
        double[] x = backSubstitution(a, b);
        resultForGaussianMethod.setX(x);
        resultForGaussianMethod.setResidual(calculateResiduals(matrix, x));
        return resultForGaussianMethod;
    }

    private int forwardElimination(double[][] a, double[] b, int n) {
        int swapCount = 0;
        for (int i = 0; i < n; i++) {
            if (Math.abs(a[i][i]) < epsilon) {
                swapRows(a, b, i, n);
                swapCount++;
            }
            for (int k = i+1; k < n; k++) {
                double c = a[k][i] / a[i][i];
                a[k][i] = 0;
                for (int j = i+1; j < n; j++) {
                    a[k][j] -= c * a[i][j];
                }
                b[k] = b[k] - c * b[i];
            }
        }
        return swapCount;
    }

    private void swapRows(double[][] a, double[] b, int currentStep, int n) {
        int foundRow = -1;
        for (int i = currentStep+1; i < n; i++) {
            if (Math.abs(a[i][currentStep]) >= epsilon) {
                foundRow = i;
                break;
            }
        }
        if (foundRow == -1) {
            throw new SolverException("матрица вырожденная => Невозможно исключить переменную в столбце");
        }
        double[] tempA = a[currentStep];
        a[currentStep] = a[foundRow];
        a[foundRow] = tempA;

        double tempB = b[currentStep];
        b[currentStep] = b[foundRow];
        b[foundRow] = tempB;
    }

    private double calculateDeterminant(double[][] a, int swapCount) {
        double determinant = 1.0;
        for (int i = 0; i < a.length; i++) {
            determinant *= a[i][i];
        }
        return (swapCount % 2 == 0) ? determinant : -determinant;
    }

    private double[] backSubstitution(double[][] a, double[] b) {
        int n = b.length;
        double[] x = new double[n];
        for (int i = n-1; i >= 0; i--) {
            double sum = 0;
            for (int j = i+1; j < n; j++) {
                sum += a[i][j] * x[j];
            }
            x[i] = (b[i] - sum) / a[i][i];
        }
        return x;
    }
}
