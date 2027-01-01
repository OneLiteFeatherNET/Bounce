package net.theevilreaper.bounce.common.translation;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.translation.MiniMessageTranslationStore;
import net.kyori.adventure.translation.GlobalTranslator;
import net.theevilreaper.bounce.common.util.Messages;

import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

/**
 * Loads the MiniMessage translations bundled with common and registers them with the {@link GlobalTranslator}.
 * <p>
 * Chat messages start with the {@code <prefix>} tag, which is replaced by {@link Messages#PREFIX}.
 * <p>
 * Minestom only renders translatable components per player when the system property
 * {@code minestom.automatic-component-translation} is {@code true} before the server initializes.
 *
 * @author theEvilReaper
 * @version 1.0.0
 * @since 0.11.0
 */
public final class TranslationLoader {

    /**
     * The name of the translation store.
     */
    public static final Key STORE_KEY = Key.key("bounce", "translations");

    /**
     * The base name of the resource bundle, resolved to {@code lang/messages_<locale>.properties}.
     */
    public static final String BUNDLE_NAME = "lang.messages";

    /**
     * The locale used when a player's locale has no translation.
     */
    public static final Locale DEFAULT_LOCALE = Locale.US;

    /**
     * All locales that ship a resource bundle.
     */
    public static final List<Locale> LOCALES = List.of(Locale.US, Locale.GERMANY);

    private static final MiniMessage MINI_MESSAGE = MiniMessage.builder()
            .editTags(tags -> tags.resolver(Placeholder.component("prefix", Messages.PREFIX)))
            .build();

    // Without this, a missing bundle silently falls back to the JVM default locale's bundle.
    private static final ResourceBundle.Control CONTROL =
            ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES);

    private TranslationLoader() {
    }

    /**
     * Creates a translation store containing all bundled locales, without registering it anywhere.
     *
     * @return the loaded store
     */
    public static MiniMessageTranslationStore load() {
        MiniMessageTranslationStore store = MiniMessageTranslationStore.create(STORE_KEY, MINI_MESSAGE);
        store.defaultLocale(DEFAULT_LOCALE);
        ClassLoader classLoader = TranslationLoader.class.getClassLoader();
        for (Locale locale : LOCALES) {
            ResourceBundle bundle = ResourceBundle.getBundle(BUNDLE_NAME, locale, classLoader, CONTROL);
            // MiniMessage has no MessageFormat quoting, so single quotes must stay as they are.
            store.registerAll(locale, bundle, false);
        }
        return store;
    }

    /**
     * Loads the bundled translations and adds them as a source to the {@link GlobalTranslator}.
     * Call this once on startup, each call adds another source.
     *
     * @return the registered store
     */
    public static MiniMessageTranslationStore register() {
        MiniMessageTranslationStore store = load();
        GlobalTranslator.translator().addSource(store);
        return store;
    }
}
