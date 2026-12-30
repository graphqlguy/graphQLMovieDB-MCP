package com.graphqlguy.moviedb.agent;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.DefaultSessionService;
import org.springframework.ai.session.InMemorySessionRepository;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Class 18: a ChatClient wired with the MCP tool callbacks the client starter
 * auto-discovered. The defaultSystem prompt aligns the agent's behavior with the
 * server contract - notably how to handle the null summary from
 * summarizeMovieReviews so the model reports "not enough reviews yet" instead of
 * inventing a summary. The session advisors add the earlier turns of the
 * conversation to each prompt, so a follow-up such as "add your top pick" works.
 */
@Configuration
public class ChatConfig {

    /**
     * Keeps the sessions in memory, so a restart starts a new conversation. Spring AI's
     * JDBC starter auto-configures a SessionService on a database; this agent does not
     * have one, so it builds the service on the in-memory repository.
     */
    @Bean
    public SessionService sessionService() {
        return DefaultSessionService.builder()
            .sessionRepository(InMemorySessionRepository.builder().build())
            .build();
    }

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder, ToolCallbackProvider mcpTools,
                                 SessionService sessionService) {
        return builder
            .defaultSystem("""
                You are a helpful movie recommender. The user is asking for recommendations
                or watchlist actions. Your tools are all backed by the user's local movie
                database; the tool list you were given is the authoritative one, so work
                from it instead of from any assumption about what is available. Prefer
                calling a tool over speculating from memory; if the user gives you a movie
                ID and asks about it, look it up. If a tool returns null for a summary,
                tell the user "not enough reviews yet" instead of guessing. If a tool
                stages an action and returns a confirmation token, do not confirm it on
                your own: report what will happen and wait for the user to ask for it.
                Write every movie you mention as "Title (year), id N".
                """)
            .defaultAdvisors(SessionAdvisors.builder(sessionService).build())
            // defaultTools accepts the ToolCallbackProvider itself, and Spring AI asks
            // it for the MCP tools on every request.
            .defaultTools(mcpTools)
            .build();
    }
}
