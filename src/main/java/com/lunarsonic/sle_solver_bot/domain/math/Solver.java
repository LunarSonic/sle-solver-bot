package com.lunarsonic.sle_solver_bot.domain.math;

import com.lunarsonic.sle_solver_bot.domain.model.Matrix;

public abstract class Solver {
    protected double[][] copyMatrix(double[][] matrix) {
        double[][] copy = new double[matrix.length][];
        for (int i = 0; i < matrix.length; i++) {
            copy[i] = matrix[i].clone();
        }
        return copy;
    }

    protected double[] calculateResiduals(Matrix matrix, double[] x) {
        int n = matrix.getSize();
        double[] r = new double[n];
        for (int i = 0; i < n; i++) {
            double ax = 0;
            for (int j = 0; j < n; j++) {
                ax += matrix.getA()[i][j] * x[j];
            }
            r[i] = ax - matrix.getB()[i];
        }
        return r;
    }
}
