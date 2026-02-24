package com.lunarsonic.sle_solver_bot.app.handler;

import com.lunarsonic.sle_solver_bot.app.dto.SolveResult;
import com.lunarsonic.sle_solver_bot.app.exceptions.SolverException;
import com.lunarsonic.sle_solver_bot.app.service.*;
import com.lunarsonic.sle_solver_bot.app.session.UserSession;
import com.lunarsonic.sle_solver_bot.domain.model.UserContext;
import com.lunarsonic.sle_solver_bot.domain.enums.FlowEvent;
import com.lunarsonic.sle_solver_bot.domain.enums.MatrixInputMode;
import com.lunarsonic.sle_solver_bot.domain.enums.UserState;
import com.lunarsonic.sle_solver_bot.telegram.service.SolveResultSender;
import com.lunarsonic.sle_solver_bot.telegram.service.TelegramFileService;
import com.lunarsonic.sle_solver_bot.telegram.service.TelegramMessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Document;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.bots.AbsSender;

import java.util.List;

@Component
@RequiredArgsConstructor
public class InputHandler {
    private final UserSession session;
    private final MatrixInputService matrixInputService;
    private final EpsilonInputService epsilonInputService;
    private final NavigationService navigationService;
    private final TelegramMessageService messageService;
    private final TelegramFileService fileService;
    private final FlowService flowService;
    private final SolverService solverService;
    private final SolveResultSender solveResultSender;

    public void handleText(AbsSender sender, Update update) {
        Long chatId = update.getMessage().getChatId();
        UserContext ctx = session.get(chatId);
        switch (ctx.getState()) {
            case WAITING_FOR_MATRIX -> {
                if (ctx.getMatrixInputMode() != MatrixInputMode.TEXT) {
                    messageService.send(sender, chatId, "Сейчас ожидается файл. Пожалуйста, отправьте txt файл");
                    return;
                }
                List<String> lines = List.of(update.getMessage().getText().split("\n"));
                handleMatrix(sender, ctx, chatId, lines);
            }
            case WAITING_FOR_EPSILON -> handleEpsilon(sender, update, chatId);
            case MATRIX_IS_READY -> {
                messageService.send(sender, chatId, "Я сейчас ожидаю команду из меню ниже");
                navigationService.sendSolveMenu(sender, chatId);
            }
            case SETTINGS_MENU -> {
                messageService.send(sender, chatId, "Сейчас открыты настройки. Вы можете выбрать точность кнопкой ниже");
                int precision = ctx.getPrecision();
                navigationService.sendSettingsMenu(sender, chatId, precision);
            }
            default -> {
                messageService.send(sender, chatId, "Я вас не понимаю, пожалуйста, выберите действие кнопкой ниже");
                navigationService.sendMainMenu(sender, chatId);
            }
        }
    }

    public void handleDocument(AbsSender sender, Update update) {
        Long chatId = update.getMessage().getChatId();
        UserContext ctx = session.get(chatId);
        if (ctx.getState() != UserState.WAITING_FOR_MATRIX || ctx.getMatrixInputMode() != MatrixInputMode.FILE) {
            messageService.send(sender, chatId, "Сначала выберите действие через меню");
            navigationService.sendMainMenu(sender, chatId);
        }
        try {
            Document document = update.getMessage().getDocument();
            if (!document.getFileName().endsWith(".txt")) {
                messageService.send(sender, chatId, "Поддерживаются только txt файлы! Прикрепите файл ещё раз");
                return;
            }
            List<String> lines = fileService.processLines(sender, document);
            handleMatrix(sender, ctx, chatId, lines);
        } catch (Exception e) {
            messageService.send(sender, chatId, "Ошибка обработки файла: " + e.getMessage());
        }
    }

    private void handleEpsilon(AbsSender sender, Update update, Long chatId) {
        try {
            epsilonInputService.processEpsilon(chatId, update.getMessage().getText());
            flowService.handle(chatId, FlowEvent.EPSILON_ENTERED);
            solveAndSendResult(sender, chatId);
            renderByState(sender, chatId);
        } catch (Exception e) {
            messageService.send(sender, chatId, "Ошибка: " + e.getMessage() + ". Попробуйте ещё раз (например, 0.01)");
        }
    }

    private void handleMatrix(AbsSender sender, UserContext ctx, Long chatId, List<String> lines) {
        try {
            matrixInputService.processMatrix(lines, chatId);
            messageService.send(sender, chatId, "Матрица успешно загружена");
            flowService.handle(chatId, FlowEvent.MATRIX_ENTERED);
            renderByState(sender, chatId);
        } catch (Exception e) {
            messageService.send(sender, chatId, "Ошибка: " + e.getMessage() + ". Попробуйте ещё раз");
            ctx.setState(UserState.WAITING_FOR_MATRIX);
        }
    }

    private void solveAndSendResult(AbsSender sender, Long chatId) {
        try {
            SolveResult result = solverService.solve(chatId);
            solveResultSender.send(sender, chatId, result);
            renderByState(sender, chatId);
        } catch (SolverException e) {
            flowService.handle(chatId, FlowEvent.SOLVE_ERROR);
            messageService.send(sender, chatId, "Ошибка при решении: " + e.getMessage());
            renderByState(sender, chatId);
        }
    }

    private void renderByState(AbsSender sender, Long chatId) {
        UserState state = session.get(chatId).getState();
        switch (state) {
            case WAITING_FOR_MATRIX -> navigationService.sendMatrixTextHint(sender, chatId);
            case WAITING_FOR_EPSILON -> navigationService.sendEpsilon(sender, chatId);
            case MATRIX_IS_READY -> navigationService.sendSolveMenu(sender, chatId);
            case NOT_BEING_USED -> navigationService.sendMainMenu(sender, chatId);
        }
    }
}
