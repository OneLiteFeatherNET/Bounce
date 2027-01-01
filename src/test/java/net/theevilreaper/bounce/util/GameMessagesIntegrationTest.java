package net.theevilreaper.bounce.util;

import net.kyori.adventure.text.Component;
import net.minestom.server.entity.Player;
import net.minestom.server.instance.Instance;
import net.minestom.server.network.packet.server.play.ScoreboardObjectivePacket;
import net.minestom.server.network.packet.server.play.SystemChatPacket;
import net.minestom.server.network.packet.server.play.TeamsPacket;
import net.minestom.testing.Env;
import net.minestom.testing.extension.MicrotusExtension;
import net.theevilreaper.bounce.powerup.PowerUpType;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.Locale;

import static net.theevilreaper.bounce.util.TestTranslations.plain;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MicrotusExtension.class)
class GameMessagesIntegrationTest {

    @BeforeAll
    static void registerTranslations() {
        TestTranslations.register();
    }

    @Test
    void testPickupMessageTranslatesTheNestedPowerUpName() {
        Component message = GameMessages.getPowerUpComponent(PowerUpType.SUPER_JUMP);

        assertEquals("Bounce » You picked up Super Jump for 10 seconds!", plain(message, Locale.US));
        assertEquals("Bounce » Supersprung eingesammelt! Dauer: 10 Sekunden.", plain(message, Locale.GERMANY));
    }

    @ParameterizedTest
    @EnumSource(PowerUpType.class)
    void testEveryPowerUpHasAName(PowerUpType type) {
        assertFalse(plain(type.getDisplayName(), Locale.US).startsWith("bounce."), "The name of " + type + " is missing");
    }

    @Test
    void testRoundStats() {
        String stats = plain(GameMessages.getRoundStats(true, 30, 3, 1), Locale.GERMANY);

        assertTrue(stats.contains("Rundenstatistik\nSieg: ✔\nPunkte: 30\nKills: 3\nTode: 1\n"), stats);
    }

    @Test
    void testEveryPlayerReceivesTheMessageInTheirLanguage(@NotNull Env env) {
        Instance instance = env.createFlatInstance();
        assertLobbyTime(env, instance, Locale.US, "Bounce » Starting in... 5");
        assertLobbyTime(env, instance, Locale.GERMANY, "Bounce » Spiel startet in... 5");
        env.destroyInstance(instance, true);
    }

    private static void assertLobbyTime(Env env, Instance instance, Locale locale, String expected) {
        var connection = env.createConnection();
        Player player = connection.connect(instance);
        player.setLocale(locale);
        var messages = connection.trackIncoming(SystemChatPacket.class);

        player.sendMessage(GameMessages.getLobbyTime(5));

        messages.assertSingle(packet -> assertEquals(expected, plain(packet.message())));
    }

    @Test
    void testScoreboardIsTranslatedForItsViewer(@NotNull Env env) {
        Instance instance = env.createFlatInstance();
        var connection = env.createConnection();
        Player player = connection.connect(instance);
        player.setLocale(Locale.GERMANY);
        BounceScoreboard scoreboard = new BounceScoreboard();
        scoreboard.initLobbyLayout("Arena");
        var titles = connection.trackIncoming(ScoreboardObjectivePacket.class);
        var lines = connection.trackIncoming(TeamsPacket.class);

        scoreboard.addViewer(player);
        scoreboard.initGameScoreboard();

        assertTrue(titles.collect().stream().anyMatch(packet -> packet.components().stream()
                .anyMatch(component -> plain(component).equals("Lädt..."))), "The title must be translated");
        assertTrue(lines.collect().stream().anyMatch(packet -> packet.components().stream()
                .anyMatch(component -> plain(component).equals("Map:"))), "The lines must be translated");
        env.destroyInstance(instance, true);
    }
}
