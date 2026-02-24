package com.lunarsonic.sle_solver_bot.app.service;

import com.lunarsonic.sle_solver_bot.app.dto.SolveResult;
import com.lunarsonic.sle_solver_bot.app.exceptions.SolverException;
import com.lunarsonic.sle_solver_bot.app.session.UserSession;
import com.lunarsonic.sle_solver_bot.domain.enums.FlowEvent;
import com.lunarsonic.sle_solver_bot.domain.enums.SolveMode;
import com.lunarsonic.sle_solver_bot.domain.math.GaussianEliminationMethod;
import com.lunarsonic.sle_solver_bot.domain.math.SimpleIterationMethod;
import com.lunarsonic.sle_solver_bot.domain.dto.ResultForGaussianMethod;
import com.lunarsonic.sle_solver_bot.domain.dto.ResultForSimpleIterationMethod;
import com.lunarsonic.sle_solver_bot.domain.model.Matrix;
import com.lunarsonic.sle_solver_bot.domain.model.UserContext;
import com.lunarsonic.sle_solver_bot.domain.utility.ResultFormatter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SolverService {
    private final GaussianEliminationMethod gaussianEliminationMethod;
    private final SimpleIterationMethod simpleIterationMethod;
    private final UserSession session;
    private final ResultFormatter resultFormatter;
    private final FlowService flowService;

    private static final int MAX_ITERATIONS = 50;
    private static final int MAX_MESSAGE_LENGTH = 4096;

    public SolveResult solve(Long chatId) {
        UserContext ctx = session.get(chatId);
        String result;
        SolveMode mode = ctx.getSolveMode();
        switch (mode) {
            case SOLVE_GAUSSIAN -> result = solveWithGaussianEliminationMethod(chatId);
            case SOLVE_SIMPLE_ITERATION -> result = solveWithSimpleIteration(chatId);
            default -> throw new SolverException("Неизвестный режим решения");
        }
        flowService.handle(chatId, FlowEvent.SOLVE_SUCCESS);
        boolean asFile = result.length() > MAX_MESSAGE_LENGTH;
        String filename = generateFilename(mode);
        return new SolveResult(result, asFile, filename);
    }

    private String solveWithGaussianEliminationMethod(Long chatId) {
        Matrix matrix = requireMatrix(chatId);
        ResultForGaussianMethod result = gaussianEliminationMethod.solve(matrix);
        int precision = session.get(chatId).getPrecision();
        return resultFormatter.formatGaussResult(result, precision);
    }

    private String solveWithSimpleIteration(Long chatId) {
        Matrix matrix = requireMatrix(chatId);
        Double epsilon = requireEpsilon(chatId);
        ResultForSimpleIterationMethod result = simpleIterationMethod.solve(matrix, MAX_ITERATIONS, epsilon);
        int precision = session.get(chatId).getPrecision();
        return resultFormatter.formatSimpleIterationResult(result, precision);
    }

    private Matrix requireMatrix(Long chatId) {
        Matrix matrix = session.get(chatId).getMatrix();
        if (matrix == null) {
            throw new IllegalStateException("Матрица не введена");
        }
        return matrix;
    }

    private Double requireEpsilon(Long chatId) {
        Double epsilon = session.get(chatId).getEpsilon();
        if (epsilon == null) {
            throw new IllegalStateException("Точность ε не задана");
        }
        return epsilon;
    }

    private String generateFilename(SolveMode mode) {
        String methodName = mode == SolveMode.SOLVE_GAUSSIAN ? "gauss" : "iteration";
        long date = System.currentTimeMillis();
        return String.format("sle_result_%s%s.txt", methodName, date);
    }
}
