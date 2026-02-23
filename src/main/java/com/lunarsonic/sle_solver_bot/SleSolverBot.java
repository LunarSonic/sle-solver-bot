package com.lunarsonic.sle_solver_bot;

import com.lunarsonic.sle_solver_bot.telegram.handler.CommandHandler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.objects.Update;

@Component
public class SleSolverBot extends TelegramLongPollingBot {
    private final CommandHandler commandHandler;
    private final String name;

    public SleSolverBot(@Value("${bot.token}") String token, @Value("${bot.name}") String name, CommandHandler commandHandler) {
        super(token);
        this.name = name;
        this.commandHandler = commandHandler;
    }

    @Override
    public void onUpdateReceived(Update update) {
        commandHandler.execute(this, update);
    }

    @Override
    public String getBotUsername() {
        return name;
    }
}
