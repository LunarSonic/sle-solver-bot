package com.lunarsonic.sle_solver_bot.telegram.commands.common;

import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.bots.AbsSender;

public abstract class AbstractCommand implements Command {
    protected Long extractChatId(Update update) {
        if (update.hasCallbackQuery()) {
            return update.getCallbackQuery().getMessage().getChatId();
        }
        return update.getMessage().getChatId();
    }

    protected void answerCallback(Update update, AbsSender sender) {
        if (update.hasCallbackQuery()) {
            try {
                sender.execute(AnswerCallbackQuery.builder()
                        .callbackQueryId(update.getCallbackQuery().getId())
                        .build());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    protected void answerCallback(Update update, AbsSender sender, String text) {
        if (update.hasCallbackQuery()) {
            try {
                sender.execute(AnswerCallbackQuery.builder()
                        .callbackQueryId(update.getCallbackQuery().getId())
                        .text(text)
                        .showAlert(false)
                        .build());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }
}
