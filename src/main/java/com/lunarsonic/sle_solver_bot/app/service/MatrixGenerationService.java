package com.lunarsonic.sle_solver_bot.app.service;

import com.lunarsonic.sle_solver_bot.domain.model.Matrix;
import org.springframework.stereotype.Service;

@Service
public class MatrixGenerationService {
    public Matrix generateRandom() {
        int n = 1 + (int) (Math.random() * 5);
        Matrix matrix = new Matrix(n);
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                matrix.getA()[i][j] = Math.round((Math.random() * 20 - 10) * 100.0) / 100.0;
            }
        }
        for (int i = 0; i < n; i++) {
            matrix.getB()[i] = Math.round((Math.random() * 20 - 10) * 100.0) / 100.0;
        }
        return matrix;
    }
}
