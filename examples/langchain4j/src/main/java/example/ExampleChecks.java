package example;

import dev.langchain4j.agent.tool.ToolSpecifications;
import java.security.Permission;
import java.util.Set;
import java.util.stream.Collectors;

public final class ExampleChecks {
    private static int checks;
    private static void check(boolean value, String label) {
        if (!value) throw new AssertionError(label);
        checks++;
    }
    private static void reject(Runnable action, String expected) {
        try { action.run(); throw new AssertionError("Expected rejection"); }
        catch (IllegalArgumentException error) {
            check(error.getMessage().contains(expected), "Expected validation error");
        }
    }

    @SuppressWarnings("removal")
    public static void main(String[] args) {
        var tools = new OfflineSocialTools();
        // SDK schema extraction is real; no chat model or AI Service is created.
        var specs = ToolSpecifications.toolSpecificationsFrom(tools);
        check(specs.size() == 4, "four SDK tool specifications");
        check(specs.stream().map(s -> s.name()).collect(Collectors.toSet()).equals(Set.of(
                "preview_youtube_profile", "preview_instagram_profile", "preview_tiktok_profile", "preview_reddit_search")),
                "exact preview-only tool names");
        for (var spec : specs) {
            check(spec.description().contains("request"), "description");
            check(spec.parameters().properties().containsKey("idempotencyKey"), "explicit parameter name");
            check(spec.parameters().required().contains("idempotencyKey"), "required identifier");
        }

        // Java 17-only diagnostic for this test process, not a production sandbox.
        // Dependency resolution and SDK initialization occurred before this guard.
        var guard = new SecurityManager() {
            int attempts;
            @Override public void checkPermission(Permission permission) { }
            @Override public void checkConnect(String host, int port) {
                attempts++;
                throw new SecurityException("Test disallows network connections");
            }
        };
        System.setSecurityManager(guard);
        try {
            String youtube = tools.youtube("UC_SYNTHETIC_EXAMPLE", "synthetic-lc4j-001");
            check(youtube.startsWith("request_sent=false\noperation_id=youtube_profile"), "explicit offline output");
            check(youtube.contains("/v1/youtube/profile?channel_id=UC_SYNTHETIC_EXAMPLE"), "YouTube input mapping");
            check(tools.instagram("synthetic_example", false, "synthetic-lc4j-002").contains("trim=false"), "false preserved");
            check(tools.tiktok("synthetic example", "synthetic-lc4j-003").contains("handle=synthetic+example"), "query encoding");
            check(tools.reddit("synthetic café & demo", "new", "synthetic-lc4j-004").contains("query=synthetic+caf%C3%A9+%26+demo"), "Unicode encoding");
            reject(() -> tools.youtube("", "synthetic-lc4j-005"), "supply");
            reject(() -> tools.instagram("", true, "synthetic-lc4j-006"), "handle");
            reject(() -> tools.tiktok("", "synthetic-lc4j-007"), "supply");
            reject(() -> tools.reddit("synthetic", "unsupported-sort", "synthetic-lc4j-008"), "unsupported sort");
            reject(() -> tools.youtube("UC_SYNTHETIC_EXAMPLE", "short"), "idempotency key");
            check(guard.attempts == 0, "zero connection attempts during tool calls");
            System.out.println(youtube);
            System.out.println("LANGCHAIN4J_CHECKS_OK=" + checks);
            System.out.println("TOOL_CONNECTION_ATTEMPTS=" + guard.attempts);
        } finally { System.setSecurityManager(null); }
    }
}
