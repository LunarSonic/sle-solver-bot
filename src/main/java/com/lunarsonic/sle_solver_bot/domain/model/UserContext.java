package com.lunarsonic.sle_solver_bot.domain.model;

import com.lunarsonic.sle_solver_bot.domain.enums.MatrixInputMode;
import com.lunarsonic.sle_solver_bot.domain.enums.SolveMode;
import com.lunarsonic.sle_solver_bot.domain.enums.UserState;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserContext {
    private UserState state = UserState.NOT_BEING_USED;
    private SolveMode solveMode = SolveMode.NONE;
    private MatrixInputMode matrixInputMode = MatrixInputMode.TEXT;
    private Matrix matrix;
    private Double epsilon;
    private int precision = 4;
}
