package com.lunarsonic.sle_solver_bot.telegram.commands.settings;

import com.lunarsonic.sle_solver_bot.telegram.commands.common.AbstractCommand;
import com.lunarsonic.sle_solver_bot.telegram.commands.common.CommandType;
import com.lunarsonic.sle_solver_bot.app.service.FlowService;
import com.lunarsonic.sle_solver_bot.domain.enums.FlowEvent;
import com.lunarsonic.sle_solver_bot.telegram.service.TelegramMessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.bots.AbsSender;

import java.util.List;

@Component
@RequiredArgsConstructor
public class Precision2Command extends AbstractCommand {
    private final TelegramMessageService messageService;
    private final FlowService flowService;

    @Override
    public void execute(Update update, AbsSender sender) {
        Long chatId = extractChatId(update);
        flowService.handle(chatId, FlowEvent.CHANGE_PRECISION_2);
        answerCallback(update, sender, "Точность изменена на 2 знака");
    }

    @Override
    public List<String> getNames() {
        return CommandType.PRECISION_2.getNames();
    }
}
