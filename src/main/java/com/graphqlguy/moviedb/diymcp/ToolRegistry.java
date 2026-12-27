package com.graphqlguy.moviedb.diymcp;

import tools.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Class 13: the tool registry we hand-build for the DIY MCP path. Spring AI's
 * starter has the same concept behind its auto-configuration; here it is a
 * map from tool name to metadata plus an execution callback.
 * <p>
 * The map is copy-on-write, like the tool list inside the MCP Java SDK's
 * server. register(...) swaps in a new copy, so a tools/list request keeps
 * reading the copy it started with while a tool is added at runtime, and the
 * tools stay in registration order.
 */
@Component
public class ToolRegistry {

    public record Tool(String name, String description, String inputSchema, Function<JsonNode, Object> handler) {}

    private volatile Map<String, Tool> tools = Map.of();

    public synchronized void register(Tool tool) {
        Map<String, Tool> copy = new LinkedHashMap<>(tools);
        copy.put(tool.name(), tool);
        tools = Collections.unmodifiableMap(copy);
    }

    public Map<String, Tool> all() {
        return tools;
    }

    public Tool get(String name) {
        return tools.get(name);
    }
}
