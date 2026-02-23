package com.lunarsonic.sle_solver_bot.domain.utility;

import com.lunarsonic.sle_solver_bot.domain.model.Matrix;

import org.springframework.stereotype.Component;

@Component
public class MatrixParser {
    public Matrix parse(String[] lines, int n) throws Exception {
        if (lines.length != n) {
            throw new Exception("Количество строк должно быть равно " + n);
        }
        Matrix matrix = new Matrix(n);
        for (int i = 0; i < n; i++) {
            String[] tokens = lines[i].trim().split("\\s+");
            if (tokens.length != n + 1) {
                throw new Exception("Строка " + (i+1) + " должна содержать " + (n+1) + " чисел");
            }
            for (int j = 0; j < n; j++) {
                matrix.getA()[i][j] = Double.parseDouble(tokens[j]);
            }
            matrix.getB()[i] = Double.parseDouble(tokens[n]);
        }
        return matrix;
    }

    public String formatMatrix(Matrix matrix, int precision) {
        StringBuilder sb = new StringBuilder();
        String fmt = "%." + precision + "f";
        int n = matrix.getSize();
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                sb.append(String.format(fmt + " ", matrix.getA()[i][j]));
            }
            sb.append("| ").append(String.format(fmt, matrix.getB()[i])).append("\n");
        }
        return sb.toString();
    }
}
