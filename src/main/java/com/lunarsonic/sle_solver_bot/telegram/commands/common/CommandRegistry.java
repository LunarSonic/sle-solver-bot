package com.lunarsonic.sle_solver_bot.telegram.commands.common;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class CommandRegistry {
    private final Map<String, Command> byName = new HashMap<>();

    public CommandRegistry(List<Command> commands) {
        for (Command command : commands) {
            for (String name : command.getNames()) {
                byName.put(name, command);
            }
        }
    }

    public Command resolve(String name) {
        return byName.get(name);
    }
}
