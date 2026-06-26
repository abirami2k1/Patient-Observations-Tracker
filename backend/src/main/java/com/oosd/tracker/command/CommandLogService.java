package com.oosd.tracker.command;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.oosd.tracker.domain.model.CommandLogEntry;
import com.oosd.tracker.resource.CommandLogResourceAccess;

@Service
public class CommandLogService {

    public static final String ACTING_USER = "staff";

    private final CommandLogResourceAccess commandLogRepository;
    private final Clock clock;

    public CommandLogService(CommandLogResourceAccess commandLogRepository, Clock clock) {
        this.commandLogRepository = commandLogRepository;
        this.clock = clock;
    }

    public <T> T execute(Command<T> command) {
        T result = command.execute();

        CommandLogEntry entry = new CommandLogEntry();
        entry.setCommandType(command.getCommandType());
        entry.setPayload(command.getPayload());
        entry.setExecutedAt(LocalDateTime.now(clock));
        entry.setUserName(ACTING_USER);
        entry.setUserId(ACTING_USER);
        entry.setUndone(false);
        commandLogRepository.save(entry);

        return result;
    }

    public List<CommandLogEntry> listEntries() {
        return commandLogRepository.findAllByOrderByExecutedAtDescIdDesc();
    }
}
