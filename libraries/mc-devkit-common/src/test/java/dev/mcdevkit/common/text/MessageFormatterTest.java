package dev.mcdevkit.common.text;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.junit.jupiter.api.Test;

class MessageFormatterTest {

    @Test
    void formatPrependsPrefixAndResolvesPlaceholders() {
        MessageFormatter formatter = new MessageFormatter("<gray>[<aqua>Test</aqua>]</gray> ");
        Component component = formatter.format(
                "<green>Welcome <player>!</green>",
                Placeholder.unparsed("player", "Alex")
        );
        assertEquals("[Test] Welcome Alex!", MessageFormatter.toPlainText(component));
    }

    @Test
    void formatRawOmitsPrefix() {
        MessageFormatter formatter = new MessageFormatter("<gray>[Test]</gray> ");
        Component component = formatter.formatRaw("<yellow>Plain line</yellow>");
        assertEquals("Plain line", MessageFormatter.toPlainText(component));
    }
}
