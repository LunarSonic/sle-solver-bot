package com.lunarsonic.sle_solver_bot.domain.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ResultForSimpleIterationMethod {
    private double[] x;
    private int iterations;
    private double finalError;
    private boolean converged;
    private List<double[]> iterationVectors;
    private List<double[]> errorVectors;

    private boolean wasPermuted;
    private int permutationCount;
    private double[][] matrixAfterPermutation;
    private double[] bAfterPermutaion;

    public ResultForSimpleIterationMethod(double[] x, int iterations, double finalError, boolean converged, List<double[]> iterationVectors, List<double[]> errorVectors) {
        this.x = x;
        this.iterations = iterations;
        this.finalError = finalError;
        this.converged = converged;
        this.iterationVectors = iterationVectors;
        this.errorVectors = errorVectors;
    }
}
