# LangChain4j local request-plan tools

[Official SocialMediaScraper website](https://socialmediascraper.org/) · [Current OpenAPI](https://socialmediascraper.org/openapi.json) · [20 task guides](https://github.com/aistudio12/socialmediascraper-mcp/blob/724ae6103d7f12b5212e3e60ad5399f2b64fd36e/docs/skills/index.md)

An original, AI-assisted MIT example maintained by SocialMediaScraper. It exposes four narrow request-preview methods using real LangChain4j `@Tool` / `@P` annotations and derives the actual SDK tool specifications. It does not create a chat model, AI Service or MCP client. It is an application example, not an official LangChain4j integration or a model-selection test.

## Install and run

Requires JDK 17 and Maven. From this directory:

```sh
mvn -B -ntp compile exec:java -Dexec.mainClass=example.ExampleChecks
```

Maven downloads `dev.langchain4j:langchain4j-core:1.24.1` from Central and the already published `com.github.aistudio12:socialmediascraper-java-planner:v0.1.1` from JitPack. Network is needed for that build/setup step. No provider account, API key, model key or runtime environment secret is required. This example is not published as an extra Maven package; build the source in place.

The executable derives four SDK tool specifications, verifies the explicit parameter names and required idempotency identifier, then directly calls the Java preview methods. It checks all four mappings plus boolean preservation, Unicode encoding and invalid identifiers/enums. The Java 17-only `SecurityManager` diagnostic rejects connections during those local tool calls and reports attempted connections. That deprecated diagnostic is a test aid, not a production sandbox or future-JDK support promise. Dependency downloads and SDK initialization happen before it is installed.

Observed in the [public Ubuntu / Java 17 run](https://github.com/aistudio12/socialmediascraper-java-planner/actions/runs/46515518497) at source `7fd549b11cfa850d2185bfb84de65be2eea958e2`: `LANGCHAIN4J_CHECKS_OK=25`, `TOOL_CONNECTION_ATTEMPTS=0`, and Maven `BUILD SUCCESS`. These are 25 explicit main-program assertions, not 25 JUnit test methods. SLF4J used its no-op logger; Java emitted the expected deprecated-SecurityManager warning. No LLM chose or executed a tool, and JSON argument dispatch through an AI Service is not exercised by the direct method calls.

## Inputs and output

`OfflineSocialTools` provides:

- `preview_youtube_profile(channelId, idempotencyKey)` — one channel ID.
- `preview_instagram_profile(handle, trim, idempotencyKey)` — handle with an explicit boolean.
- `preview_tiktok_profile(handle, idempotencyKey)` — handle only.
- `preview_reddit_search(query, sort, idempotencyKey)` — posts, explicit sort, `trim=false`.

These methods are a narrower input subset than the underlying Java planner. The output is plain-text request metadata, **not provider JSON or retrieved social data**. A synthetic YouTube example contains:

```text
request_sent=false
operation_id=youtube_profile
method=GET
url=https://socialmediascraper.org/v1/youtube/profile?channel_id=UC_SYNTHETIC_EXAMPLE
Idempotency-Key=synthetic-lc4j-001
snapshot_version=2026-11-23.2
```

Use synthetic, non-sensitive values. Reports contain supplied identifiers/search text. The methods do not accept credentials, read environment variables, send HTTP, run generated cURL, paginate or retry. A typed `boolean` method parameter does not itself prove that an AI Service will reject every malformed JSON argument; that separate dispatcher is untested here.

## Scope, fees and errors

The package covers **four selected GET operations**, not all 197 operations in the separate MCP catalog. Inputs are a dated subset; matching version labels/counts do not prove that current request metadata is identical. Inspect the live contract before independently implementing paid execution, including `x-api-key`, `Idempotency-Key` and optional `x-price-version` requirements. This example omits the optional price-version header rather than predicting current prices.

MIT preview software is free. Live data is a separate paid service requiring a customer's own authorized, funded provider account. No paid response, hosted MCP, OAuth, model, Android or desktop-host behavior is verified here. Missing identifiers, invalid sort values and malformed idempotency identifiers raise local validation errors. Fix them instead of automatically retrying. There is no executor and no account-wide spending cap.

To use these methods in an AI Service later, review [LangChain4j's tools documentation](https://docs.langchain4j.dev/tutorials/tools/) and your own model/tool-dispatch authorization first. No additional execution tool is hidden in this example.

## License

Preserve the complete MIT notice in `LICENSE`; the dependency's license is also packaged in its JAR. LangChain4j is a separate Apache-2.0 project and retains its own notices. No framework source or competitor example is copied here.
