package com.lunarsonic.sle_solver_bot.domain.utility;

import com.lunarsonic.sle_solver_bot.domain.dto.ResultForGaussianMethod;
import com.lunarsonic.sle_solver_bot.domain.dto.ResultForSimpleIterationMethod;
import org.springframework.stereotype.Component;

import java.text.MessageFormat;
import java.util.List;

@Component
public class ResultFormatter {
    public String formatGaussResult(ResultForGaussianMethod result, int precision) {
        StringBuilder sb = new StringBuilder();
        sb.append("Реализация метода Гаусса\n\n");
        formatTriangleMatrix(sb, result, precision);
        sb.append("\n");
        sb.append("Определитель: ").append(format(result.getDeterminant(), precision)).append("\n\n");
        formatVectorX(sb, result.getX(), precision);
        sb.append("\n");
        formatVectorR(sb, result.getResidual(), precision);
        return sb.toString();
    }

    public String formatSimpleIterationResult(ResultForSimpleIterationMethod result, int precision) {
        StringBuilder sb = new StringBuilder();
        sb.append("Реализация метода простых итераций\n\n");
        if (result.isWasPermuted()) {
            sb.append("Матрица после перестановки строк:\n");
            formatMatrixAfterPermutation(sb, result.getMatrixAfterPermutation(), precision);
            sb.append("\n");
        } else {
            sb.append("Диагональное преобладание исходной матрицы достигнуто\n\n");
        }
        List<double[]> iterations = result.getIterationVectors();
        int n = result.getX().length;
        int rows = iterations.size();
        String[][] table = new String[rows][n + 2];

        for (int k = 0; k < rows; k++) {
            table[k][0] = String.valueOf(k);
            double[] x_k = iterations.get(k);
            for (int i = 0; i < n; i++) {
                table[k][i + 1] = format(x_k[i], precision);
            }
            if (k == 0) {
                table[k][n + 1] = "-";
            } else {
                double maxDiff = 0;
                double[] prev = iterations.get(k - 1);
                for (int i = 0; i < n; i++) {
                    maxDiff = Math.max(maxDiff, Math.abs(x_k[i] - prev[i]));
                }
                table[k][n + 1] = format(maxDiff, precision);
            }
        }
        String[] headers = new String[n + 2];
        headers[0] = "k";
        for (int i = 0; i < n; i++) headers[i + 1] = "x" + (i + 1);
        headers[n + 1] = "max|Δx|";

        int[] colWidth = new int[n + 2];
        for (int j = 0; j < colWidth.length; j++) {
            colWidth[j] = headers[j].length();
            for (int i = 0; i < rows; i++) {
                colWidth[j] = Math.max(colWidth[j], table[i][j].length());
            }
            colWidth[j] += 2;
        }
        for (int j = 0; j < headers.length; j++) {
            sb.append(String.format("%" + colWidth[j] + "s", headers[j]));
        }
        sb.append("\n");

        int totalWidth = 0;
        for (int w : colWidth) totalWidth += w;
        sb.append("-".repeat(totalWidth)).append("\n");

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < colWidth.length; j++) {
                sb.append(String.format("%" + colWidth[j] + "s", table[i][j]));
            }
            sb.append("\n");
        }
        sb.append("\nИтоговое решение\n");
        formatVectorX(sb, result.getX(), precision);
        return sb.toString();
    }

    private void formatMatrixAfterPermutation(StringBuilder sb, double[][] matrix, int precision) {
        int width = Math.max(precision + 7, 10);
        String fmt = "%" + width + "s";
        for (double[] row : matrix) {
            for (double value : row) {
                sb.append(String.format(fmt, format(value, precision)));
            }
            sb.append("\n");
        }
    }

    private void formatTriangleMatrix(StringBuilder sb, ResultForGaussianMethod resultForGaussianMethod, int precision) {
        sb.append("Треугольная матрица:\n");
        int n = resultForGaussianMethod.getTriangleMatrix().length;
        for (int i = 0; i < n; i++) {
            for (double value: resultForGaussianMethod.getTriangleMatrix()[i]) {
                sb.append(format(value, precision)).append(" ");
            }
            sb.append("| ").append(format(resultForGaussianMethod.getChangedB()[i], precision)).append("\n");
        }
    }

    private void formatVectorX(StringBuilder sb, double[] x, int precision) {
        sb.append("Вектор неизвестных X:\n");
        for (int i = 0; i < x.length; i++) {
            sb.append("x[").append(i + 1).append("] = ").append(format(x[i], precision)).append("\n");
        }
    }

    private void formatVectorR(StringBuilder sb, double[] r, int precision) {
        sb.append("Вектор невязок R:\n");
        for (int i = 0; i < r.length; i++) {
            sb.append("r[").append(i + 1).append("] = ").append(format(r[i], precision)).append("\n");
        }
    }

    private String format(double value, int precision) {
        if (Math.abs(value) < Math.pow(10, -precision)) {
            return String.format(MessageFormat.format("%.{0}e", precision), value);
        }
        return String.format(MessageFormat.format("%.{0}f", precision), value);
    }
}
