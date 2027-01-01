package net.theevilreaper.bounce.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.format.NamedTextColor;
import net.minestom.server.entity.Player;
import net.theevilreaper.bounce.common.config.GameConfig;
import net.theevilreaper.bounce.common.util.Messages;
import net.theevilreaper.bounce.powerup.PowerUpType;
import org.jetbrains.annotations.Contract;

import java.util.Objects;

public class GameMessages extends Messages {

    private static final String KEY = "bounce.game.";

    public static final Component GAME_ALREADY_STARTED;
    public static final Component SERVER_FULL;
    public static final Component GAME_OVER;

    public static final Component TIMER_TOO_LOW;
    public static final Component ALREADY_FORCE_STARTED;
    public static final Component PHASE_NOT_RUNNING;
    public static final Component PHASE_FORCE_STARTED;

    public static final Component NO_PROFILE;
    public static final Component INVALID_PLAYER_NAME;
    public static final Component PLAYER_NOT_FOUND;

    public static final Component WON_COMPONENT;

    private static final Component STATS_LINE;

    static {
        NO_PROFILE = translatable("stats.no_profile");
        INVALID_PLAYER_NAME = translatable("stats.invalid_name");
        PLAYER_NOT_FOUND = translatable("stats.not_online");

        ALREADY_FORCE_STARTED = translatable("start.already_forced");
        PHASE_NOT_RUNNING = translatable("start.not_running");
        TIMER_TOO_LOW = translatable("start.too_low");
        PHASE_FORCE_STARTED = translatable("start.forced", Component.text(GameConfig.FORCE_START_TIME - 1));

        GAME_ALREADY_STARTED = translatable("kick.started");
        SERVER_FULL = translatable("kick.full");
        GAME_OVER = translatable("kick.game_over");

        STATS_LINE = Component.text("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n", NamedTextColor.GRAY);

        WON_COMPONENT = translatable("won");
    }

    /**
     * Creates a component which gets translated for each player who receives it.
     *
     * @param key       the translation key without the {@value #KEY} prefix
     * @param arguments the arguments of the translation
     * @return the created component
     */
    @Contract(value = "_, _ -> new", pure = true)
    public static Component translatable(String key, ComponentLike... arguments) {
        return Component.translatable(KEY + key, arguments);
    }

    @Contract
    public static Component getLobbyTime(int time) {
        return translatable("lobby.time", Component.text(time));
    }

    @Contract
    public static Component getStopTime(int time) {
        return translatable("restart.time", Component.text(time));
    }

    @Contract(value = "_ -> new", pure = true)
    public static Component getJoinMessage(Player player) {
        return translatable("join", nameOf(player));
    }

    @Contract(value = "_ -> new", pure = true)
    public static Component getLeaveMessage(Player player) {
        return translatable("leave", nameOf(player));
    }

    @Contract(value = "_, _ -> new", pure = true)
    public static Component getCoinComponent(int coins, boolean add) {
        return translatable(add ? "points.added" : "points.removed", Component.text(coins));
    }

    @Contract(value = "_, _, _, _ -> new", pure = true)
    public static Component getRoundStats(boolean winner, int points, int kills, int deaths) {
        Component win = Component.text(winner ? "✔" : "✘", winner ? NamedTextColor.GREEN : NamedTextColor.RED);
        return STATS_LINE
                .append(Component.newline())
                .append(translatable("stats.round", win, Component.text(points), Component.text(kills), Component.text(deaths)))
                .append(Component.newline())
                .append(STATS_LINE);
    }

    @Contract(value = "_ -> new", pure = true)
    public static Component getPowerUpComponent(PowerUpType type) {
        return translatable("power_up.picked_up", type.getDisplayName(), Component.text(type.getDurationSeconds()));
    }

    @Contract(value = "_ -> new", pure = true)
    public static Component getBlooperComponent(int seconds) {
        return translatable("power_up.blooper.used", Component.text(seconds));
    }

    @Contract(value = "_ -> new", pure = true)
    public static Component getInkedComponent(Player inker) {
        return translatable("power_up.blooper.hit", nameOf(inker));
    }

    @Contract(value = "_ -> new", pure = true)
    public static Component getGravityFlipComponent(int seconds) {
        return translatable("power_up.gravity_flip.used", Component.text(seconds));
    }

    @Contract(value = "_ -> new", pure = true)
    public static Component getGravityFlippedComponent(Player flipper) {
        return translatable("power_up.gravity_flip.hit", nameOf(flipper));
    }

    private static Component nameOf(Player player) {
        return Objects.requireNonNullElseGet(player.getDisplayName(), () -> Component.text(player.getUsername()));
    }

    private GameMessages() {

    }
}
