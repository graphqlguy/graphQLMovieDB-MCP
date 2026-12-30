package com.graphqlguy.moviedb.agent;

import io.modelcontextprotocol.client.transport.HttpClientStreamableHttpTransport;
import org.springframework.ai.mcp.customizer.McpClientCustomizer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Class 18: attaches a bearer token to every outgoing MCP request, for talking
 * to the OAuth-protected /mcp endpoint Class 15 built. The transport does not
 * have a configuration property for an Authorization header, so this class adds a
 * customizer that the transport auto-configuration applies to its builder.
 *
 * A McpSyncHttpClientRequestCustomizer bean would add the same header. Spring AI
 * applies such beans to every streamable HTTP connection. The transport customizer
 * also receives the connection name, so an agent with several servers can give
 * each its own token.
 *
 * Conditional on the property, so an unprotected server needs no change: leave
 * moviedb.mcp.token unset and this bean never exists.
 */
@Configuration
public class McpAuthConfig {

    @Bean
    @ConditionalOnProperty("moviedb.mcp.token")
    McpClientCustomizer<HttpClientStreamableHttpTransport.Builder> bearerTokenCustomizer(
            @Value("${moviedb.mcp.token}") String token) {
        // addHttpRequestCustomizer keeps the request customizers the builder already
        // has. The older httpRequestCustomizer replaced them, and the MCP Java SDK
        // deprecates it.
        return (serverName, builder) -> builder.addHttpRequestCustomizer(
            (requestBuilder, method, uri, body, context) ->
                requestBuilder.header("Authorization", "Bearer " + token));
    }
}
