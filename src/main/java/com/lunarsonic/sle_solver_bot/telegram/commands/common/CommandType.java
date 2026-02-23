package com.lunarsonic.sle_solver_bot.telegram.commands.common;

import lombok.Getter;

import java.util.List;

@Getter
public enum CommandType {
    FILE_INPUT("file_input"),
    KEYBOARD_INPUT("keyboard_input"),
    SOLVE_WITH_GAUSSIAN_METHOD("solve_gauss"),
    SOLVE_WITH_SIMPLE_ITERATION_METHOD("solve_simple"),
    RANDOM_MATRIX("random_matrix"),

    MENU("menu"),
    CANCEL("cancel"),
    RESET_MATRIX("reset_matrix"),
    SETTINGS("settings"),
    PRECISION_2("precision_2"),
    PRECISION_4("precision_4"),

    START("/start", "start"),
    HELP("/help", "help");
    private final List<String> names;
    private final String code;

    CommandType(String... names) {
        this.code = names[0];
        this.names = List.of(names);
    }
}
