package com.lunarsonic.sle_solver_bot.app.service;

import com.lunarsonic.sle_solver_bot.app.session.UserSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EpsilonInputService {
    private final UserSession session;

    public void processEpsilon(Long chatId, String text) {
        String normalized = text.replace(",", ".");
        double epsilon;
        try {
            epsilon = Double.parseDouble(normalized.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("точность ε должна быть числом");
        }
        if (epsilon <= 0) {
            throw new IllegalArgumentException("точность ε должна быть положительным числом");
        }
        session.get(chatId).setEpsilon(epsilon);
    }
}
