package com.lunarsonic.sle_solver_bot.app.service;

import com.lunarsonic.sle_solver_bot.app.session.UserSession;
import com.lunarsonic.sle_solver_bot.domain.model.Matrix;
import com.lunarsonic.sle_solver_bot.domain.model.UserContext;
import com.lunarsonic.sle_solver_bot.domain.enums.FlowEvent;
import com.lunarsonic.sle_solver_bot.domain.enums.MatrixInputMode;
import com.lunarsonic.sle_solver_bot.domain.enums.SolveMode;
import com.lunarsonic.sle_solver_bot.domain.enums.UserState;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FlowService {
    private final UserSession session;
    private final MatrixGenerationService matrixGenerationService;

    public void handle(Long chatId, FlowEvent event) {
        UserContext ctx = session.get(chatId);
        switch (event) {
            case CHANGE_PRECISION_6 -> {
                ctx.setPrecision(6);
                ctx.setState(ctx.getMatrix() != null ? UserState.MATRIX_IS_READY : UserState.NOT_BEING_USED);
            }
            case CHANGE_PRECISION_4 -> {
                ctx.setPrecision(4);
                ctx.setState(ctx.getMatrix() != null ? UserState.MATRIX_IS_READY : UserState.NOT_BEING_USED);
            }
            case ENTER_SETTINGS -> ctx.setState(UserState.SETTINGS_MENU);
            case MAIN_MENU -> {
                ctx.setState(UserState.NOT_BEING_USED);
                ctx.setMatrix(null);
                ctx.setEpsilon(null);
                ctx.setMatrixInputMode(null);
            }
            case CHOOSE_KEYBOARD_INPUT -> {
                ctx.setMatrixInputMode(MatrixInputMode.TEXT);
                ctx.setState(UserState.WAITING_FOR_MATRIX);
            }
            case CHOOSE_FILE_INPUT -> {
                ctx.setMatrixInputMode(MatrixInputMode.FILE);
                ctx.setState(UserState.WAITING_FOR_MATRIX);
            }
            case CHOOSE_SIMPLE_ITERATION -> {
                ctx.setSolveMode(SolveMode.SOLVE_SIMPLE_ITERATION);
                ctx.setState(ctx.getEpsilon() == null ? UserState.WAITING_FOR_EPSILON : UserState.MATRIX_IS_READY);
            }
            case CHOOSE_GAUSSIAN -> {
                ctx.setSolveMode(SolveMode.SOLVE_GAUSSIAN);
                ctx.setState(UserState.MATRIX_IS_READY);
            }
            case MATRIX_ENTERED ->
                ctx.setState(ctx.getSolveMode() == SolveMode.SOLVE_SIMPLE_ITERATION ? UserState.WAITING_FOR_EPSILON : UserState.MATRIX_IS_READY);
            case EPSILON_ENTERED -> ctx.setState(UserState.MATRIX_IS_READY);
            case RESET_MATRIX -> {
                session.clear(chatId);
                ctx.setState(UserState.NOT_BEING_USED);
            }
            case GENERATE_RANDOM_MATRIX -> {
                Matrix matrix = matrixGenerationService.generateRandom();
                ctx.setMatrixInputMode(MatrixInputMode.RANDOM);
                ctx.setMatrix(matrix);
                ctx.setState(ctx.getSolveMode() == SolveMode.SOLVE_SIMPLE_ITERATION ? UserState.WAITING_FOR_EPSILON : UserState.MATRIX_IS_READY);
            }
            case SOLVE_SUCCESS -> {
                ctx.setMatrixInputMode(null);
                ctx.setSolveMode(SolveMode.NONE);
                ctx.setState(UserState.MATRIX_IS_READY);
            }
            case SOLVE_ERROR -> {
                if (ctx.getSolveMode() == SolveMode.SOLVE_SIMPLE_ITERATION) {
                    ctx.setEpsilon(null);
                    ctx.setState(UserState.MATRIX_IS_READY);
                }
            }
        }
    }

    public boolean isReadyForSimpleIteration(Long chatId) {
        UserContext ctx = session.get(chatId);
        return ctx.getEpsilon() != null && ctx.getMatrix() != null;
    }
}
