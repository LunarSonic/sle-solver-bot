package com.lunarsonic.sle_solver_bot.telegram.commands.common;

import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.bots.AbsSender;

import java.util.List;

public interface Command {
    void execute(Update update, AbsSender sender);
    List<String> getNames();
}
