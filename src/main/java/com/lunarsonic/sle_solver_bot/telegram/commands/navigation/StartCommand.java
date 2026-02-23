package com.lunarsonic.sle_solver_bot.telegram.commands.navigation;

import com.lunarsonic.sle_solver_bot.telegram.commands.common.AbstractCommand;
import com.lunarsonic.sle_solver_bot.telegram.commands.common.CommandType;
import com.lunarsonic.sle_solver_bot.telegram.service.TelegramMessageService;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.bots.AbsSender;

import java.util.List;

@Component
public class StartCommand extends AbstractCommand {
    private final TelegramMessageService messageService;

    public StartCommand(TelegramMessageService messageService) {
        this.messageService = messageService;
    }

    @Override
    public void execute(Update update, AbsSender sender) {
        answerCallback(update, sender);
        Long chatId = extractChatId(update);
        messageService.send(sender, chatId, "Добро пожаловать!");
    }

    @Override
    public List<String> getNames() {
        return CommandType.START.getNames();
    }
}
