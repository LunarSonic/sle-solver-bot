package com.lunarsonic.sle_solver_bot.telegram.service;

import com.lunarsonic.sle_solver_bot.app.dto.SolveResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.bots.AbsSender;

@Service
@RequiredArgsConstructor
public class SolveResultSender {
    private final TelegramMessageService messageService;
    private final TelegramFileService fileService;

    public void send(AbsSender sender, Long chatId, SolveResult result) {
        if (result.shouldBeSentAsFile()) {
            fileService.sendAsFile(sender, chatId, result.content(), result.fileName());
        } else {
            messageService.send(sender, chatId, "<pre>" + result.content() + "</pre>");
        }
    }
}
