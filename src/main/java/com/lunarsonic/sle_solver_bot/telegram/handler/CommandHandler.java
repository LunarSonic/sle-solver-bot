package com.lunarsonic.sle_solver_bot.telegram.handler;

import com.lunarsonic.sle_solver_bot.app.handler.InputHandler;
import com.lunarsonic.sle_solver_bot.domain.model.UserContext;
import com.lunarsonic.sle_solver_bot.domain.utility.MatrixParser;
import com.lunarsonic.sle_solver_bot.telegram.commands.common.Command;
import com.lunarsonic.sle_solver_bot.telegram.commands.common.CommandRegistry;
import com.lunarsonic.sle_solver_bot.app.service.NavigationService;
import com.lunarsonic.sle_solver_bot.app.session.UserSession;
import com.lunarsonic.sle_solver_bot.domain.enums.MatrixInputMode;
import com.lunarsonic.sle_solver_bot.domain.enums.UserState;
import com.lunarsonic.sle_solver_bot.telegram.service.TelegramMessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.bots.AbsSender;

@Component
@RequiredArgsConstructor
public class CommandHandler {
    private final UserSession session;
    private final InputHandler inputHandler;
    private final CommandRegistry commandRegistry;
    private final TelegramMessageService messageService;
    private final NavigationService navigationService;
    private final MatrixParser parser;

    public void execute(AbsSender sender, Update update) {
        if (update.hasCallbackQuery()) {
            handleCommand(sender, update);
            return;
        }
        if (!update.hasMessage()) return;
        if (update.getMessage().hasDocument()) {
            inputHandler.handleDocument(sender, update);
            return;
        }
        if (update.getMessage().hasText()) {
            String text = update.getMessage().getText();
            if (text.startsWith("/")) {
                handleCommand(sender, update);
            } else {
                inputHandler.handleText(sender, update);
            }
        }
    }

    private void render(AbsSender sender, Long chatId) {
        UserState state = session.get(chatId).getState();
        switch (state) {
            case NOT_BEING_USED -> navigationService.sendMainMenu(sender, chatId);
            case SETTINGS_MENU -> {
                int precision = session.get(chatId).getPrecision();
                navigationService.sendSettingsMenu(sender, chatId, precision);
            }
            case WAITING_FOR_EPSILON -> navigationService.sendEpsilon(sender, chatId);
            case WAITING_FOR_MATRIX -> {
                if (session.get(chatId).getMatrixInputMode() == MatrixInputMode.FILE) {
                    navigationService.sendMatrixFileHint(sender, chatId);
                } else {
                    navigationService.sendMatrixTextHint(sender, chatId);
                }
            }
            case MATRIX_IS_READY -> {
                UserContext ctx = session.get(chatId);
                if (ctx.getMatrixInputMode() == MatrixInputMode.RANDOM) {
                    messageService.send(sender, chatId, "Сгенерирована случайная матрица:\n" + parser.formatMatrix(ctx.getMatrix(), ctx.getPrecision()));
                    ctx.setMatrixInputMode(null);
                }
                navigationService.sendSolveMenu(sender, chatId);
            }
        }
    }

    private void handleCommand(AbsSender sender, Update update) {
        String commandName = extractCommand(update);
        if (commandName == null) return;
        Long chatId = update.hasCallbackQuery() ? update.getCallbackQuery().getMessage().getChatId() : update.getMessage().getChatId();
        Command command = commandRegistry.resolve(commandName);
        if (command == null) {
            messageService.send(sender, chatId, "Неизвестная команда");
            navigationService.sendMainMenu(sender, chatId);
            return;
        }
        command.execute(update, sender);
        render(sender, chatId);
    }

    private String extractCommand(Update update) {
        if (update.hasCallbackQuery()) {
            return update.getCallbackQuery().getData();
        }
        if (update.hasMessage()) {
            return update.getMessage().getText();
        }
        return null;
    }
}
