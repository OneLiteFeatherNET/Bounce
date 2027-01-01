package net.theevilreaper.bounce.powerup;

import net.kyori.adventure.text.Component;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.minestom.server.property.ServerProperties;
import net.theevilreaper.bounce.util.GameMessages;

import java.util.Locale;

/**
 * The {@link PowerUpType} enum contains every power-up which can spawn during a round.
 * Each type defines the item which is displayed and how long the effect lasts after a pickup.
 *
 * @author theEvilReaper
 * @version 1.0.0
 * @since 1.0.0
 */
public enum PowerUpType {

    /**
     * Multiplies the strength of every bounce pad push.
     */
    SUPER_JUMP(Material.RABBIT_FOOT, 10),
    /**
     * Grants the slow falling potion effect.
     */
    SLOW_FALLING(Material.FEATHER, 10),
    /**
     * Increases the knockback the player deals to other players.
     */
    KNOCKBACK_BOOST(Material.BLAZE_ROD, 10),
    /**
     * Makes the player immune against knockback from other players.
     */
    SHIELD(Material.SHIELD, 8),
    /**
     * Doubles all points the player receives.
     */
    DOUBLE_POINTS(Material.GOLD_INGOT, 15),
    /**
     * Blinds every other player of the round. Unlike the other types, it affects the opponents instead of the
     * player who picked it up.
     */
    BLOOPER(Material.INK_SAC, 4),
    /**
     * Reverses the gravity of every player of the round, including the player who picked it up,
     * so everyone floats upwards for a short time.
     */
    GRAVITY_FLIP(Material.PHANTOM_MEMBRANE, 3);

    private final ItemStack icon;
    private final Component displayName;
    private final int durationSeconds;

    PowerUpType(Material material, int durationSeconds) {
        this.icon = ItemStack.of(material);
        this.displayName = GameMessages.translatable("power_up." + name().toLowerCase(Locale.ROOT) + ".name");
        this.durationSeconds = durationSeconds;
    }

    /**
     * Returns the item which is displayed by the floating power-up entity.
     *
     * @return the icon as {@link ItemStack}
     */
    public ItemStack getIcon() {
        return icon;
    }

    /**
     * Returns the translatable name of the power-up.
     *
     * @return the display name
     */
    public Component getDisplayName() {
        return displayName;
    }

    /**
     * Returns how long the effect lasts after a pickup.
     *
     * @return the duration in seconds
     */
    public int getDurationSeconds() {
        return durationSeconds;
    }

    /**
     * Returns how long the effect lasts after a pickup.
     *
     * @return the duration in ticks
     */
    public int getDurationTicks() {
        return durationSeconds * ServerProperties.SERVER_TICKS_PER_SECOND.get();
    }
}
