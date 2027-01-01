package net.theevilreaper.bounce.commands;

import net.kyori.adventure.permission.PermissionChecker;
import net.kyori.adventure.util.TriState;
import net.minestom.server.command.CommandSender;
import net.minestom.server.command.builder.Command;
import net.theevilreaper.bounce.common.config.GameConfig;
import net.theevilreaper.bounce.common.util.Messages;
import net.theevilreaper.bounce.timer.LobbyPhase;
import net.theevilreaper.bounce.util.GameMessages;
import net.theevilreaper.xerus.api.phase.Phase;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.minestom.server.command.builder.CommandContext;
import net.minestom.server.command.builder.condition.Conditions;

import java.util.function.Supplier;

/**
 * The {@link StartCommand} can be used during the {@link LobbyPhase} to force start the game.
 * In each other phase, it will not have any effect.
 * Only players holding {@value #PERMISSION} can use it.
 * It checks if the game is paused if the timer is long enough, and if the game has already been force started.
 *
 * @author theEvilReaper
 * @version 1.0.1
 * @since 1.0.0
 **/
public class StartCommand extends Command {

    static final String PERMISSION = "bounce.command.start";

    private final Supplier<Phase> phaseSupplier;
    private final Component unableToStart = Messages.withPrefix(
            Component.text("Unable to start the game because the timer is too low!", NamedTextColor.RED)
    );

    /**
     * Creates a new instance of the command with the given {@link Supplier<Phase>}.
     *
     * @param phaseSupplier which returns the current phase
     */
    public StartCommand(Supplier<Phase> phaseSupplier) {
        super("start");
        this.phaseSupplier = phaseSupplier;
        this.setCondition((sender, commandString) -> Conditions.playerOnly(sender, commandString) && hasStartPermission(sender));
        addSyntax(this::forceStart);
    }

    /**
     * Checks whether the given sender is allowed to run this command. A sender without a
     * {@link PermissionChecker#POINTER} is denied.
     *
     * @param sender the sender to check
     * @return {@code true} if the sender holds {@value #PERMISSION}, {@code false} otherwise
     */
    private static boolean hasStartPermission(CommandSender sender) {
        return sender.getOrDefault(PermissionChecker.POINTER, PermissionChecker.always(TriState.FALSE))
                .test(PERMISSION);
    }

    /**
     * Handles the command logic to force start the game.
     *
     * @param sender         which is involved
     * @param commandContext of the command
     */
    private void forceStart(CommandSender sender, CommandContext commandContext) {
        Phase phase = phaseSupplier.get();

        if (!(phase instanceof LobbyPhase lobbyPhase)) return;

        if (lobbyPhase.isPaused()) {
            sender.sendMessage(GameMessages.PHASE_NOT_RUNNING);
            return;
        }

        if (lobbyPhase.getCurrentTicks() < GameConfig.FORCE_START_TIME + 1) {
            sender.sendMessage(unableToStart);
            return;
        }

        if (lobbyPhase.isForceStarted()) {
            sender.sendMessage(GameMessages.ALREADY_FORCE_STARTED);
            return;
        }

        lobbyPhase.setForceStarted(true);
        sender.sendMessage(GameMessages.PHASE_FORCE_STARTED);
    }
}

