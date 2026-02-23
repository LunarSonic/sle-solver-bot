package com.lunarsonic.sle_solver_bot.telegram.config;

import com.lunarsonic.sle_solver_bot.SleSolverBot;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

@Configuration
@Data
@PropertySource("application.properties")
public class SleSolverBotConfig {
    @Value("${bot.name}")
    String name;

    @Value("${bot.token}")
    String token;

    @Bean
    public TelegramBotsApi telegramBotsApi(SleSolverBot sleSolverBot) throws TelegramApiException {
        var api = new TelegramBotsApi(DefaultBotSession.class);
        api.registerBot(sleSolverBot);
        return api;
    }
}
