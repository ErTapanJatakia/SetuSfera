---
---

# Changelog {#changelog}



**A maintenance update to fix and improve a lot of stuff, with some security patches on top 🚀**

!!! warning "Warning"

    **Three breaking changes affect spiders, HTTP uploads, and custom browser paths.** Check the [migration guide](migrating-to-v0.5.md#quick-migration-checklist) before updating.

### ⚠️ Breaking Changes {#v0.5.2-breaking-changes}

- **Prepare upload bodies before sending them.** HTTP fetchers and spider requests now reject streams in `data` or `content`, as well as the `files` and `multipart` options. Pass the encoded bytes in `content` with the matching `Content-Type`. If a saved crawl contains stream bodies, start a fresh crawl. [Upload migration guide](migrating-to-v0.5.md#prepare-upload-bodies-before-sending).

### 🐛 Bug Fixes {#v0.5.2-bug-fixes}

- **Spiders can tell two POST requests apart when only their raw bodies differ.** Duplicate filtering and cache lookups now use the URL, method, and body the HTTP client prepares, including repeated form values.

### Docs {#v0.5.2-docs}



**Small version bump, big browser upgrade! This version lets AI agents follow motion and control drag and drop, adds dedicated remote browser sessions, and brings fixes across parsing, spiders, proxies, and the shell 🚀**

!!! warning "Warning"

    **This release introduces breaking changes to remote browser connections. Connecting to remote browsers now requires a new browser session class. Check the [remote-session migration guide](migrating-to-v0.5.md#move-cdp-connections-to-remote-sessions) before updating.**

### 🚀 New Stuff and quality of life changes {#v0.5.1-new-stuff-and-quality-of-life-changes}

- **AI agents can now follow motion and take finer control of the mouse** (Check the [docs](ai/mcp-server.md)):

    - **Watch the page in motion**: a short sequence of images helps the agent understand animations, moving controls, and changes that a single screenshot can miss.
    - **Drag, inspect, adjust, and drop**: hold a mouse button, move an item or slider, inspect the page while still holding it, then adjust and release. Supports left, right, and middle buttons.
    - **Reuse a logged-in remote browser** or start with a separate browser context, so the agent can choose the right session for the job.
    - **Spend fewer tokens on tool descriptions** with shorter text and less repeated guidance.

- **Dedicated remote browser sessions with control over login reuse**. `RemoteSession` and `AsyncRemoteSession` connect to an existing Chromium browser through an HTTP or WebSocket CDP endpoint. They support the usual stealth session features, including Cloudflare solving. Both classes are also available in the interactive shell. (Check the [docs](fetching/stealthy.md#3-cdp-connection))

    ```python

    with RemoteSession(cdp_url="http://localhost:9222", new_context=False) as session:
        page = session.fetch("https://example.com")
    ```


- **Choose your spider's log file encoding** with `log_file_encoding="utf-8"` or another encoding. The default, `None`, keeps Python's default encoding. (Check the [docs](spiders/advanced.md#logging))

### 🐛 Bug Fixes {#v0.5.1-bug-fixes}



- **Improved browser cleanup when session setup or context closing fails**, releasing owned resources while keeping borrowed remote contexts open.



!!! warning "Warning"

    **This release introduces a lot of breaking changes that don't fit here. Check the [Migrating to v0.5 guide](migrating-to-v0.5.md) before updating.**

### 🚀 New Stuff and quality of life changes {#v0.5-new-stuff-and-quality-of-life-changes}

- **A much more capable MCP server for AI agents that can solve almost any CAPTCHA** (Check the [docs](ai/mcp-server.md)):

    - **Complete browser workflows**: fill forms, click, hover, scroll, use the keyboard, handle dialogs, and wait for results in one ordered sequence. Supports different field types and slower interactions, with actions stopping at the first error.
    - **Read and search the current page without reloading it**: extract HTML, Markdown, or text from a whole page or one element. Searchable page snapshots show element roles, names, and positions, with focused views that retain the surrounding context.
    - **Run custom JavaScript and take focused screenshots**: execute scripts, including async work, with access to the page's own JavaScript. Capture individual elements, the viewport, or the full page as PNG or JPEG.
    - **Inspect network activity and reuse logins**: examine recorded requests and responses, save and restore browser login state, and interact with elements inside open or closed Shadow DOM. Read recorded traffic before closing the session.
    - **Use fewer tokens and get clearer errors**: leaner tool descriptions and shared guidance reduce repeated text, while browser and request failures reach agents with useful error messages.

- **See the requests behind the page**. Enable `record_requests=True` to record completed traffic across loads, actions, and tabs, then inspect saved responses without sending requests again. (Check the [docs](fetching/stealthy.md#network-history))

    ```python

    with StealthySession(record_requests=True) as session:
        session.fetch("https://example.com", network_idle=True)
        for response in session.network.search(url_pattern=r"/api/", limit=None):
            print(response.url, response.status, response.body)
    ```

    - Filter by URL, method, resource type, or status; retrieve one response by ID. Inspect headers, sent data, API responses, HTTP errors, and redirects through the usual `Response` API.
    - Retains supported text bodies with size limits, plus metadata and a reason when a body cannot be saved. The default limit is 1,000 requests. Works with sync and async sessions; saved Python history stays readable after close.

- **Save a login once and reuse it across runs**. `save_state(path)` and `load_state(path)` save cookies, local storage, and IndexedDB in Playwright-compatible JSON. Both sync and async browser sessions support them. (Check the [docs](fetching/stealthy.md#save-and-load-session-state))
    - Load state before fetching or reloading a page. Requires a started, shared browser context without `proxy_rotator`; tabs, browser settings, and `sessionStorage` are not saved.

- **Extract open Shadow DOM with `pierce_shadow=True`**, then use CSS or XPath as usual. Available in browser fetchers, sessions, and the CLI's `--pierce-shadow` option. Preserves slot content without changing the live page. HTML capture excludes closed roots and iframe documents. (Check the [docs](fetching/stealthy.md#shadow-dom))

- **Choose how your spider explores a site**. `CrawlSpider` and its subclasses, including `ContentSpider`, support `crawl_strategy="bfs"` for oldest-first or `"dfs"` for newest-first scheduling. Priority still wins, and concurrent pages can finish in a different order. (Check the [docs](spiders/generic-templates.md#crawl-order))

### 🐛 Bug Fixes {#v0.5-bug-fixes}

- **Improved charset parsing for browser responses**, including declarations with different letter case, spaces, or quoted values.




### Docs {#v0.5-docs}

- **The full website now speaks ten languages**: English, Arabic, Spanish, Brazilian Portuguese, French, German, Simplified Chinese, Japanese, Russian, and Korean. Guides, API references, tutorials, and the [changelog](changelog.md) are translated, with Arabic RTL support and language switches that keep your page and section.
- **Clearer guides, README examples, and setup steps**, covering checkpoint data, browser encodings, saved state, network history, Shadow DOM, and crawl order.
- **Updated the Agent Skill**, its examples, references, and downloadable archive for the current browser and MCP tools.
- **Moved the changelog to the website** and added access to each page's Markdown source.

### Project {#v0.5-project}

- Expanded tests for browser actions, dialogs, extraction, screenshots, JavaScript, network recording, state files, Shadow DOM, and crawler fixes.
- Updated the shared multilingual documentation build setup and contribution guidance.


**One of the biggest releases this year: a reworked MCP server, RAG-ready Markdown in one line, an improved Cloudflare solver, and browser tabs that stay open for automation 🚀**

!!! warning "Warning"


### 🚀 New Stuff and quality of life changes {#v0.4.15-new-stuff-and-quality-of-life-changes}

- **Browser tabs now stay open and get reused across requests** (Check the [docs](fetching/stealthy.md#session-management)):
    - All browser sessions keep their tabs after a request, and the next request reuses a free tab instead of opening a new one.
    - Every request re-applies its own settings (timeouts, headers, resource blocking) to the tab it gets, so nothing leaks between requests.
    - Tabs that hit an error are closed and replaced, and the new `close_pages()` method closes every open tab.
    - The page you fetched stays loaded, so a `page_setup` function on the next request runs on it before navigating away. That's the building block for chaining automation across requests.

- **Turn any page into clean, LLM-ready Markdown with `Response.markdown()`** (Check the [docs](ai/building-rag-systems.md)):

    ```python

    markdown = Fetcher.get("https://example.com").markdown(main_content_only=True)
    ```

    - Scripts, styles, and hidden prompt-injection content are always stripped first, the same cleaning the MCP server does.
    - Pass `css_selector` to convert only the elements you need.

- **New `SiteToMarkdownSpider` template to crawl a whole website into a Markdown corpus for RAG pipelines** (Check the [docs](ai/building-rag-systems.md)):

    ```python

    class DocsSpider(SiteToMarkdownSpider):
        name = "docs"
        start_urls = ["https://example.com/docs/"]
        allowed_domains = {"example.com"}
        output_dir = "docs_markdown"

    result = DocsSpider().start()
    result.items.to_jsonl("docs.jsonl")
    ```

    - Yields one item per page with `url`/`title`/`markdown`, and the optional `output_dir` writes one Markdown file per page.
    - `max_pages` caps the crawl, and since it builds on `CrawlSpider`, overriding `rules()` gives you full control over which links get followed.

    - The 13 tools are now split into two modes: one-shot tools (`fetch`, `bulk_fetch`, `stealthy_fetch`, `bulk_stealthy_fetch`) that always launch their own browser and show their real defaults, and session tools that work through a session opened once.
    - The new `session_fetch` tool fetches through a browser session, while `open_session` now holds the browser-level settings only and returns the session's effective settings for the AI agent.
    - The `get` tool is renamed to `make_request`, and it now supports any HTTP method.
    - The new `open_request_session` and `session_make_request` tools give the AI persistent HTTP sessions that keep cookies and the browser fingerprint between requests.

    - Pass `--host 0.0.0.0` to accept connections from the network.

### 🐛 Bug Fixes {#v0.4.15-bug-fixes}


### Docs {#v0.4.15-docs}

- **The website sections are restructured**: a new "Using with AI" section holds the MCP server, the new [Agent skill](ai/agent-skill.md) page, and the [Building RAG systems](ai/building-rag-systems.md) guide, and the BeautifulSoup migration guide moved next to the Scrapy integration under "Integrations and migrations".
- **Added a [changelog](changelog.md)** to the repository with the notes of every release so far.


**A quick maintenance release to fix installation with `uv` 🔧**

### 🐛 Bug Fixes {#v0.4.14-bug-fixes}

- **Fixed `uv` refusing to install v0.4.13 by default and silently falling back to an older version**. The previous release required a prerelease version of `curl_cffi`, which `uv` doesn't allow unless explicitly enabled.


**A new update bringing feed spiders and a smarter MCP server 🎉**

### 🚀 New Stuff and quality of life changes {#v0.4.13-new-stuff-and-quality-of-life-changes}

- **New feed spider templates**. `XMLFeedSpider` iterates over the nodes of any XML feed (RSS, Atom, product feeds, etc.), and `CSVFeedSpider` iterates over CSV rows as dictionaries. Both decompress gzipped feeds automatically. (Check the [docs](spiders/generic-templates.md))

  ```python

  class RSSSpider(XMLFeedSpider):
      name = "rss"
      start_urls = ["https://example.com/feed.xml"]

      async def parse_node(self, response, node):
          yield {"title": node.findtext("title"), "link": node.findtext("link")}

  result = RSSSpider().start()
  ```

- **Upgraded the MCP server to MCP SDK v2 and made it smarter**. The server now ships instructions that teach your AI agent how to use the tools efficiently; every tool declares annotations so clients like Claude Code can auto-approve the read-only ones; tool descriptions are leaner to save tokens; and the server advertises its version and logo to MCP clients. (Check the [docs](ai/mcp-server.md))

### 🐛 Bug Fixes {#v0.4.13-bug-fixes}


### Project {#v0.4.13-project}



**A release focused on making your spiders smarter about the websites they crawl**

### 🚀 New Stuff and quality of life changes {#v0.4.12-new-stuff-and-quality-of-life-changes}

- **Spiders can now tune their own speed with AutoThrottle.** Instead of guessing a `download_delay` that's either too slow or gets you banned, the spider measures how fast each website answers and adjusts the delay of every domain on its own. When a website starts blocking or rate-limiting you, it doubles the delay (or waits exactly what the `Retry-After` header asks for) until that stops, then speeds back up. Your `download_delay` and any robots.txt `Crawl-delay` are still respected as the minimum. (Check the [docs](spiders/advanced.md#autothrottle))

    ```python
    class MySpider(Spider):
        name = "adaptive"
        start_urls = ["https://example.com"]
        autothrottle_enabled = True
        autothrottle_start_delay = 2.0
        autothrottle_max_delay = 30.0
        autothrottle_block_backoff = True
    ```

- **Export your results to CSV and XML**, next to the JSON/JSONL exporters you already had. Items that don't all share the same keys are still exported without losing anything, and nested values are written as JSON. (Check the [docs](spiders/getting-started.md))

    ```python
    result = MySpider().start()
    result.items.to_csv("products.csv")
    result.items.to_xml("products.xml")
    ```

- **The MCP server can now require authentication**, so you can safely expose it instead of keeping it on your own machine. Any request without the token is rejected, and you can also restrict which hostnames the server answers to. (Check the [docs](ai/mcp-server.md))

    ```bash
    ```

- **Browsers now accept CDP URLs over HTTP**, not just WebSocket ones. So next to the `wss://` endpoints managed browser providers hand out, you can now point any browser fetcher or MCP session at a Chrome you started yourself with `--remote-debugging-port=9222`.


### 🐛 Bug Fixes {#v0.4.12-bug-fixes}




### Performance {#v0.4.12-performance}



**A solid update bringing the first platform spider template, a faster parser, and important fixes 🎉**

### 🚀 New Stuff and quality of life changes {#v0.4.11-new-stuff-and-quality-of-life-changes}

- **Added `ShopifySpider`, the first platform spider template!** Extract every product from any Shopify-powered store through its JSON API without touching the website's HTML. Subclass it, set the store's domain, and you are done (Check the [docs](spiders/platform-templates.md))

  ```python

  class MyStore(ShopifySpider):
      target_website = "example.com"

  result = MyStore().start()
  ```


  ```bash
  ```

### 🤖 Quality of life changes {#v0.4.11-quality-of-life-changes}
- **Updated the benchmarks with the new numbers against the latest versions of all libraries.**
- **Updated contribution rules**

### 🐛 Bug Fixes {#v0.4.11-bug-fixes}



**A new update with a brand-new Scrapy integration and a batch of community fixes 🎉**

### 🚀 New Stuff and quality of life changes {#v0.4.10-new-stuff-and-quality-of-life-changes}


    ```python
    import scrapy

    class QuotesSpider(scrapy.Spider):
        name = "quotes"
        start_urls = ["https://quotes.toscrape.com"]

            first_quote = response.find_by_text("The world as we have created it", partial=True)
            for quote in [first_quote, *first_quote.find_similar()]:
                yield {"text": quote.get_all_text(strip=True)}
    ```


### 🐛 Bug Fixes {#v0.4.10-bug-fixes}


### Docs {#v0.4.10-docs}



**A maintenance update packed with community-reported fixes 🛠️**

### 🚀 New Stuff and quality of life changes {#v0.4.9-new-stuff-and-quality-of-life-changes}


### 🐛 Bug Fixes {#v0.4.9-bug-fixes}


### Docs {#v0.4.9-docs}



**A big spider update that takes the crawling framework to the next level 🕷️**

### 🚀 New Stuff and quality of life changes {#v0.4.8-new-stuff-and-quality-of-life-changes}


    ```python

    extractor = LinkExtractor(allow=r"/posts/", deny_domains=["ads.example.com"])
    ```

- **Added `CrawlSpider` and `CrawlRule`** generic spider templates so you no longer have to hand-write the same "follow links matching this pattern" boilerplate. Override `rules()` to return a list of `CrawlRule` objects, each pairing a `LinkExtractor`. (Check the [docs](spiders/generic-templates.md))

    ```python

    class QuotesSpider(CrawlSpider):
        name = "blog"
        start_urls = ["https://quotes.toscrape.com/"]

        def rules(self):
            return [
                CrawlRule(LinkExtractor(allow=r"/author/"), callback=self.parse_author),
                CrawlRule(LinkExtractor(allow=r"/page/\d+/")),  # pagination, no callback
            ]

        async def parse_author(self, response):
            yield {
                "name": response.css(".author-title::text").get(),
                "birthday": response.css(".author-born-date::text").get(),
                "url": response.url,
            }
    ```

- **Added a `SitemapSpider` template** that seeds a crawl directly from a sitemap, or `robots.txt` URLs. Handles gzip-compressed sitemaps, and a lot of controls and options. URLs are dispatched via the crawl rules as shown above for **CrawlSpider**. (Check the [docs](spiders/generic-templates.md))

    ```python

    class NewsSitemap(SitemapSpider):
        name = "news"
        sitemap_urls = ["https://example.com/robots.txt"]

        def rules(self):
            return [
                CrawlRule(LinkExtractor(allow=r"/articles/"), callback=self.parse_article),
            ]

        async def parse_article(self, response):
            yield {"url": response.url, "title": response.css("h1::text").get()}
    ```

- **Adaptive relocation now defaults to a 40% similarity threshold** instead of `0` across all methods. This will make the adaptive feature work better. When nothing crosses the threshold, a warning now tells you the top score it did see, so you can lower `percentage` deliberately if needed.


### 🐛 Bug Fixes {#v0.4.8-bug-fixes}

- **Fixed `Fetcher.configure(...)` not applying to per-request calls**. Same fix applied to `AsyncFetcher`.
- **Fixed the Adaptive scraping engine staying silent on weak matches.** Combined with the threshold change above, you now get a warning instead of a misleading "best guess" element when relocation fails.

### Docs {#v0.4.8-docs}

- **Refreshed older code examples** across the documentation to match the current version.
- **Improved the code copy-paste experience** on the docs site and trimmed the agent skill so it uses fewer tokens per invocation.


**A focused update bringing eyes to your AI agents 📸**

### 🚀 New Stuff and quality of life changes {#v0.4.7-new-stuff-and-quality-of-life-changes}


### 🐛 Bug Fixes {#v0.4.7-bug-fixes}


### Translations {#v0.4.7-translations}



**A focused update on browser stealth, privacy, and developer experience 🔒**

### 🚀 New Stuff and quality of life changes {#v0.4.6-new-stuff-and-quality-of-life-changes}

- **Added built-in ad blocking** for browser fetchers. Pass `block_ads=True` to block requests to ~3,500 known ad and tracker domains at the route interception level -- no DNS, no TCP, instant abort. Can be combined with `blocked_domains` for custom lists. The MCP server and CLI `--ai-targeted` mode enable this automatically to save tokens and speed up page loads.

    ```python
    page = StealthyFetcher.fetch('https://example.com', block_ads=True)
    ```

- **Added DNS-over-HTTPS support** to prevent DNS leaks when using proxies. Pass `dns_over_https=True` to route DNS queries through Cloudflare's DoH, so your real location isn't exposed through DNS resolution even when your HTTP traffic goes through a proxy.

    ```python
    page = StealthyFetcher.fetch('https://example.com', proxy='http://proxy:8080', dns_over_https=True)
    ```


    ```python
    def capture_websockets(page):
        page.on("websocket", lambda ws: print(f"WS: {ws.url}"))

    page = DynamicFetcher.fetch('https://example.com', page_setup=capture_websockets)
    ```

- **Added `--block-ads` and `--dns-over-https` CLI options** to both `fetch` and `stealthy-fetch` commands.

### 🐛 Bug Fixes {#v0.4.6-bug-fixes}

- **Fixed missing shell signature parameters**. The interactive shell was missing `blocked_domains`, `block_ads`, `retries`, `retry_delay`, `capture_xhr`, `executable_path`, and `dns_over_https` from its function signatures.


**A focused update with one big quality-of-life feature for spider developers and a couple of important fixes 🎉**

### 🚀 New Stuff and quality of life changes {#v0.4.5-new-stuff-and-quality-of-life-changes}

- **Spider Development Mode**: Iterating on a spider's `parse()` logic used to mean re-hitting the target servers on every run, which is slow, noisy, and a great way to get rate-limited while you're still figuring out your selectors. The new development mode caches every response to disk on the first run and replays them from disk on every subsequent run, so you can tweak your callbacks and re-run as many times as you want without making a single network request. Enable it with one class attribute:

    ```python
    class MySpider(Spider):
        name = "my_spider"
        start_urls = ["https://example.com"]
        development_mode = True

        async def parse(self, response):
            yield {"title": response.css("title::text").get("")}
    ```


- **Safer redirects by default**: `follow_redirects` now defaults to `"safe"` across all HTTP fetchers, the MCP server, and the shell. Redirects are still followed, but ones targeting internal/private IPs (loopback, private networks, link-local) are rejected. This protects you from SSRF when scraping user-supplied URLs. Pass `follow_redirects="all"` to get the old behavior, or `False` to disable redirects entirely.

### 🐛 Bug Fixes {#v0.4.5-bug-fixes}



**A new update with important spider improvements and bug fixes 🎉**

### 🚀 New Stuff and quality of life changes {#v0.4.4-new-stuff-and-quality-of-life-changes}
- **Added robots.txt cache pre-warming** so all start_urls domains have their robots.txt fetched and parsed before the crawl loop begins, avoiding delays on the first request to each domain.
- **Added a new `robots_disallowed_count` stat** to `CrawlStats` to track how many requests were blocked by robots.txt rules during a crawl.

Check it out on the website from [here](spiders/getting-started.md#robotstxt-compliance)

### 🐛 Bug Fixes {#v0.4.4-bug-fixes}
- **Fixed a missing type assertion** in the static fetcher where `curl_cffi` could return `None` from `session.request()`, causing downstream errors.

### Other {#v0.4.4-other}
- Updated dependencies, so expect the latest fingerprints and other stuff.
- Added `protego` as a new dependency under the `fetchers` optional group for robots.txt parsing.


**A new update with many important changes 🎉**

### 🚀 New Stuff and quality of life changes {#v0.4.3-new-stuff-and-quality-of-life-changes}
- **Added a new MCP tool** to list all existing browser sessions. Aimed to be used with the new tools.
- **Added a new sanitizer** to protect the MCP server from common Prompt Injection attacks by removing hidden/invisible content.
- **Added a new commandline option** called `--ai-targeted` to the Web Scraping commands to make content targeted to AI and safe against common Prompt Injection attacks like the MCP server.
- **Refactored** the MCP server code to be easily maintained and unified all tools to be async.
- **Refactored** the CLI commands code to be easily maintained and shorter by 210 lines.

### 🐛 Bug Fixes {#v0.4.3-bug-fixes}
- Replaced `get_all` with `getall` in `Texthandler` to match the Selector class.

### Coverage/tests improvement {#v0.4.3-coverage-tests-improvement}

### Agent Skill improvement {#v0.4.3-agent-skill-improvement}
- Forced the skill to use the `--ai-targeted` commandline option when scraping through commandline commands.

### Docs improvement {#v0.4.3-docs-improvement}
- CJK Latin spacing fixes for the Chinese and Japanese READMEs.
- Fixed broken links from the old website design.


**A new maintenance update with important changes**

#### Bug fixes {#v0.4.2-bug-fixes}
- Fixed an issue with extra flags concatenation in all browsers. Thanks @rostchri

#### Other {#v0.4.2-other}
- Added an Agent Skill for Claude Code / OpenClaw and other AI agentic tools.
- Added the Agent Skill to Clawhub.
- Updates all browsers and Playwright versions to the latest.
- Added a French translation to the main README file.


**A new update with many important changes**

### 🚀 New Stuff and quality of life changes {#v0.4.1-new-stuff-and-quality-of-life-changes}
- **Improved the speed and efficiency** of the Cloudflare solver. Now it is nearly twice as fast.
- **Improved the Cloudflare solver** to handle the case where websites sometimes show the Cloudflare page twice before redirecting to the main website.
- **Improved the stealthy browser**'s stealth mode and speed by removing the injected JS files.
- **Made the MCP schema even more MCP-friendly** to be accepted by VS Code Copilot and other strict tools. (Solves #150 )
- **Improved the MCP server tokens consumption** by a large margin through stripping useless HTML tags while the `main_content_only` option is activated.
- Fixed the PyPI page and added the files to register the MCP server to the MCP servers registry.
- Added a new code snippet to show how to install the browsers deps through code instead of using the commandline to allow easier automation.




### 🕷️ Spider Framework {#v0.4-spider-framework}

A new async crawling framework built on top of `anyio` for structured, large-scale scraping:

```python

class MySpider(Spider):
  name = "demo"
  start_urls = ["https://example.com/"]

  async def parse(self, response: Response):
      for item in response.css('.product'):
          yield {"title": item.css('h2::text').get()}

MySpider().start()
```

-  **Scrapy-like Spider API**: Define spiders with `start_urls`, async `parse` callbacks, `Request`/`Response` objects, and priority queue.
- **Concurrent Crawling**: Configurable concurrency limits, per-domain throttling, and download delays.
- **Multi-Session Support**: Unified interface for HTTP requests, and stealthy headless browsers in a single spider - route requests to different sessions by ID. Supports lazy session initialization.
- **Pause & Resume**: Checkpoint-based crawl persistence. Press Ctrl+C to gracefully shut down; then restart to resume from where you left off.
- **Streaming Mode**: Stream scraped items as they arrive via `async for item in spider.stream()` with real-time stats - ideal for UI, pipelines, and long-running crawls.
- **Blocked Request Detection**: Automatic detection and retry of blocked requests with customizable logic.
- **Built-in Export**: Export results through hooks and your own pipeline or the built-in JSON/JSONL with `result.items.to_json()` / `result.items.to_jsonl()` respectively.
- **Lifecycle hooks**: `on_start()`, `on_close()`, `on_error()`, `on_scraped_item()`, and more hooks for full control over the crawl lifecycle.
- **Detailed crawl stats**: track requests, responses, bytes, status codes, proxies, per-domain/session breakdowns, log level counts, and more.
- **uvloop support**: Pass `use_uvloop=True` to `spider.start()` for faster async execution when available.

A new section has been added to the website with the Full details. Click [here](spiders/architecture.md)

### 🔄 Proxy Rotation {#v0.4-proxy-rotation}

* New `ProxyRotator` class with thread-safe rotation. Works with all fetchers and sessions:

  ```python
  rotator = ProxyRotator(["http://proxy1:8080", "http://proxy2:8080"])
  Fetcher.get(url, proxy_rotator=rotator)
  ```

* **Custom rotation strategies**: Make your own proxy rotation logic
* **Per-request proxy override**: Pass `proxy=` to any individual `get()`/`post()`/`fetch()` call to override the session proxy for that request.

### 🌐 Browser Fetcher Improvements {#v0.4-browser-fetcher-improvements}

* **Domain blocking**: New `blocked_domains` parameter on `DynamicFetcher`/`StealthyFetcher` to block requests to specific domains (subdomains matched automatically).
* **Automatic retries**: Browser fetchers now retry on failure with `retries` (default: 3) and `retry_delay` (default: 1s) parameters. Includes proxy-aware error detection.
* **Response metadata**: `Response.meta` dict automatically stores the proxy used, and merges request metadata.
* **Response.follow()**: Create follow-up `Request` objects with automatic referer flow, designed for the spider system.
* **No autoplay**: Browser sessions are now blocking autoplay content, which caused issues before.
* **Speed**: Improved stealth and speed by adjusting browser flags.

### 🔧 Bug Fixes & Improvements {#v0.4-bug-fixes-improvements}
- **Parser optimization**: Optimized the parser for repeated operations, improving performance.
- **Errored pages**: Fixed a bug that caused the browser to not close when pages gave errors.
- **Empty body**: Handle responses with empty body.
- **Playwright loop**: Solving an issue with leaving the Playwright loop open when CDP connection fails
- **Type safety**: Fixed all mypy errors and added type hints across untyped function bodies. Added mypy and pyright to the CI workflow.

### ⚠️ Breaking Changes {#v0.4-breaking-changes}

* **`css_first`/`xpath_first` removed**: Use `css('.selector').first`, `css('.selector')[0]`, or `css('.selector').get()` instead.
* **All selection now returns `Selectors`**: `css('::text')`, `xpath('//text()')`, `css('::attr(href)')`, and `xpath('//@href')` now return `Selectors` (wrapping text nodes in `Selector` objects with `tag="#text"`) instead of `TextHandlers`. This makes the API consistent across all selection methods and the type hints.
* **`Response.body` is always `bytes`**: Previously could be `str` or `bytes`, now always returns `bytes`.
* **`get()`/`getall()` behavior**: On `Selector`: `get()` returns `TextHandler` (serialized HTML or text value), `getall()` returns `TextHandlers`. Aliases: `extract_first = get`, `extract = getall`. Old `get_all()` on `Selectors` is removed.
* **`Selectors.first`/`.last`**: Safe accessors that return `Selector | None` instead of raising `IndexError`.
* **Internal constants renamed**: `DEFAULT_FLAGS` → `DEFAULT_ARGS`, `DEFAULT_STEALTH_FLAGS` → `STEALTH_ARGS`, `HARMFUL_DEFAULT_ARGS` → `HARMFUL_ARGS`, `DEFAULT_DISABLED_RESOURCES` → `EXTRA_RESOURCES`.

### 🔨 Other Changes {#v0.4-other-changes}

* **Dependency changes**: Replaced `tldextract` with `tld`, removed internal `_html_utils.py` in favor of `w3lib.html.replace_entities`, added `typing_extensions` as a hard requirement.
* **Docs overhaul**: Full switch from MkDocs to Zensical, new spider documentation section, updated all existing pages, and added new API references.


**A minor maintenance update to fix issues that happened with some devices in v0.3.13**

- Pinned down the last version of browserforge to solve the issue with old header models for users with an already old browserforge version.


**This is a big update with many improvements across many places, but also many breaking changes for good reasons. Please read the below before updating**


* Previously, we were using patchright in the stealth mode inside `DynamicFetcher` and its session classes. Now we removed the stealth mode from them and started using patchright inside `StealthyFetcher` and its session classes, with A LOT of improvements, as you will see, improving the stealth overall on top of patchright.

**This makes `StealthyFetcher` and its session classes 101% faster than before, use less memory and space, and have ~400 lines of code shorter, but, most importantly, are more stable than when we used Camoufox before.**


### Breaking changes {#v0.3.13-breaking-changes}
1. The `stealth` argument was removed from the `DynamicFetcher` class and its session class, while the `hide_canvas` argument was moved to the `StealthyFetcher` and its session classes.
2.  The `disable_webgl` argument has been moved from `DynamicFetcher` to the `StealthyFetcher` class and renamed as `allow_webgl`. All session classes as well.
3. The `StealthyFetcher` class is now basically the new stealthy version of `DynamicFetcher`, so the following arguments are removed: `block_images`, `humanize`, `addons`, `os_randomize`, `disable_ads`, and `geoip`. I tried to replicate them in Chromium, but each had its own problem. This might change with upcoming releases before v0.4.

Now to the good news, we have improved and fixed a lot of stuff :)

### Improvements {#v0.3.13-improvements}
- You already know that the `StealthyFetcher` class and its session classes are now 101% faster than before, but now also the `DynamicFetcher` class and its session class are 20% faster.
- Cloudflare's solver algorithm has been improved over before now to finish faster and handle more cases. Also, thanks to the new refactor, expect the solver to solve the captcha twice as fast!
- All fetchers now use less memory.
- The MCP server now uses fewer tokens to save more money!
- The Docker image is now 60% smaller.
- The whole documentation website has been updated with the new stuff. At the same time, it was made more explicit, many sections were shortened, more examples were added, missing arguments were included, the API reference section was updated with graphs, and many other improvements were made. The Website now loads 130% faster, uses less data, and is better for SEO.

### Fixes {#v0.3.13-fixes}
- Added the arguments that were missing before in the Web Scraping shell shortcuts and made them more accurate.
- Fixed the issue where the `google_search` argument was creating a Google referrer even if the URL is a localhost/IP.


### What's Changed {#v0.3.12-what-s-changed}
- Added a new argument to `DynamicSession`/`AsyncDynamicSession` classes called `timezone_id`, which allows you to set the timezone of the browser so that it matches the timezone of the Proxy/VPN you are using. That way, the websites can't detect that you are using a proxy through the timezone mismatch technique.
- Improved the automated conversion of response to JSON.
- Renamed the internal function `__create__` to `start` inside fetchers' session classes to make it easier to use them outside the `with` context.
- Updated `curl_cffi` and other deps to the latest versions.


### What's Changed {#v0.3.11-what-s-changed}
- Added a better logic for handling timeout errors when the `network_idle` argument is used on an unstable website (websites with media playing, etc.)
- Fixed the autocompletion for the `stealthy_fetch` shortcut in the Web Scraping Shell


**A maintenance update with many significant changes and possible breaking changes**

- **Solved** a logical issue with overriding session-level parameters with request-level parameters in all browser-based fetchers that was present since v0.3
- **Fixed** the signatures of the shortcuts in the interactive web scraping shell, which made a perfect autocompletion experience for the shortcuts in the shell. This issue has been present since v0.3 as well.
- **Pumped up** the version for the Maxmind database, which will improve the `geoip` argument for `StealthyFetcher` and its session classes.
- **Updated** all used browser versions to the latest available ones.
- **BREAKING** - all fetchers had gone through a big refactor, which resulted in some interesting things that might break your code:
    2. The validation for all fetchers and their session classes became much faster, which will reflect on their overall speed.
    3. To achieve this, now all fetchers can't accept standard arguments other than the `url` argument; the rest of the arguments must be keyword-arguments so your code must be like `Fetcher.get('https://google.com', stealthy_headers=True)` not `Fetcher.get('https://google.com', True)` if you were doing that for some reason!
    4. An annoying difference between browser-based fetchers and their session classes since v0.3 was that the argument used to pass custom parser settings per request was called `custom_config`, while it was named `selector_config` in the session classes. This refactor allowed us to unify the naming to `selector_config` without breaking your code, so the main one is now `selector_config` with backward compatibility for the `custom_config` argument. The autocompletion support will be available only for the `selector_config` argument.
    5. Also, to achieve all of this, we had to make the type hints of the fetchers' functions dynamically generated, so if you don't get a proper autocompletion in your IDE, make sure you are using a modern version of it. We have tested almost all known IDEs/editors.

> We have also updated all benchmark tables with the current numbers against the latest versions of all alternative libraries.


**A new update with many important changes**

### 🚀 New Stuff and quality of life changes {#v0.3.9-new-stuff-and-quality-of-life-changes}
- Now the `impersonate` argument in `Fetcher` and `FetcherSession` can accept a list of browsers that the library will choose a random browser from them with each request.

```python

with FetcherSession(impersonate=['chrome', 'firefox', 'safari']) as s:
```

- A new argument to the `clean` method in `TextHandler` to remove html entities from the current text easily.
- Huge improvements to the documentation with more precise explanations of many parts and automatic translations of the main `README.md` file.

### 🐛 Bug Fixes {#v0.3.9-bug-fixes}
- Fixed a big issue with retrieving responses from browser-based fetchers. Now, there is intelligent content type detection that ensures `response.body` contains the rendered browser content only if the content is HTML; otherwise, it contains the raw content of the last request made. This allows you to download binary files and text-based files without having to find them wrapped in HTML tags, while being able to retrieve the rendered content you want from the website when fetching it.

### 🔨 Misc {#v0.3.9-misc}
- Updated the contributing guide to make it clearer and easier.
- Add a new workflow to enforce code quality tools (Same ones used as pre-commit hooks).


**A new update with many important changes**

### 🚀 New Stuff and quality of life changes {#v0.3.8-new-stuff-and-quality-of-life-changes}
- For all browser-based fetchers: websites that never finish loading their requests won't crash the code now if you used `network_idle` with them.
- The logic for collecting/checking for page content in browser-based fetchers has been changed to make browsers more stable on Windows systems now, as Linux/MacOS (All this difference in behaviour is because of Playwright's different implementation on Windows systems).
- Refactored all the validation logic, which made all requests done from all browser-based fetchers faster by 8-15%
- A New option called `extra_flags` has been added to `DynamicFetcher` and its session to allow users to add custom Chrome flags to the existing ones while launching the browser.

### 🐛 Bug Fixes {#v0.3.8-bug-fixes}
- Fixed a typo in `load_dom` in DynamicSession's async_fetch
- Fixed an issue with Cloudflare solver that made the solver wait forever for embedded captchas that don't disappear after solving. Now it will wait for the captcha to disappear for 30 seconds, then assume it's the type that doesn't disappear (Fixes #100 )

### 🔨 Misc {#v0.3.8-misc}
- Now the Docker image is automatically pushed to Dockerhub and GitHub's container registry for user convenience.


**A new update with many important changes**

### 🚀 New Stuff and quality of life changes {#v0.3.7-new-stuff-and-quality-of-life-changes}
- Reworked `solve_cloudflare` argument in `StealthyFetcher` to make it able to solve all kinds of custom implementations of Turnstile.
- Refactored the entire codebase to be acceptable by Pyright, so expect a flawless IDE experience now with all software and many bugs solved.
- Refactored the requests logic to be cleaner and faster (Also solves #97 )
- Added a new option `user_data_dir` to all browser-based session classes to allow the user to reuse the browser session data (cookies/storage/etc...) from previous sessions. Leaving it will cause Playwright to use a random directory on each run, as was happening before.
- Added a new customization option `additional_args` to `Dynamic fetcher` and its session class to enable the user to pass extra arguments to Playwright's context, as we had with `StealthyFetcher` before.
- The route logic for collecting the last navigation response for all browsers has been improved, which allows the raw responses to be passed to the parser before being processed by the browsers as before. This will be very helpful with text/JSON responses.

### 🐛 Bug Fixes {#v0.3.7-bug-fixes}
- The rework of the route logic solved an issue with retrieving the content of unstable websites on some Windows devices.
- All the refactors that happened in this version solved a lot of bugs along the way that were hard to spot before, and weird autocompletion issues with some IDEs.
- Many fixes to the documentation website


### 🚀 New Stuff {#v0.3.6-new-stuff}
- Improved the `solve_cloudflare` argument in `StealthyFetcher` and its session classes to be able to solve all types of both Turnstile and interstitial Cloudflare challenges 🎉
- Now the MCP server has the option to use `Streamable HTTP`, so you can easily expose the server.
- Added Docker support, so now an image is built and pushed to Docker Hub automatically with each release (contains all browsers)

### 🐛 Bug Fixes {#v0.3.6-bug-fixes}
- Fixed an encoding issue with the parser that happened in some cases (the famous `invalid start byte` error)
- Restructured multiple parts of the library to fix some memory leaks, so now enjoy noticably lower memory usage based on your config (Also solves #92 )
- Improved type annotation in many parts of the code so you can have a better IDE experience (Also solves #93 )


**Necessary release that fixes multiple issues**

### 🚀 New Stuff {#v0.3.5-new-stuff}
- All browser-based fetchers (`DynamicFetcher`/`StealthyFetcher`/...) and their session classes are now fetching websites 15-20%:
    1. Page management is now much faster due to the logic improvement by @AbdullahY36 in #87
    2. Optimized the validation logic overall and improved page creation for sync fetches, which together introduced a lot of speed improvements

- Big improvements to the stealth mode in `DynamicFetcher` and its session classes by replacing `rebrowser-playwright` with `PatchRight`:
    1. Before this update, `rebrowser-playwright` was turned off when you enabled `stealth` and `real_chrome` because they weren't doing well together, but now we don't have this issue with `PatchRight`
    2. You can now interact with Closed-Shadow Roots since `PatchRight` can handle them automatically.

### 🐛 Bug Fixes {#v0.3.5-bug-fixes}
- Fixed a bug that happens while using the `re` method from the `Selectors` class.
- Fixed a bug with `uncurl` and `curl2fetcher` commands in the Web Scraping Shell that made curl's `--data-raw` flag parse incorrectly.
- Fixed a bug with the `view` command in the Web Scraping Shell that depended on the website's encoding to happen.
- Fixed a bug with content converting that affected the `mcp` mode and `extract` commands.

### New Contributors {#v0.3.5-new-contributors}
- @AbdullahY36 made their first contribution in #87


**Necessary release that fixes multiple issues**

### 🚀 New Stuff {#v0.3.4-new-stuff}
- Added all the fetchers session classes to the interactive shell to be available right away without import.

### 🐛 Bug Fixes {#v0.3.4-bug-fixes}
- Added a workaround for a bug with the Playwright API on Windows that happened while retrieving content while solving Cloudflare.
- Fixed an encoding issue with the `view` command in the interactive shell
- Fixed a bug with the `max_pages` argument in `AsyncStealthySession` that was crashing the code.
- Fixed an issue that happened with the last updates that made the `html_content` and `prettify` properties in the `Selector` class return bytes, depending on the encoding. Both are returning strings as they were.


- Removed the logic that is removing the default browser tab on browser-based fetchers since it caused a crashing error (Not happening on Mac, only managed to produce on Windows and Linux)


Release Notes for v0.3.2

### 🚀 New Stuff {#v0.3.2-new-stuff}

- **Per-page configuration in sessions**: Session classes for browser fetchers now support individual configuration per page in sessions. All fetch-level parameters are now validated like session-level ones. More details on the documentation website [here](fetching/stealthy.md#full-list-of-arguments)
    <br>Example:

    ```python
    with StealthySession(headless=True, solve_cloudflare=True) as session:
        page = session.fetch('https://nopecha.com/demo/cloudflare', google_search=False)
    ```

- **Improved browser-based fetchers**
    - A new option to control whether to wait for JavaScript execution to finish in pages or not (it's enabled by default now, as it was before)

        ```python
        with DynamicSession(headless=True, disable_resources=False, network_idle=True) as session:
           page = session.fetch('https://quotes.toscrape.com/', load_dom=False)
        ```

    - The Stealth mode is now more reliable in `DynamicFetcher` and its session classes.
    - Both `DynamicFetcher` and `StealthyFetcher` are now using fewer resources (Automatically finding and closing the default tab opened by Persistent contexts in Playwright API)
    - Fixed a vital logic bug in browser-based fetchers' pages rotation - previous pages are now replaced with fresh ones. (Tabs that get reused in rotation are possibly contaminated from previous settings used on them)
    - `StealthyFetcher` and its session classes are now slightly faster (5%)

- **Enhanced `.body` property**: Now returns the passed content as-is without processing, enabling file downloads and handling non-HTML requests. Below is an example of downloading a photo:

    ```python

    with open(file='poster.png', mode='wb') as f:
        f.write(page.body)
    ```

### 🐛 Bug Fixes {#v0.3.2-bug-fixes}

- **Encoding issues resolved**: Fixed multiple encoding problems that happened with some websites in parser, mcp mode, and extract commands (Also solves #80 and #81)
- **Faster parsing**: Due to many changes here and there, the library is now faster, and it's reflected in the updated benchmarks

### 🔨 Misc {#v0.3.2-misc}

- **Updated benchmarks**: Refreshed performance benchmarks to compare the current speed improvements to the latest versions of similar libraries
- **Refactored a lot of the code and replaced dead code with better implementations**: Fewer code, cleaner code, easier maintenance
- **Added YouTube video**: Included video content for MCP documentation.
- **A new issues template**: Easy new template for users who can't use the current templates.
- **CI workflow optimization**: Tests workflow now skips runs when only documentation or non-code files are changed.
- **Updated dependencies**: Bumped up various dependencies to the latest versions.
- **Code style improvements**: Applied new ruff rules across all files.
- **Pre-commit hooks**: Updated pre-commit configuration.

### 🎯 Breaking Changes {#v0.3.2-breaking-changes}

- Removed `max_pages` parameter from sync `StealthySession` to match `DynamicSession` (it's meaningless to have in the sync version)


2. Added a new argument to all browser-based fetchers and their session classes to add a JS file to be executed on page creation (#56) :

```python

StealthyFetcher.fetch('https://example.com', init_script="/absolute/path/to/js/script.js")
```


🎉 **Major Release - Complete Architecture Overhaul**


This release includes multiple breaking changes; please review the release notes carefully.

### 🚀 Major New Features {#v0.3-major-new-features}

#### Session-Based Architecture {#v0.3-session-based-architecture}
- **New Session Classes**: Complete rewrite introducing persistent session support
    - `FetcherSession` - HTTP requests with persistent state management that works with both sync and async code
    - `DynamicSession`/`AsyncDynamicSession` - Browser automation while keeping the browser open till you finish
    - `StealthySession`/`AsyncStealthySession` - Stealth browsing while keeping the browser open till you finish
- **Async Browser Tabs Management**: A new pool of tabs feature through the `max_pages` argument that rotates browser tabs for concurrent browser fetches
- **Concurrent Sessions**: Run multiple isolated sessions simultaneously

Refer to the `Fetching` section on the website for more details.

#### A lot of new stealth/anti-bot Capabilities {#v0.3-a-lot-of-new-stealth-anti-bot-capabilities}
- **🤖 Cloudflare Solver**: Automatic [Cloudflare Turnstile challenge solving](fetching/stealthy.md#cloudflare-and-stealth-options) in `StealthyFetcher` and its session classes
- **Browser fingerprint impersonation**: Mimic real browsers' TLS fingerprints, version-matching browser headers, HTTP/3 support, and more with the all-new [Fetcher](fetching/static.md) class
- **Improved stealth mode**: The stealth mode for `DynamicFetcher` and its session classes is now more robust and reliable (AKA `PlayWrightFetcher`)

#### AI Integration & MCP Server {#v0.3-ai-integration-mcp-server}
- **Built-in MCP Server**: Model Context Protocol server for AI-assisted web scraping
- **6 Powerful Tools**: `get`, `bulk_get`, `fetch`, `bulk_fetch`, `stealthy_fetch`, `bulk_stealthy_fetch`
- **Smart Content Extraction**: Convert web pages/elements to Markdown, HTML, or extract a clean version of the text content
- **Anti-Bot Bypass**: Handle Cloudflare Turnstile and other protections
- **Proxy Support**: Use proxies for anonymity and geo-targeting
- **Browser Impersonation**: Mimic real browsers with TLS fingerprinting, real browser headers matching that version, and more
- **Parallel Processing**: Scrape multiple URLs concurrently for efficiency
- [and more...](ai/mcp-server.md)

#### New Interactive Web Scraping Shell {#v0.3-new-interactive-web-scraping-shell}
- **A New Shell**: Custom IPython shell with many smart Built-in Shortcuts like `get`, `post`, `put`, `delete`, `fetch`, and `stealthy_fetch`
- **Smart Page Management**: New commands `page` and `pages` to automatically store the current page and history for all requests done through the shell
- **Curl Integration**: Convert browser DevTools curl commands with `uncurl` and `curl2fetcher` functions to `Fetcher` requests
- [and more...](cli/interactive-shell.md)

#### Scrape from the terminal without programming {#v0.3-scrape-from-the-terminal-without-programming}
- **New Extract Commands**: Terminal-based scraping without programming
- **Downloads web pages** and saves their content to files.
- **Converts HTML to readable formats** like Markdown, keeps it as HTML, or just extracts the text content of the page.
- **Supports custom CSS selectors** to extract specific parts of the page.
- **Handles HTTP requests and fetching through browsers.**
- **Highly customizable** with custom headers, cookies, proxies, and the rest of the options. Almost all the options available through the code are also accessible through the terminal.
- [and more...](cli/extract-commands.md)

### 🔧 Technical Improvements {#v0.3-technical-improvements}

#### Performance Enhancements {#v0.3-performance-enhancements}
- **Fetcher is now 4 times faster** - Yes you have read it right!
- **DynamicFetcher is now ~60% faster** - A much faster version depending on your config (especially stealth mode)
- **StealthyFetcher is now 20–30% faster** - Using the new structure, and starting to use our implementation instead of `Camoufox` Python interface
- **50%+ combined speed gains** across core selection methods (`find_by_text`, `find_similar`, `find_by_regex`, `relocate`, etc.) 🚀
- **~10% CSS/XPath first methods speed increase** - `css_first` and `xpath_first` are now faster than `css` and `xpath`
- **40% faster `get_all_text()` method** for content extraction
- **20% speed improvement** in adaptive element relocation
- **Navigation properties optimization** - Properties like `next`, `previous`, `below_elements`, and more are now noticeably faster
- **5x faster text cleaning** operations
- **Memory efficiency improvements** with optimized imports and reduced overhead
- **⚡ Lightning-fast imports**: Reduced startup time with optimized module loading

#### Architecture/Code Quality, and Quality of life {#v0.3-architecture-code-quality-and-quality-of-life}
- **Persistent Context**: All browser-based fetchers now use persistent context by default. (Solves #64 too)
- **Using msgspec to validate all browser-based fetchers very fast** before running the requests, so now it's easier to debug errors.
- **All cookies** returned from fetchers are now matching the format accepted by the same fetcher. So you can retrieve cookies and pass them again to all fetchers and their session classes.
- **Faster linting and formatting** due to migrating to `ruff`
- **Modern Build System**: Migrated from setup.py to pyproject.toml 📦
- **Better GitHub actions and workflows** for smoother development and testing
- **🎨 Enhanced Type Hints**: Complete type coverage with modern Python standards for better IDE support and reliability
- **Cleaner Codebase**: Removed dead code and optimized core functions 🧹
- **🚀 Backward Compatibility**: Added shortcuts to maintain compatibility with older code

### Breaking Changes {#v0.3-breaking-changes}

#### Minimum Python Version {#v0.3-minimum-python-version}
- **Python 3.10+ Required**: Dropped support for Python 3.9 and below

#### Class and Method Naming {#v0.3-class-and-method-naming}
These renamings are intended to improve clarity and consistency, particularly for new users.

- **`Adaptor` → `Selector`**: Core parsing class renamed (But still can be imported as `Adaptor` for backward compatibility)
- **`Adaptors` → `Selectors`**: Collection class renamed (But still can be imported as `Adaptors` for backward compatibility)
- **`auto_match` → `adaptive`**: Parameter renamed across all methods
- **`adaptor_arguments` → `selector_config`**: Configuration parameter renamed
- **`automatch_domain` → `adaptive_domain`**: Domain parameter renamed
- **`additional_arguments` → `additional_args`**: Shortened parameter name
- **⚠️ `text/body` → `content`**: Selector constructor parameter is now accepting both `str` and `bytes` format
- **`PlayWrightFetcher` → `DynamicFetcher`**: Browser automation class renamed (But still can be imported as `PlayWrightFetcher` for backward compatibility)
- **DynamicFetcher doesn't have the NSTBrowser logic/arguments anymore** since it's pointless to leave this logic now anyway.
- **StealthyFetcher's headless argument can't accept 'virtual' as an argument anymore** since we are not using Camoufox's library right now in anything other than getting the browser installation path and the rest of the launch options

### 🐛 Bug Fixes {#v0.3-bug-fixes}

- Fixed nested children counting in ignored tags for `get_all_text` (#61)
- Fixed the issue with installation due to spaces in Python's executable path (#57)
- Resolved threading issues in storage with recursion handling while the adaptive feature is enabled
- Fixed argument precedence issues using the Sentinel pattern in `FetcherSession`
- Resolved proxy type handling in `StealthyFetcher`
- Fixed `referer` and `google_search` argument conflicts
- Fixed async stealth script injection problems



### What's changed {#v0.2.99-what-s-changed}
#### New full documentation website {#v0.2.99-new-full-documentation-website}
- Yup, finally 😄 Check it out from [here](index.md)
#### Unified import logic for fetchers {#v0.2.99-unified-import-logic-for-fetchers}
#### Breaking change: automatch is now turned off by default {#v0.2.99-breaking-change-automatch-is-now-turned-off-by-default}
- Now there's new logic to enable automatch from fetchers or other parsing options. Check out the [documentation page](fetching/choosing.md#parser-configuration-in-all-fetchers) for details.
>  Old imports and logic are left usable with a warning for backward compatibility.
#### New options added to fetchers {#v0.2.99-new-options-added-to-fetchers}
- Now, both `StealthyFetcher` and `PlayWrightFetcher` have a new argument while fetching called `wait`. This makes the fetcher wait/sleep for a specific period (milliseconds) before closing the page and returning the response to you.
#### Bugs squashed {#v0.2.99-bugs-squashed}
- Fixed a bug in `async_fetch` in both `StealthyFetcher` and `PlayWrightFetcher` classes, with catching redirections.

**_Thanks for all your support and donations!_**



### What's changed {#v0.2.98-what-s-changed}
#### Various memory usage and speed optimizations {#v0.2.98-various-memory-usage-and-speed-optimizations}
- All selection methods' memory usage is ~40% of previous memory usage and the speed slightly increased.
- Implemented Lazy loading for all submodules of the library so now what you use is what you load, for example:
- The last update made the library use ~32% memory it used before with a large requests pool, now we adjusted the caching further to use even less than that.
- Overall speed increase in the parser by a slight 2-5%

**_Thanks for all your support and donations!_**



### What's changed {#v0.2.97-what-s-changed}
#### Lower memory usage and small speed increase across all Fetchers. {#v0.2.97-lower-memory-usage-and-small-speed-increase-across-all-fetchers}
- With new limitations across the library over caching size you will notice significantly lower memory usage than before while doing large numbers of requests/operations.
- Refactored big parts of the fetchers to easier maintainability and small speed increase.

#### Bugs fixed {#v0.2.97-bugs-fixed}
- Fixed a bug in `TextHandler` where importing it alone and passing a non-string value converts it to an empty string. Now anything passed to `TextHandler` is automatically converted to a string before being converted to `TextHandler`, this is forced on any value passed -- `TextHandler` as the name implies is intended to work with strings only after all! (#45 )
- Fixed a bug where the `retries` arguments weren't taken into account in most AsyncFetcher methods.

#### Miscellaneous {#v0.2.97-miscellaneous}
- Update type hints for most arguments in all fetchers to be clearer and more accurate.

**_Thanks for all your support and donations!_**



### What's changed {#v0.2.96-what-s-changed}
2. Fixed a bug in `TextHandler` where slicing returned `TextHandlers` instead of `TextHandler` and fixed the type hint there (#41 )



### What's changed {#v0.2.95-what-s-changed}
1. Fixed a bug in `Fetcher` that made headers generated by the `stealthy_headers` argument overwrite some of the headers provided by the user like `Accept` (#39 )
2. Improved the headers generation logic a bit so it should give a slight speed boost.



### What's changed {#v0.2.94-what-s-changed}
1. Added the `history` property to all fetchers to show redirections (#32 )
2. Fixed the logic of the `case_sensitive` argument logic for all `re`/`re_first`. This may make your code return different results if you were using it (but you probably deserve it because you noticed it wasn't working as intended and didn't open an issue LOL)
3. Updated dependencies and enabled `coop` back again in the Camoufox engine (StealthyFetcher).



### What's changed {#v0.2.93-what-s-changed}
1. The return type is now consistent across all the parser engine so you will always get a return type as one of these `Adaptor`, `Adaptors`, `TextHandler`, `TextHandlers`, `None`, and a list in case you have mixed results like combined CSS selector. This allows a better coding experience with minimum manual type checking, makes the library more stable, and makes chaining methods always possible.
2. Most of the parser engine especially the `Adaptor` class got refactored to a cleaner version and most importantly a faster version. So now almost all the methods/properties, especially the searching methods, got a speed increase between 5-40%. Some methods got bigger speed boosts like `find_by_regex` got a ~60% speed boost! The automatch feature got a small ~5% speed boost.
3. Fixed logic bugs with the `find_all`/`find` methods that made the passed filters used in OR fashion and other times as an AND. So now all elements returned need to fulfill all filters you pass.
4. Now all regex-related methods return `TextHandler`/`TextHandlers` for easier methods chaining.
5. **Added a new** `below_elements` property that returns an `Adaptors` object of all elements under the current element in the DOM tree.
6. Now all methods/properties that were returning HTML source as string are now returning it as `TextHandler` so you can do regex easily on it etc...
7. StealthyFetcher is now a bit faster and more stealthy. Also, now it's possible to click Captchas in iframes like **Cloudflare Turnstile**.
8. The auto-completion and type hints improved a lot in nearly half the library. Especially `Adaptor`, `TextHandler`, and `TextHandlers`.
9. Now slicing `TextHandler`, accessing by index, or using the `split` method returns another `TextHandler` instead of the standard Python string. Now almost all standard string operations/methods return other `Texthandler` instead of standard string to make chaining methods/functions always possible.
10. Fixed some small bugs and typos. For example, the Fetcher async_put was doing post request instead of put request 😶‍🌫️
11. Improved the README a bit till I finish the documentation website.

This was supposed to be a small update till version 0.3 but thought to make it better.


### What's changed {#v0.2.92-what-s-changed}
- Now response returned by browser-based fetchers uses more reliable data sources in cases where the page loaded uses many Iframes.
- Fixed an inaccurate type hint in the parser.


### What's changed {#v0.2.91-what-s-changed}
- Fixed a bug where the logging fetch logging sentence was showing in the first request only.
- The default behavior for Playwright API while browsing a page is returning the first response that fulfills the load state given to the `goto` method `["load", "domcontentloaded", "networkidle"]` so if a website has a wait page like Cloudflare's one that redirects you to the real website afterward, Playwright will return the first status code which in this case would be something like 403. This update solves this issue for both `PlaywrightFetcher` and `StealthyFetcher` as both are using Playwright API so the result depends on Playwright's default behavior no more.
- Added support for proxies that use SOCKS proxies in the `Fetcher` class.
- Fixed the type hint for the `wait_selector_state` argument so now it will show the accurate values you should use while auto-completing.


### What's changed {#v0.2.9-what-s-changed}
##### New features {#v0.2.9-new-features}

```python
>> page = await StealthyFetcher().async_fetch('https://www.browserscan.net/bot-detection')  # the async version of fetch
>> page.status == 200
True
```

2. Now the `StealthyFetcher` class has the `geoip` argument in its fetch methods which when enabled makes the class automatically use IP's longitude, latitude, timezone, country, and locale, then spoof the WebRTC IP address. It will also calculate and spoof the browser's language based on the distribution of language speakers in the target region.
3. Added the `retries` argument to `Fetcher`/`AsyncFetcher` classes so now you can set the number of retries of each request done by `httpx`.
4. Added the `url_join` method to `Adaptor` and Fetchers which takes a relative URL and joins it with the current URL to generate an absolute full URL!
5. Added the `keep_cdata` method to `Adaptor` and Fetchers to stop the parser from removing cdata when needed.
6. Now `Adaptor`/`Response` `body` method returns the raw HTML response when possible (without processing it in the library).
7. Adding logging for the `Response` class so now when you use the Fetchers you will get a log that gives info about the response you got.
Example:

   ```python
   >> Fetcher.get('https://books.toscrape.com/index.html')
   [2024-12-16 13:33:36] INFO: Fetched (200) <GET https://books.toscrape.com/index.html> (referer: https://www.google.com/search?q=toscrape)
   >>
   ```

8. Now using all standard string methods on a `TextHandler` like `.replace()` will result in another `TextHandler`. It was returning the standard string before.
9. Big improvements to speed across the library and improvements to stealth in Fetchers classes overall.
11. Due to refactoring a lot of the code and using caching at the right positions, now doing requests in bulk will have a big speed increase.

##### Breaking changes {#v0.2.9-breaking-changes}
- Now the support for Python 3.8 has been dropped. (Mainly because Playwright stopped supporting it but it was a problematic version anyway)
- The `debug` argument has been removed from all the library, now if you want to set the library to debugging, do this after importing the library:

   ```python
   >>> import logging
   ```

##### Bugs Squashed {#v0.2.9-bugs-squashed}
1. Now WebGL is enabled by default as a lot of protections are checking if it's enabled now.
2. Some mistakes and typos in the docs/README.

##### Quality of life changes {#v0.2.9-quality-of-life-changes}
2. Restructured the tests folder into a cleaner structure and added tests for the new features. All the tests were rewritten to a cleaner version and more tests were added for higher coverage.
3. Refactored a big part of the code to be cleaner and easier to maintain.

> All these changes were part of the changes I decided before to add with 0.3 but decided to add them here because it will be some time till the next version. Now the next step is to finish the detailed documentation website and then work on version 0.3


### What's changed {#v0.2.8-what-s-changed}
- This is a small update that includes some must-have quality-of-life changes to the code and fixed a typo in the main README file (#20)


### What's changed {#v0.2.7-what-s-changed}
##### New features {#v0.2.7-new-features}
- Now you can enable and disable ads on `StealthyFetcher` with the `disable_ads` argument. This is enabled by default and it installs the `ublock origin` addon.
- Now you can set the locale used by `PlayWrightFetcher` with the `locale` argument. The default value is still `en-US`.
- Now the basic requests done through `Fetcher` can accept proxies in this format `http://username:password@localhost:8030`.
- The stealth mode improved a bit for `PlayWrightFetcher`.

##### Bugs Squashed/Improvements {#v0.2.7-bugs-squashed-improvements}
1. Now enabling proxies on the `PlayWrightFetcher` class is not tied to the `stealth` mode being on or off (Thanks to [@AbdullahY36](https://github.com/AbdullahY36) for pointing that out)


### What's changed {#v0.2.6-what-s-changed}
##### New features {#v0.2.6-new-features}
- Pumped up the version of headers generated for real browsers.

##### Bugs Squashed {#v0.2.6-bugs-squashed}
2. Now the `hide_canvas` argument is turned off by default as it's being detected by Google's ReCaptcha.


### What's changed {#v0.2.5-what-s-changed}

##### Bugs Squashed {#v0.2.5-bugs-squashed}
- Handled an error that happens with the 'wait_selector' argument if it resolved to more than 1 element. This affects the `StealthyFetcher` and the `PlayWrightFetcher` classes.

##### Quality of life {#v0.2.5-quality-of-life}
- Added more tests to cover new parts of the code and made tests run in threads.
- I updated the docs strings to be readable correctly on Sphinx's apidoc or similar tools.

##### New Contributors {#v0.2.5-new-contributors}


### What's changed {#v0.2.4-what-s-changed}

##### Bugs Squashed {#v0.2.4-bugs-squashed}
- Fixed a bug when retrieving response bytes after using the `network_idle` argument in both the `StealthyFetcher` and `PlayWrightFetcher` classes. <br/> That was causing the following error message:

    ```
    Response.body: Protocol error (Network.getResponseBody): No resource with given identifier found
    ```



### What's changed {#v0.2.3-what-s-changed}

##### Bugs Squashed {#v0.2.3-bugs-squashed}
- Fixed a bug with pip installation that prevented the stealth mode on PlayWright Fetcher from working entirely.


### What's changed {#v0.2.2-what-s-changed}
##### New features {#v0.2.2-new-features}
- Now if you don't want to pass arguments to the generated `Adaptor` object and want to use the default values, you can use this import instead for cleaner code

    ```python
    >> page = Fetcher.get('https://example.com', stealthy_headers=True)
    ```

    Otherwise

    ```python
    >> page = Fetcher(auto_match=False).get('https://example.com', stealthy_headers=True)
    ```

##### Bugs Squashed {#v0.2.2-bugs-squashed}
1. Fixed a bug with the `Response` object introduced with patch v0.2.1 yesterday that happened with some cases of nested selecting/parsing.


### What's changed {#v0.2.1-what-s-changed}
##### New features {#v0.2.1-new-features}
1. Now the `Response` object returned from all fetchers is the same as the `Adaptor` object except it has these added attributes: `status`, `reason`, `cookies`, `headers`, and `request_headers`. All `cookies`, `headers`, and `request_headers` are always of type `dictionary`. <br/>So your code can now become like:

    ```python
    >> page = Fetcher().get('https://example.com', stealthy_headers=True)
    >> print(page.status)
    200
    >> products = page.css('.product')
    ```

    Instead of before

    ```python
    >> fetcher = Fetcher().get('https://example.com', stealthy_headers=True)
    >> print(fetcher.status)
    200
    >> page = fetcher.adaptor
    >> products = page.css('.product')
    ```

    But I have left the `.adaptor` property working for backward compatibility.

2. Now both the `StealthyFetcher` and `PlayWrightFetcher` classes can take a `proxy` argument with the fetch method which accepts a string or a dictionary.

##### Bugs Squashed {#v0.2.1-bugs-squashed}
1. Fixed a bug that happens while passing headers with the `Fetcher` class.
2. Fixed a bug with parsing JSON responses passed from the fetcher-type classes.

##### Quality of life changes {#v0.2.1-quality-of-life-changes}


### What's changed {#v0.2-what-s-changed}
##### New features {#v0.2-new-features}
    - The `Fetcher` class for basic HTTP requests
    - The `StealthyFetcher` class is a completely stealthy fetcher that uses a [stealthy modified version of Firefox](https://github.com/daijro/camoufox).
    - The `PlayWrightFetcher` class that allows doing browser-based requests with Vanilla PlayWright, PlayWright with stealth mode made by me, Real browsers through CDP, and [NSTBrowser](https://app.nstbrowser.io/r/1vO5e5)'s [docker browserless](https://hub.docker.com/r/nstbrowser/browserless)!
2. Added the completely new `find_all`/`find` methods to find elements easily on the page with dark magic!
3. Added the methods `filter` and `search` to the `Adaptors` class for easier bulk operations on `Adaptor` object groups.
4. Added methods `css_first` and `xpath_first` methods for easier usage.
5. Added the new class type `TextHandlers` which is used for bulk operations on `TextHandler` objects like the `Adaptors` class.
6. Added `generate_full_css_selector` and `generate_full_xpath_selector` methods.

##### Bugs Squashed {#v0.2-bugs-squashed}
1. Now the `Adaptors` class version of `re_first` returns the first result that matches in all `Adaptor` objects inside instead of the faulty logic of returning the results of `re_first` of all `Adaptor` objects.
2. Now if the user selects a text-type content to be returned from selected elements (like css `::text` function) with any method like `.css` or `.xpath`. The `Adaptor` object will return the `TextHandlers` class instead of returning a list of strings like before. So now you can do `page.css('something::text').re_first(r'regex_pattern').json()` instead of `page.css('something::text')[0].re_first(r'regex_pattern').json()`
3. Now `Adaptor`/`Adaptors` re/re_first arguments are consistent with the `TextHandler` ones. So now you have `clean_match` and `case_sensitive` arguments.
4. Now the `auto_match` argument is enabled by default in the initialization of `Adaptor` but still you have to enable it while selecting elements if you want to enable it. (Not a bug but a design decision)

##### Quality of life changes {#v0.2-quality-of-life-changes}
1. Renamed both `css_selector` and `xpath_selector` methods to `generate_css_selector` and `generate_xpath_selector` for clarity and to not interrupt the auto-completion while coding.
2. Restructured most of the old code into a `core` subpackage and other design decisions for cleaner and easier maintenance in the future.
3. Restructured the tests folder into a cleaner structure and added tests for the new features. Also now tox environments are cached on GitHub for faster automated tests with each commit.


**Changelog**:

- Fixed a bug where the `keep_comments` argument is not working as intended.
- Adjusted the text function to automatically remove HTML comments from elements before extracting its text to prevent Lxml different behavior, for example:

    ```python
    >>> page = Adaptor('<span>CONDITION: <!-- -->Excellent</span>', keep_comments=True)
    >>> page.css('span::text')
    ['CONDITION: ', 'Excellent']
    ```

    previously would result in this because of Lxml default behavior but now it would return the full text 'CONDITION: Excellent'
    This behavior is known with parsel\scrapy as well so wanted to handle it here.



Minor fixes


