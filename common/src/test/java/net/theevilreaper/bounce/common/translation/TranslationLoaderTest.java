package net.theevilreaper.bounce.common.translation;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TranslatableComponent;
import net.kyori.adventure.text.minimessage.translation.MiniMessageTranslationStore;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TranslationLoaderTest {

    private static final Pattern ARGUMENT = Pattern.compile("<arg:\\d+>");

    private final MiniMessageTranslationStore store = TranslationLoader.load();

    private String render(TranslatableComponent component, Locale locale) {
        Component translated = Objects.requireNonNull(store.translate(component, locale));
        return PlainTextComponentSerializer.plainText().serialize(translated);
    }

    @Test
    void testTranslatesWithPrefixAndArgument() {
        TranslatableComponent component = Component.translatable("bounce.game.join", Component.text("Steve"));

        assertEquals("Bounce » Steve joined the game!", render(component, Locale.US));
        assertEquals("Bounce » Steve hat das Spiel betreten!", render(component, Locale.GERMANY));
    }

    @Test
    void testFallsBackToDefaultLocale() {
        assertEquals("won the game", render(Component.translatable("bounce.game.won"), Locale.FRANCE));
    }

    @Test
    void testReadsUmlautsAndEscapedTags() {
        assertEquals("Das Spiel ist vorbei. Danke fürs Mitspielen. <3",
                render(Component.translatable("bounce.game.kick.game_over"), Locale.GERMANY));
    }

    @Test
    void testEveryLocaleHasTheSameKeysAndArguments() {
        ResourceBundle defaults = bundle(TranslationLoader.DEFAULT_LOCALE);

        for (Locale locale : TranslationLoader.LOCALES) {
            ResourceBundle bundle = bundle(locale);
            assertEquals(defaults.keySet(), bundle.keySet(), () -> "The keys differ for " + locale);
            for (String key : defaults.keySet()) {
                assertEquals(arguments(defaults.getString(key)), arguments(bundle.getString(key)),
                        () -> "The arguments of " + key + " differ for " + locale);
            }
        }
    }

    private static ResourceBundle bundle(Locale locale) {
        return ResourceBundle.getBundle(TranslationLoader.BUNDLE_NAME, locale);
    }

    private static Set<String> arguments(String text) {
        List<String> found = ARGUMENT.matcher(text).results().map(MatchResult::group).toList();
        return new HashSet<>(found);
    }
}
