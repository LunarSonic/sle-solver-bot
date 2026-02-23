package com.lunarsonic.sle_solver_bot.app.service;

import com.lunarsonic.sle_solver_bot.app.session.UserSession;
import com.lunarsonic.sle_solver_bot.domain.model.Matrix;
import com.lunarsonic.sle_solver_bot.domain.utility.MatrixParser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MatrixInputService {
    private final MatrixParser parser;
    private final UserSession session;

    public void processMatrix(List<String> lines, Long chatId) throws Exception {
        if (lines.isEmpty() || lines.size() < 2) {
            throw new IllegalArgumentException("недостаточно данных");
        }
        int n;
        try {
            n = Integer.parseInt(lines.getFirst());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("размерность матрицы должна быть числом");
        }
        if (n <= 0 || n > 20) {
            throw new IllegalArgumentException("размерность матрицы должна быть от 1 до 20");
        }
        String[] matrixLines = lines.subList(1, lines.size()).toArray(new String[0]);
        Matrix matrix;
        try {
            matrix = parser.parse(matrixLines, n);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("в матрице должны быть только числа");
        }
        session.get(chatId).setMatrix(matrix);
    }
}
