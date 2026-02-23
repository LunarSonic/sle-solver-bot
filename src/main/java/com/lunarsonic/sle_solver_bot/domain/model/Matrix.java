package com.lunarsonic.sle_solver_bot.domain.model;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Matrix {
    private final int size;
    private final double[][] a;
    private final double[] b;

    public Matrix(int size) {
        if (size <= 0) {
            throw new IllegalArgumentException("Размер матрицы должен быть > 0");
        }
        this.size = size;
        a = new double[size][size];
        b = new double[size];
    }
}