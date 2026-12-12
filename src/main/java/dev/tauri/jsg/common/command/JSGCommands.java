package dev.tauri.jsg.common.command;

import dev.tauri.jsg.common.command.commands.*;
import dev.tauri.jsgcore.common.command.JSGAbstractCommand;

import java.util.List;

public class JSGCommands {

    @SuppressWarnings("unused")
    public static final List<JSGAbstractCommand> COMMANDS = List.of(
            new CommandPrepare(),
            new CommandBuildGate(),
            new CommandSGSetAddress(),
            new CommandSGSetStaticAddress(),
            new CommandRIGActivate(),
            new CommandTest()
    );

    public static void init() {
    }
}
