package io.github.aistudio12.socialplan;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import static io.github.aistudio12.socialplan.RequestPlanner.*;

/** Standard-library-only executable checks, not a framework or paid API test. */
public final class PlannerChecks {
    private static int passed;
    private static final Options OPT = new Options("synthetic-java-001", null);
    private static void check(String name, Runnable test) {
        test.run(); passed++; System.out.println("PASS " + name);
    }
    private static void require(boolean ok) { if (!ok) throw new AssertionError("unexpected result"); }
    private static void reject(Runnable test) {
        try { test.run(); } catch (IllegalArgumentException expected) { return; }
        throw new AssertionError("invalid input accepted");
    }
    private static Plan yt() { return youtubeProfile(new YouTubeProfileInput("UC_SYNTHETIC_EXAMPLE", null, null, null), OPT); }
    public static void main(String[] args) {
        check("YouTube exact path and fixed origin", () -> {
            Plan p = yt(); require(p.operationId().equals("youtube_profile"));
            require(p.method().equals("GET") && p.uri().getHost().equals("socialmediascraper.org"));
            require(p.uri().getPath().equals("/v1/youtube/profile"));
            require(p.uri().getRawQuery().equals("channel_id=UC_SYNTHETIC_EXAMPLE"));
        });
        check("YouTube alternatives and cache", () -> {
            Plan p = youtubeProfile(new YouTubeProfileInput(null,"synthetic_example",null,"3d"), OPT);
            require(p.uri().getQuery().contains("handle=synthetic_example") && p.uri().getQuery().contains("cache_max_age=3d"));
        });
        check("Instagram false retained", () -> {
            Plan p = instagramProfile(new InstagramProfileInput("synthetic_example",false,"1d"), OPT);
            require(p.uri().getPath().equals("/v1/instagram/profile") && p.uri().getQuery().contains("trim=false"));
        });
        check("Instagram null bool omitted", () -> require(!instagramProfile(new InstagramProfileInput("synthetic_example",null,null),OPT).uri().getQuery().contains("trim")));
        check("TikTok user identifier", () -> require(tikTokProfile(new TikTokProfileInput(null,"synthetic_user",null),OPT).uri().getQuery().equals("user_id=synthetic_user")));
        check("Reddit explicit options and cursor", () -> {
            Plan p = redditSearch(new RedditSearchInput("synthetic topic","posts","comment_count","week",true,"synthetic_cursor"),OPT);
            require(p.operationId().equals("reddit_search") && p.uri().getQuery().contains("trim=true") && p.uri().getQuery().contains("after=synthetic_cursor"));
        });
        check("Query UTF-8 and delimiters round trip", () -> {
            String value="synthetic 中文😀 &x=#?+";
            String raw=redditSearch(new RedditSearchInput(value,null,null,null,null,null),OPT).uri().getRawQuery();
            require(raw.startsWith("query=") && raw.indexOf('&')<0 && URLDecoder.decode(raw.substring(6),StandardCharsets.UTF_8).equals(value));
        });
        check("Required alternatives", () -> reject(() -> youtubeProfile(new YouTubeProfileInput(null," ",null,null),OPT)));
        check("Required Instagram handle", () -> reject(() -> instagramProfile(new InstagramProfileInput("\t",null,null),OPT)));
        check("Required TikTok identifier", () -> reject(() -> tikTokProfile(new TikTokProfileInput(null,null,null),OPT)));
        check("Required Reddit query", () -> reject(() -> redditSearch(new RedditSearchInput(" ",null,null,null,null,null),OPT)));
        check("Unsupported cache enum", () -> reject(() -> youtubeProfile(new YouTubeProfileInput("synthetic",null,null,"99d"),OPT)));
        check("Unsupported Reddit enum", () -> reject(() -> redditSearch(new RedditSearchInput("synthetic","users",null,null,null,null),OPT)));
        check("Null input rejected", () -> reject(() -> youtubeProfile(null,OPT)));
        check("Null metadata rejected", () -> reject(() -> youtubeProfile(new YouTubeProfileInput("synthetic",null,null,null),null)));
        check("Short idempotency rejected", () -> reject(() -> youtubeProfile(new YouTubeProfileInput("synthetic",null,null,null),new Options("short",null))));
        check("Idempotency length boundary", () -> {
            youtubeProfile(new YouTubeProfileInput("synthetic",null,null,null),new Options("a".repeat(128),null));
            reject(() -> youtubeProfile(new YouTubeProfileInput("synthetic",null,null,null),new Options("a".repeat(129),null)));
        });
        check("Header injection rejected", () -> reject(() -> youtubeProfile(new YouTubeProfileInput("synthetic",null,null,null),new Options("synthetic\r\nX:1",null))));
        check("Price version optional and safe", () -> {
            require(!yt().headers().containsKey("x-price-version"));
            Plan p=youtubeProfile(new YouTubeProfileInput("synthetic",null,null,null),new Options("synthetic-001","2026-11-23.2"));
            require(p.headers().get("x-price-version").equals("2026-11-23.2"));
        });
        check("Unsafe price metadata rejected", () -> {
            for(String value:new String[]{"a\r\nX:1","has space","中文","a".repeat(129)})
                reject(() -> youtubeProfile(new YouTubeProfileInput("synthetic",null,null,null),new Options("synthetic-001",value)));
        });
        check("Malformed Unicode rejected", () -> reject(() -> redditSearch(new RedditSearchInput("synthetic\uD800",null,null,null,null,null),OPT)));
        check("Immutable independent headers and no key", () -> {
            Plan p=yt(); require(p.headers().keySet().equals(java.util.Set.of("Accept","Idempotency-Key")));
            try { p.headers().put("x-api-key","should-never-occur"); throw new AssertionError("mutable headers"); }
            catch(UnsupportedOperationException expected) { require(yt().headers().equals(p.headers())); }
        });
        check("Public plan constructor defensively copies", () -> {
            Map<String,String> original=new java.util.HashMap<>();original.put("Accept","application/json");
            Plan p=new Plan("synthetic","GET",yt().uri(),original,SNAPSHOT_VERSION);original.clear();require(p.headers().size()==1);
        });
        System.out.println("PLANNER_CHECKS_OK checks=" + passed + " liveDataRequests=0 apiKeyRequired=false");
    }
}
