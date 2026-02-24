package com.lunarsonic.sle_solver_bot.telegram.utility;

import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.util.List;

@Component
public class MenuCreator {
    public InlineKeyboardMarkup createMainMenu() {
        return InlineKeyboardMarkup.builder()
                .keyboardRow(List.of(button("Ввести матрицу 📝", "keyboard_input")))
                .keyboardRow(List.of(button("Загрузить txt файл 📁", "file_input")))
                .keyboardRow(List.of(button("Сгенерировать матрицу", "random_matrix")))
                .keyboardRow(List.of(button("Справка 📚", "help")))
                .keyboardRow(List.of(button("Настройка точности знака 📌", "settings")))
                .build();
    }

    public InlineKeyboardMarkup createSolveMenu() {
        return InlineKeyboardMarkup.builder()
                .keyboardRow(List.of(button("Метод Гаусса", "solve_gauss")))
                .keyboardRow(List.of(button("Метод простых итераций", "solve_simple")))
                .keyboardRow(List.of(button("Сбросить матрицу", "reset_matrix")))
                .keyboardRow(List.of(button("Настройка точности знака 📌", "settings")))
                .keyboardRow(List.of(button("Главное меню 🏠", "menu")))
                .build();
    }

    public InlineKeyboardMarkup createSettingsMenu() {
        return InlineKeyboardMarkup.builder()
                .keyboardRow(List.of(button("4 знака", "precision_4")))
                .keyboardRow(List.of(button("6 знаков", "precision_6")))
                .keyboardRow(List.of(button("Главное меню 🏠", "menu")))
                .build();
    }

    private InlineKeyboardButton button(String text, String callback) {
        return InlineKeyboardButton.builder()
                .text(text)
                .callbackData(callback)
                .build();
    }
}
