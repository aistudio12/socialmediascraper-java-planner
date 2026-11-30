package io.github.aistudio12.socialplan;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

/** Offline request metadata for four selected SocialMediaScraper operations.
 * No HTTP execution, response handling, credential input or environment reading.
 * This is a dated input subset, not the whole API or an account spending cap.
 */
public final class RequestPlanner {
    public static final String ORIGIN = "https://socialmediascraper.org";
    public static final String SNAPSHOT_VERSION = "2026-11-23.2";
    private static final Set<String> CACHE_AGES = Set.of("1d", "3d", "7d", "14d", "30d");
    private RequestPlanner() { }

    /** Non-secret metadata. Empty/null priceVersion omits the optional header. */
    public record Options(String idempotencyKey, String priceVersion) { }
    /** Request metadata only; contains no API key, response or price estimate. */
    public record Plan(String operationId, String method, URI uri,
                       Map<String, String> headers, String snapshotVersion) {
        public Plan { headers = Map.copyOf(headers); }
    }
    public record YouTubeProfileInput(String channelId, String handle, String url, String cacheMaxAge) { }
    public record InstagramProfileInput(String handle, Boolean trim, String cacheMaxAge) { }
    public record TikTokProfileInput(String handle, String userId, String cacheMaxAge) { }
    public record RedditSearchInput(String query, String filter, String sort,
                                    String timeframe, Boolean trim, String after) { }

    public static Plan youtubeProfile(YouTubeProfileInput input, Options options) {
        require(input != null, "input is required");
        require(!blank(input.channelId()) || !blank(input.handle()) || !blank(input.url()),
                "supply channel_id, handle or url");
        Map<String, String> query = new TreeMap<>();
        add(query, "channel_id", input.channelId());
        add(query, "handle", input.handle());
        add(query, "url", input.url());
        choice(query, "cache_max_age", input.cacheMaxAge(), CACHE_AGES);
        return build("youtube_profile", "/v1/youtube/profile", query, options);
    }

    public static Plan instagramProfile(InstagramProfileInput input, Options options) {
        require(input != null && !blank(input.handle()), "handle is required");
        Map<String, String> query = new TreeMap<>();
        add(query, "handle", input.handle());
        bool(query, "trim", input.trim());
        choice(query, "cache_max_age", input.cacheMaxAge(), CACHE_AGES);
        return build("instagram_profile", "/v1/instagram/profile", query, options);
    }

    public static Plan tikTokProfile(TikTokProfileInput input, Options options) {
        require(input != null, "input is required");
        require(!blank(input.handle()) || !blank(input.userId()), "supply handle or user_id");
        Map<String, String> query = new TreeMap<>();
        add(query, "handle", input.handle());
        add(query, "user_id", input.userId());
        choice(query, "cache_max_age", input.cacheMaxAge(), CACHE_AGES);
        return build("tiktok_profile", "/v1/tiktok/profile", query, options);
    }

    public static Plan redditSearch(RedditSearchInput input, Options options) {
        require(input != null && !blank(input.query()), "query is required");
        Map<String, String> query = new TreeMap<>();
        add(query, "query", input.query());
        choice(query, "filter", input.filter(), Set.of("posts", "comments"));
        choice(query, "sort", input.sort(), Set.of("relevance", "new", "top", "comment_count"));
        choice(query, "timeframe", input.timeframe(), Set.of("all", "day", "week", "month", "year"));
        bool(query, "trim", input.trim());
        add(query, "after", input.after());
        return build("reddit_search", "/v1/reddit/search", query, options);
    }

    private static Plan build(String operation, String path, Map<String, String> query, Options options) {
        require(options != null && options.idempotencyKey() != null
                && options.idempotencyKey().matches("[A-Za-z0-9_.:-]{8,128}"),
                "idempotency key must be 8-128 ASCII letters, digits, _, ., : or -");
        Map<String, String> headers = new TreeMap<>();
        headers.put("Accept", "application/json");
        headers.put("Idempotency-Key", options.idempotencyKey());
        String price = options.priceVersion();
        if (price != null && !price.isEmpty()) {
            require(price.length() <= 128 && price.chars().allMatch(c -> c >= 33 && c <= 126),
                    "price version must be 1-128 visible ASCII characters without whitespace");
            headers.put("x-price-version", price);
        }
        String encoded = query.entrySet().stream()
                .map(e -> encode(e.getKey()) + "=" + encode(e.getValue()))
                .collect(Collectors.joining("&"));
        return new Plan(operation, "GET", URI.create(ORIGIN + path + "?" + encoded), headers, SNAPSHOT_VERSION);
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
    private static boolean blank(String value) { return value == null || value.isBlank(); }
    private static void bool(Map<String, String> query, String name, Boolean value) {
        if (value != null) { query.put(name, value.toString()); }
    }
    private static void add(Map<String, String> query, String name, String value) {
        if (value == null || value.isEmpty()) { return; }
        // Reject malformed UTF-16 instead of silently replacing input during UTF-8 encoding.
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (Character.isHighSurrogate(c)) {
                require(i + 1 < value.length() && Character.isLowSurrogate(value.charAt(i + 1)),
                        "input contains malformed Unicode");
                i++;
            } else { require(!Character.isLowSurrogate(c), "input contains malformed Unicode"); }
        }
        query.put(name, value);
    }
    private static void choice(Map<String, String> query, String name, String value, Set<String> allowed) {
        if (value == null || value.isEmpty()) { return; }
        require(allowed.contains(value), "unsupported " + name + "; consult operation documentation");
        query.put(name, value);
    }
    private static void require(boolean condition, String message) {
        if (!condition) { throw new IllegalArgumentException(message); }
    }
}
