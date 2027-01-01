package net.theevilreaper.bounce.commands;

import net.kyori.adventure.util.TriState;
import net.minestom.server.MinecraftServer;
import net.minestom.server.entity.Player;
import net.minestom.server.instance.Instance;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.minestom.testing.Env;
import net.minestom.testing.extension.MicrotusExtension;
import net.theevilreaper.bounce.common.player.PermissionAwarePlayer;
import net.theevilreaper.bounce.timer.LobbyPhase;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MicrotusExtension.class)
class StartCommandIntegrationTest {

    @Test
    void testPlayerWithThePermissionCanForceStart(@NotNull Env env) {
        assertForceStarted(env, StartCommand.PERMISSION, true);
    }

    @Test
    void testPlayerWithoutThePermissionCannotForceStart(@NotNull Env env) {
        assertForceStarted(env, "bounce.command.other", false);
    }

    private static void assertForceStarted(Env env, String grantedPermission, boolean expected) {
        MinecraftServer.getConnectionManager().setPlayerProvider(
                (connection, profile) -> new TestPlayer(connection, profile, grantedPermission));
        Instance instance = env.createFlatInstance();
        Player player = env.createPlayer(instance);
        LobbyPhase lobbyPhase = new LobbyPhase(1, 60);
        lobbyPhase.setPaused(false);
        MinecraftServer.getCommandManager().register(new StartCommand(() -> lobbyPhase));

        MinecraftServer.getCommandManager().execute(player, "start");

        assertEquals(expected, lobbyPhase.isForceStarted());
        env.destroyInstance(instance, true);
    }

    /**
     * A player which only holds a single permission, as every permission is granted without LuckPerms.
     */
    private static final class TestPlayer extends PermissionAwarePlayer {

        private final String grantedPermission;

        private TestPlayer(PlayerConnection connection, GameProfile profile, String grantedPermission) {
            super(connection, profile);
            this.grantedPermission = grantedPermission;
        }

        @Override
        public @NotNull TriState value(@NotNull String permission) {
            return TriState.byBoolean(permission.equals(this.grantedPermission));
        }
    }
}
