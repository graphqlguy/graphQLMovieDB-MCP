package com.graphqlguy.moviedb.diymcp;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ToolRegistryTest {

    // A tool registered at runtime, for example by an admin endpoint, can arrive
    // while a tools/list request is reading the registry.
    @Test
    void register_whileToolsAreBeingListed_shouldLeaveTheListingIntact() {
        ToolRegistry registry = new ToolRegistry();
        registry.register(tool("first"));
        registry.register(tool("second"));

        List<String> listed = new ArrayList<>();
        for (ToolRegistry.Tool tool : registry.all().values()) {
            listed.add(tool.name());
            registry.register(tool("added-" + tool.name()));
        }

        assertThat(listed).containsExactly("first", "second");
        assertThat(registry.all().keySet())
            .containsExactly("first", "second", "added-first", "added-second");
    }

    private static ToolRegistry.Tool tool(String name) {
        return new ToolRegistry.Tool(name, "", "{}", arguments -> null);
    }
}
