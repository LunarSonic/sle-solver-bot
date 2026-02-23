package com.lunarsonic.sle_solver_bot.telegram.service;

import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.bots.AbsSender;

@Service
public class TelegramMessageService {
    public void send(AbsSender sender, Long chatId, String text) {
        try {
            SendMessage message = new SendMessage(chatId.toString(), text);
            message.setParseMode("HTML");
            sender.execute(message);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void send(AbsSender sender, Long chatId, String text, InlineKeyboardMarkup markup) {
        try {
            SendMessage message = new SendMessage(chatId.toString(), text);
            message.setParseMode("HTML");
            message.setReplyMarkup(markup);
            sender.execute(message);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
