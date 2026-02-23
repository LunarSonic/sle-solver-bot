package com.lunarsonic.sle_solver_bot.domain.dto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResultForGaussianMethod {
    private double[] x;
    private double[] residual;
    private double determinant;
    private double[][] triangleMatrix;
    private double[] changedB;

    public ResultForGaussianMethod(int size) {
        x = new double[size];
        residual = new double[size];
    }
}
