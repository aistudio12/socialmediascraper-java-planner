package example;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import io.github.aistudio12.socialplan.RequestPlanner;

/** Local request metadata only. These methods contain no HTTP or credential path. */
public final class OfflineSocialTools {
    @Tool(name = "preview_youtube_profile", value = "Plan a YouTube profile request locally. Returns metadata, not retrieved data. Sends no request.")
    public String youtube(@P("Synthetic channel ID") String channelId,
                          @P("Non-secret request identifier, 8-128 permitted ASCII characters") String idempotencyKey) {
        return report(RequestPlanner.youtubeProfile(
                new RequestPlanner.YouTubeProfileInput(channelId, null, null, null), options(idempotencyKey)));
    }

    @Tool(name = "preview_instagram_profile", value = "Plan an Instagram profile request locally. Sends no request.")
    public String instagram(@P("Synthetic public handle") String handle,
                            @P("Preserve the supplied boolean without string coercion") boolean trim,
                            @P("Non-secret request identifier") String idempotencyKey) {
        return report(RequestPlanner.instagramProfile(
                new RequestPlanner.InstagramProfileInput(handle, trim, null), options(idempotencyKey)));
    }

    @Tool(name = "preview_tiktok_profile", value = "Plan a TikTok profile request by handle locally. Sends no request.")
    public String tiktok(@P("Synthetic public handle") String handle,
                         @P("Non-secret request identifier") String idempotencyKey) {
        return report(RequestPlanner.tikTokProfile(
                new RequestPlanner.TikTokProfileInput(handle, null, null), options(idempotencyKey)));
    }

    @Tool(name = "preview_reddit_search", value = "Plan a Reddit search locally. Allowed sort: relevance, new, top, comment_count. Sends no request.")
    public String reddit(@P("Synthetic search text") String query,
                         @P("One of relevance, new, top, comment_count") String sort,
                         @P("Non-secret request identifier") String idempotencyKey) {
        return report(RequestPlanner.redditSearch(
                new RequestPlanner.RedditSearchInput(query, "posts", sort, null, false, null), options(idempotencyKey)));
    }

    private static RequestPlanner.Options options(String key) {
        return new RequestPlanner.Options(key, null);
    }

    private static String report(RequestPlanner.Plan plan) {
        // Deliberately plain text, not a fabricated provider JSON response.
        return "request_sent=false\noperation_id=" + plan.operationId()
                + "\nmethod=" + plan.method() + "\nurl=" + plan.uri().toASCIIString()
                + "\nIdempotency-Key=" + plan.headers().get("Idempotency-Key")
                + "\nsnapshot_version=" + plan.snapshotVersion();
    }
}
