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
public class ResetMatrixCommand extends AbstractCommand {
    private final FlowService flowService;

    @Override
    public void execute(Update update, AbsSender sender) {
        Long chatId = extractChatId(update);
        flowService.handle(chatId, FlowEvent.RESET_MATRIX);
        answerCallback(update, sender, "Матрица сброшена");
    }

    @Override
    public List<String> getNames() {
        return CommandType.RESET_MATRIX.getNames();
    }
}
