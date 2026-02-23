package com.lunarsonic.sle_solver_bot.telegram.commands.navigation;

import com.lunarsonic.sle_solver_bot.telegram.commands.common.AbstractCommand;
import com.lunarsonic.sle_solver_bot.telegram.commands.common.CommandType;
import com.lunarsonic.sle_solver_bot.telegram.service.TelegramMessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.bots.AbsSender;

import java.util.List;

@Component
@RequiredArgsConstructor
public class HelpCommand extends AbstractCommand {
    private final TelegramMessageService messageService;

    @Override
    public void execute(Update update, AbsSender sender) {
        answerCallback(update, sender);
        Long chatId = extractChatId(update);
        String text = """
                Команды:
                /start - начать заново
                /help - справка
                
                Что умеет бот?
                1) Решает СЛАУ методом Гаусса. Показывает треугольную матрицу, детерминант, вектор неизвестных x и вектор невязки r
                2) Решает СЛАУ методом простых итераций. Показывает таблицу с векторами X каждой итерации и векторы погрешностей
                
                Как следует вводить матрицу?
                Первая строка - размерность n
                Далее n строк, в каждой n+1 чисел (A | b)
                """;
        messageService.send(sender, chatId, text);
    }

    @Override
    public List<String> getNames() {
        return CommandType.HELP.getNames();
    }
}
