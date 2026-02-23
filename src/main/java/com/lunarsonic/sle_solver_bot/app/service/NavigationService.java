package com.lunarsonic.sle_solver_bot.app.service;

import com.lunarsonic.sle_solver_bot.telegram.service.TelegramMessageService;
import com.lunarsonic.sle_solver_bot.telegram.utility.MenuCreator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.bots.AbsSender;

@Service
@RequiredArgsConstructor
public class NavigationService {
    private final TelegramMessageService messageService;
    private final MenuCreator menuCreator;

    public void sendMainMenu(AbsSender sender, Long chatId) {
        InlineKeyboardMarkup markup = menuCreator.createMainMenu();
        messageService.send(sender, chatId, "Выберите действие в меню:", markup);
    }

    public void sendSolveMenu(AbsSender sender, Long chatId) {
        InlineKeyboardMarkup markup = menuCreator.createSolveMenu();
        messageService.send(sender, chatId, "Выберите следующее действие:", markup);
    }

    public void sendSettingsMenu(AbsSender sender, Long chatId, int precision) {
        InlineKeyboardMarkup markup = menuCreator.createSettingsMenu();
        messageService.send(sender, chatId, "Текущая точность: " + precision + " знака после запятой\n\nВы можете выбрать новую точность", markup);
    }

    public void sendEpsilon(AbsSender sender, Long chatId) {
        messageService.send(sender, chatId, "Введите точность ε (например, 0.01)");
    }

    public void sendMatrixFileHint(AbsSender sender, Long chatId) {
        messageService.send(sender, chatId, """
                        Отправьте txt файл с матрицей:
                        1 строка — размерность n
                        Далее n строк по n+1 чисел
                        """);
    }

    public void sendMatrixTextHint(AbsSender sender, Long chatId) {
        messageService.send(sender, chatId, """
                Введите матрицу одним сообщением
                
                Формат:
                Первая строка - размерность n
                Далее n строк по n+1 чисел
                
                Пример:
                3
                2 1 -1 8
                -3 -1 2 -11
                -2 1 2 -3
                """);
    }
}
