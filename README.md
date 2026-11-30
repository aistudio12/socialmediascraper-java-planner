# SocialMediaScraper Java Request Planner

Provider-authored with AI assistance. An experimental MIT Java 17 library that constructs offline request metadata for **four selected GET operations**. It has zero runtime dependencies and no HTTP execution, API-key option, environment reading or response-fetching code. It is not a complete 197-operation SDK or the hosted service backend.

[Official website](https://socialmediascraper.org/) · [API documentation](https://socialmediascraper.org/docs/) · [Current pricing](https://socialmediascraper.org/pricing) · [Current OpenAPI](https://socialmediascraper.org/openapi.json)

## Build and try from source

JDK 17+ and Maven are required. Maven downloads its build plugins; the resulting library has no third-party runtime dependencies.

```sh
git clone https://github.com/aistudio12/socialmediascraper-java-planner.git
cd socialmediascraper-java-planner
javac -encoding UTF-8 -d /tmp/socialplan-checks src/main/java/io/github/aistudio12/socialplan/RequestPlanner.java src/test/java/io/github/aistudio12/socialplan/PlannerChecks.java
java -cp /tmp/socialplan-checks io.github.aistudio12.socialplan.PlannerChecks
mvn -B package -DskipTests
javac -cp target/socialmediascraper-java-planner-0.1.1.jar -d /tmp/socialplan-consumer examples/Consumer.java
java -cp target/socialmediascraper-java-planner-0.1.1.jar:/tmp/socialplan-consumer Consumer
```

These executable checks are standard-library `main` tests, not JUnit/Surefire tests. `-DskipTests` does not claim they ran; the explicit `PlannerChecks` command is the test step. Windows classpaths use `;` instead of `:`.

## Use the typed API

```java
import io.github.aistudio12.socialplan.RequestPlanner;

var input = new RequestPlanner.YouTubeProfileInput(
    "UC_SYNTHETIC_EXAMPLE", null, null, null);
var options = new RequestPlanner.Options("synthetic-java-001", null);
var plan = RequestPlanner.youtubeProfile(input, options);
System.out.println(plan.uri());
```

Synthetic output, containing no social-media response:

```text
https://socialmediascraper.org/v1/youtube/profile?channel_id=UC_SYNTHETIC_EXAMPLE
```

`Plan` exposes the operation ID, GET method, immutable URI and header map, and snapshot version. No request is sent by constructing or printing it. Java field names such as `channelId` map to exact wire keys such as `channel_id`; this does not make `channelId` an accepted REST query parameter.

| Java method | Required identifiers | Optional fields |
| --- | --- | --- |
| `youtubeProfile` | at least one of channelId, handle, url | cacheMaxAge |
| `instagramProfile` | handle | nullable Boolean trim, cacheMaxAge |
| `tikTokProfile` | handle or userId | cacheMaxAge |
| `redditSearch` | query | filter, sort, timeframe, nullable Boolean trim, explicit after cursor |

Null/empty optional strings are omitted; `Boolean.FALSE` is retained as `trim=false`. `cacheMaxAge` permits 1d/3d/7d/14d/30d. Reddit filter permits posts/comments, sort permits relevance/new/top/comment_count, and timeframe permits all/day/week/month/year. Inputs use UTF-8 query encoding; malformed UTF-16, missing identifiers, unsupported enums and unsafe metadata raise `IllegalArgumentException` without echoing input. Blank-only identifiers are conservatively rejected by this helper. Null Boolean omits the field; it does not mean false.

`Options.idempotencyKey` must be 8–128 ASCII letters, digits, `_`, `.`, `:` or `-`. Optional `priceVersion` adds `x-price-version` only when supplied and accepts at most 128 visible ASCII characters without whitespace. The library does not generate keys, reserve idempotency server-side, estimate prices or enforce spending limits.

## Version and execution boundary

The four-operation input subset follows the dated `2026-11-23.2` OpenAPI snapshot. The current public contract also exposes optional `x-price-version`; matching version labels do not imply identical bytes. Recheck the live contract and prices before implementing execution. This package does not update itself or support the other 193 operations.

Installing this MIT library and constructing plans are free. Actual SocialMediaScraper data access requires a separately funded account and customer API key. This library neither accepts credentials nor executes those calls. No live paid data, hosted OAuth, uptime, data accuracy or account billing controls are certified by its tests. There is no retry, pagination, HTTP client, response deserializer or desktop UI.

[Twenty scenario guides](https://github.com/aistudio12/socialmediascraper-mcp/blob/724ae6103d7f12b5212e3e60ad5399f2b64fd36e/docs/skills/index.md) cover broader workflows and their restrictions. The separate [Python](https://github.com/aistudio12/socialmediascraper-mcp) and [Node MCP adapters](https://github.com/aistudio12/socialmediascraper-mcp-node) provide discovery and request previews for the full bundled catalog; they are not dependencies of this Java library.

## Distribution status

The first fixed source tag `v0.1.0` passed 23 checks and JitPack built it successfully, but its JARs omitted the full MIT notice. Use the `v0.1.1` packaging correction once its registry consumer is verified; the original tag is retained. The source code has not changed. JitPack is a separate repository; publication there does not mean Maven Central publication or approval of the paid data service.

## License

MIT; see [LICENSE](LICENSE). The license covers this library, not the hosted API service.
