package com.lunarsonic.sle_solver_bot.telegram.commands.input;

import com.lunarsonic.sle_solver_bot.telegram.commands.common.AbstractCommand;
import com.lunarsonic.sle_solver_bot.telegram.commands.common.CommandType;
import com.lunarsonic.sle_solver_bot.app.service.FlowService;
import com.lunarsonic.sle_solver_bot.domain.enums.FlowEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.bots.AbsSender;

import java.util.List;

@Component
@RequiredArgsConstructor
public class KeyboardInputCommand extends AbstractCommand {
    private final FlowService flowService;

    @Override
    public void execute(Update update, AbsSender sender) {
        answerCallback(update, sender);
        Long chatId = extractChatId(update);
        flowService.handle(chatId, FlowEvent.CHOOSE_KEYBOARD_INPUT);
    }

    @Override
    public List<String> getNames() {
        return CommandType.KEYBOARD_INPUT.getNames();
    }
}
