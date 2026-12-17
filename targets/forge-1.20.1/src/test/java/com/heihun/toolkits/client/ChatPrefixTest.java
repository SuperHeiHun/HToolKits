package com.heihun.toolkits.client;

import net.minecraft.network.chat.Component;
import com.heihun.toolkits.text.ChatPrefix;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ChatPrefixTest {
    @Test void decoratesWithoutMutatingOriginalOrDuplicatingPrefix() {
        var original = Component.literal("test");
        var decorated = ChatPrefix.decorate(original, true);
        assertEquals("[HToolKits] test", decorated.getString());
        assertEquals("test", original.getString());
        assertSame(decorated, ChatPrefix.decorate(decorated, true));
        assertSame(original, ChatPrefix.decorate(original, false));
        assertEquals(0x00BFFF, decorated.getSiblings().get(0).getStyle().getColor().getValue());
    }

    @Test void multilinePrefixOccupiesSeparateLine() {
        assertEquals("[HToolKits]\na\nb", ChatPrefix.decorate(Component.literal("a\nb"), true).getString());
        assertNull(ChatPrefix.decorate(null, true));
    }
}
