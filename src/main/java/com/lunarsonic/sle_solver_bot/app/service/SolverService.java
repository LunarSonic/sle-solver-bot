package com.lunarsonic.sle_solver_bot.app.service;

import com.lunarsonic.sle_solver_bot.app.exceptions.SolverException;
import com.lunarsonic.sle_solver_bot.app.session.UserSession;
import com.lunarsonic.sle_solver_bot.domain.math.GaussianEliminationMethod;
import com.lunarsonic.sle_solver_bot.domain.math.SimpleIterationMethod;
import com.lunarsonic.sle_solver_bot.domain.dto.ResultForGaussianMethod;
import com.lunarsonic.sle_solver_bot.domain.dto.ResultForSimpleIterationMethod;
import com.lunarsonic.sle_solver_bot.domain.model.Matrix;
import com.lunarsonic.sle_solver_bot.domain.model.UserContext;
import com.lunarsonic.sle_solver_bot.domain.enums.FlowEvent;
import com.lunarsonic.sle_solver_bot.domain.enums.SolveMode;
import com.lunarsonic.sle_solver_bot.domain.enums.UserState;
import com.lunarsonic.sle_solver_bot.domain.utility.ResultFormatter;
import com.lunarsonic.sle_solver_bot.telegram.service.TelegramMessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.bots.AbsSender;

@Service
@RequiredArgsConstructor
public class SolverService {
    private final GaussianEliminationMethod gaussianEliminationMethod;
    private final SimpleIterationMethod simpleIterationMethod;
    private final UserSession session;
    private final ResultFormatter resultFormatter;
    private final TelegramMessageService messageService;
    private final FlowService flowService;

    private static final int MAX_ITERATIONS = 50;

    public void solve(AbsSender sender, Long chatId) {
        UserContext ctx = session.get(chatId);
        if (ctx.getState() != UserState.MATRIX_IS_READY) {
            return;
        }
        try {
            if (ctx.getSolveMode() == SolveMode.SOLVE_SIMPLE_ITERATION) {
               solveWithSimpleIteration(sender, chatId);
            } else if (ctx.getSolveMode() == SolveMode.SOLVE_GAUSSIAN) {
                solveWithGaussianEliminationMethod(sender, chatId);
            }
            flowService.handle(chatId, FlowEvent.SOLVE_SUCCESS);
        } catch (SolverException e) {
            flowService.handle(chatId, FlowEvent.SOLVE_ERROR);
            messageService.send(sender, chatId, "Ошибка при решении: " + e.getMessage());
        }
    }

    private void solveWithSimpleIteration(AbsSender sender, Long chatId) {
        Matrix matrix = requireMatrix(chatId);
        Double epsilon = requireEpsilon(chatId);
        ResultForSimpleIterationMethod result = simpleIterationMethod.solve(matrix, MAX_ITERATIONS, epsilon);
        int precision = session.get(chatId).getPrecision();
        String formatted = "<pre>" + resultFormatter.formatSimpleIterationResult(result, precision) + "</pre>";
        messageService.send(sender, chatId, formatted);
    }

    private void solveWithGaussianEliminationMethod(AbsSender sender, Long chatId) {
        Matrix matrix = requireMatrix(chatId);
        ResultForGaussianMethod result = gaussianEliminationMethod.solve(matrix);
        int precision = session.get(chatId).getPrecision();
        String formatted = "<pre>" + resultFormatter.formatGaussResult(result, precision) + "</pre>";
        messageService.send(sender, chatId, formatted);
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
}
