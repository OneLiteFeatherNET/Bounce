package net.theevilreaper.bounce.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.kyori.adventure.translation.GlobalTranslator;
import net.theevilreaper.bounce.common.translation.TranslationLoader;

import java.util.Locale;

/**
 * Registers the translations once per test JVM, as every further registration would add another source.
 */
public final class TestTranslations {

    private TestTranslations() {
    }

    public static void register() {
        for (var source : GlobalTranslator.translator().sources()) {
            if (source.name().equals(TranslationLoader.STORE_KEY)) return;
        }
        TranslationLoader.register();
    }

    public static String plain(Component component) {
        return PlainTextComponentSerializer.plainText().serialize(component);
    }

    public static String plain(Component component, Locale locale) {
        return plain(GlobalTranslator.render(component, locale));
    }
}
