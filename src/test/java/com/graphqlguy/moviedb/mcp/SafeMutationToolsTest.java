package com.graphqlguy.moviedb.mcp;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.assertj.core.api.Assertions.assertThat;

class SafeMutationToolsTest {

    private final SafeMutationTools tools =
        new SafeMutationTools(MockGraphQlServiceFactory.returning(true));

    @AfterEach
    void signOut() {
        SecurityContextHolder.clearContext();
    }

    // A leaked token sent by another user is refused, and the owner can still
    // confirm the staged action afterwards.
    @Test
    void confirmAction_tokenSentByAnotherUser_shouldStayUsableByItsOwner() {
        signInAs("user");
        String token = stageRemoval();

        signInAs("mara");
        assertThat(tools.confirmAction(token))
            .containsEntry("message", "Token was staged by a different user.");

        signInAs("user");
        assertThat(tools.confirmAction(token)).containsEntry("status", "ok");
    }

    @Test
    void confirmAction_tokenAlreadyUsed_shouldBeRefused() {
        signInAs("user");
        String token = stageRemoval();
        tools.confirmAction(token);

        assertThat(tools.confirmAction(token))
            .containsEntry("message", "Token not found or already used.");
    }

    private String stageRemoval() {
        return (String) tools.stageRemoveFromWatchlist("42").get("confirmationToken");
    }

    private static void signInAs(String username) {
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(new TestingAuthenticationToken(username, null));
        SecurityContextHolder.setContext(context);
    }
}
