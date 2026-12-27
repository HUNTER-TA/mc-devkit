package dev.mcdevkit.common.text;

import java.util.Objects;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

/**
 * Lightweight Adventure MiniMessage helper shared across Paper and Velocity plugins.
 */
public final class MessageFormatter {

    private final MiniMessage miniMessage;
    private final String prefix;

    public MessageFormatter(String prefix) {
        this(prefix, MiniMessage.miniMessage());
    }

    public MessageFormatter(String prefix, MiniMessage miniMessage) {
        this.prefix = prefix == null ? "" : prefix;
        this.miniMessage = Objects.requireNonNull(miniMessage, "miniMessage");
    }

    /**
     * Parses a MiniMessage template with the configured prefix prepended.
     */
    public Component format(String template, TagResolver... resolvers) {
        Objects.requireNonNull(template, "template");
        String combined = prefix.isEmpty() ? template : prefix + template;
        if (resolvers == null || resolvers.length == 0) {
            return miniMessage.deserialize(combined);
        }
        return miniMessage.deserialize(combined, TagResolver.resolver(resolvers));
    }

    /**
     * Parses a MiniMessage template without the configured prefix.
     */
    public Component formatRaw(String template, TagResolver... resolvers) {
        Objects.requireNonNull(template, "template");
        if (resolvers == null || resolvers.length == 0) {
            return miniMessage.deserialize(template);
        }
        return miniMessage.deserialize(template, TagResolver.resolver(resolvers));
    }

    /**
     * Converts a Component to plain text (useful for console logs and tests).
     */
    public static String toPlainText(Component component) {
        Objects.requireNonNull(component, "component");
        return PlainTextComponentSerializer.plainText().serialize(component);
    }

    public String prefix() {
        return prefix;
    }
}
