package example.commandruntime;

public interface CommandHandler<TArgs> {
    CommandResult handle(TArgs args, CommandContext context);
}

public record CommandContext(String userId, String requestId) {}

public record CommandResult(
        CommandStatus status,
        String message
) {
    public static CommandResult applied(String message) {
        return new CommandResult(CommandStatus.APPLIED, message);
    }

    public static CommandResult rejected(String message) {
        return new CommandResult(CommandStatus.REJECTED, message);
    }
}

public enum CommandStatus {
    APPLIED,
    REJECTED,
    OPERATION_STARTED
}
