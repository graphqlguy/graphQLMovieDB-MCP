package com.graphqlguy.moviedb.mcp;

import com.graphqlguy.moviedb.mcp.MovieMcpTools.WatchlistSubject;
import io.modelcontextprotocol.spec.McpSchema.CallToolResult;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.ai.mcp.annotation.context.McpRequestContextTypes.ElicitationSpec;
import org.springframework.ai.mcp.annotation.context.McpSyncRequestContext;
import org.springframework.graphql.ExecutionGraphQlRequest;
import org.springframework.graphql.ExecutionGraphQlResponse;
import org.springframework.graphql.ExecutionGraphQlService;
import org.springframework.graphql.ResponseField;
import reactor.core.Exceptions;
import reactor.core.publisher.Mono;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeoutException;
import java.util.function.Consumer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * Class 11: the elicitation fallback. When the user leaves the watch-status
 * question unanswered, elicit(...) throws once spring.ai.mcp.server.request-timeout
 * has passed, and addToWatchlist still adds the title without a status, so the
 * service records its WANT_TO_WATCH default.
 */
class AddToWatchlistElicitationTest {

    @Test
    void addToWatchlist_whenElicitationTimesOut_shouldAddWithoutStatus() {
        ExecutionGraphQlService graphql = Mockito.mock(ExecutionGraphQlService.class);
        ExecutionGraphQlResponse response = Mockito.mock(ExecutionGraphQlResponse.class);
        ResponseField field = Mockito.mock(ResponseField.class);
        when(field.getValue()).thenReturn(Map.of("status", "WANT_TO_WATCH"));
        when(response.field("addToWatchlist")).thenReturn(field);
        when(response.getErrors()).thenReturn(List.of());
        ArgumentCaptor<ExecutionGraphQlRequest> request = ArgumentCaptor.forClass(ExecutionGraphQlRequest.class);
        when(graphql.execute(request.capture())).thenReturn(Mono.just(response));

        McpSyncRequestContext context = Mockito.mock(McpSyncRequestContext.class);
        when(context.elicitEnabled()).thenReturn(true);
        // thenAnswer throws the Reactor wrapper as it is; see SamplingReviewSummarizerTest.
        when(context.elicit(Mockito.<Consumer<ElicitationSpec>>any(), Mockito.eq(WatchStatusRequest.class)))
            .thenAnswer(invocation -> {
                throw Exceptions.propagate(new TimeoutException("Did not observe any item or terminal signal within 20000ms"));
            });

        CallToolResult result = new MovieMcpTools(graphql, new ObjectMapper())
            .addToWatchlist(context, new WatchlistSubject("1", null), null);

        assertThat(result.isError()).isFalse();
        assertThat(request.getValue().getVariables()).doesNotContainKey("status");
    }
}
