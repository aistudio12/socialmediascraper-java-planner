import io.github.aistudio12.socialplan.RequestPlanner;

public final class Consumer {
    public static void main(String[] args) {
        var input = new RequestPlanner.YouTubeProfileInput("UC_SYNTHETIC_EXAMPLE", null, null, null);
        var options = new RequestPlanner.Options("synthetic-java-001", null);
        var plan = RequestPlanner.youtubeProfile(input, options);
        if (!plan.uri().toASCIIString().equals("https://socialmediascraper.org/v1/youtube/profile?channel_id=UC_SYNTHETIC_EXAMPLE")) {
            throw new AssertionError("unexpected artifact behavior");
        }
        System.out.println("CONSUMER_OK " + plan.operationId() + " " + plan.uri());
        // No send/HTTP method exists. This prints metadata, not a social-data response.
    }
}
