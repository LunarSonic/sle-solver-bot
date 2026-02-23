package com.lunarsonic.sle_solver_bot.app.session;

import com.lunarsonic.sle_solver_bot.domain.model.UserContext;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class UserSession {
    private final Map<Long, UserContext> sessions = new ConcurrentHashMap<>();

    public UserContext get(Long chatId) {
        return sessions.computeIfAbsent(chatId, id -> new UserContext());
    }

    public void clear(Long chatId) {
        sessions.remove(chatId);
    }
}
