
<h1 align="center">
        <picture>
        </picture>
    </a>
    <br>
    <small>轻松抓取现代网站</small>
</h1>

<p align="center">
    <br/>
    <a href="https://discord.gg/EMgGbDceNQ" alt="Discord" target="_blank">
      <img alt="Discord" src="https://img.shields.io/discord/1360786381042880532?style=social&logo=discord&link=https%3A%2F%2Fdiscord.gg%2FEMgGbDceNQ">
    </a>
    </a>
    <br/>
</p>

<p align="center">
    &middot;
    &middot;
    &middot;
    &middot;
    &middot;
</p>


抓取静态页面、运行 JavaScript、操作网站，并从网站的 API 中提取数据。构建爬虫时，可以复用会话、轮换代理、自动重试、暂停和恢复任务，还能直接导出数据。




从单个页面开始：

```python

page = Fetcher.get('https://quotes.toscrape.com/')
quotes = page.css('.quote .text::text').getall()
print(quotes)
```

也可以用 Spider 抓取更多页面：

```python

class QuotesSpider(Spider):
    name = "quotes"
    start_urls = ["https://quotes.toscrape.com/"]

    async def parse(self, response: Response):
        for quote in response.css('.quote'):
            yield {
                "text": quote.css('.text::text').get(),
                "author": quote.css('.author::text').get(),
            }

result = QuotesSpider().start()
print(len(result.items))
result.items.to_json("quotes.json")
```

输出 `10`，并将名言和作者保存到 `quotes.json`。

<p align="center">
    </a>
</p>

# 铂金赞助商
<table>
  <tr>
    <td width="200">
      </a>
    </td>
    <td>
    </td>
  </tr>
  <tr>
    <td width="200">
      </a>
    </td>
    <td>
    </td>
  </tr>
  <tr>
    <td width="200">
      </a>
    </td>
    <td>
        <b>Evomi</b>
      </a>：住宅代理低至 0.49 美元/GB。提供指纹全面伪装的 Chromium 抓取浏览器，配备住宅 IP，并支持自动处理验证码和绕过反机器人防护。</br>
      <b>Scraper API 轻松获取结果。支持 MCP 和 N8N 集成。</b>
    </td>
  </tr>
  <tr>
    <td width="200">
      </a>
    </td>
    <td>
    </td>
  </tr>
  <tr>
    <td width="200">
      </a>
    </td>
        <b>Hyper Solutions</b>
      </a> 提供 API 端点，生成适用于 <b>Akamai</b>、<b>DataDome</b>、<b>Kasada</b> 和 <b>Incapsula</b> 的有效 antibot 令牌。简单的 API 调用，无需浏览器自动化。 </td>
  </tr>
  <tr>
    <td width="200">
      </a>
    </td>
    <td>
    </td>
  </tr>
  <tr>
    <td width="200">
      </a>
    </td>
    <td>
    </td>
  </tr>
  <tr>
    <td width="200">
      </a>
    </td>
    <td>
    </td>
  </tr>
  <tr>
    <td width="200">
      </a>
    </td>
    <td>
    </td>
  </tr>
  <tr>
    <td width="200">
      <a href="https://www.goproxies.com/" target="_blank" title="Reliable search data, without the CAPTCHA headache.">
      </a>
    </td>
    <td>
    <a href="https://www.goproxies.com/" target="_blank">GoProxies</a> 为您的项目提供覆盖 200 多个地区的 8000 万+ 住宅 IP，带来快速可靠的连接、精准的地理位置定向，以及适合各种规模企业的灵活套餐。
    </td>
  </tr>
  <tr>
    <td width="200">
      </a>
    </td>
    <td>
    </td>
  </tr>
</table>

# 赞助商

<!-- sponsors -->


<br/>



<!-- /sponsors -->


---

## 主要功能

### Spider：完整的爬虫框架

- 🕷️ **类似 Scrapy 的 Spider API**：使用 `start_urls`、异步 `parse` 回调，以及 `Request` 和 `Response` 对象定义爬虫。
- ⚡ **并发爬取**：设置并发请求数、每个域名的并发上限，以及下载间隔。
- 🔄 **多种会话**：在同一个爬虫中使用 HTTP 请求和隐身无头浏览器。按会话 ID 将请求交给不同的会话处理。
- 💾 **暂停和恢复**：用 `crawldir` 保存待处理请求和已访问的 URL。按 Ctrl+C 安全暂停，再用同一个目录启动即可继续。
- 📡 **流式输出**：通过 `async for item in spider.stream()` 在数据提取后立即接收它，并查看实时统计信息。适合界面、数据处理流程和长时间运行的任务。
- 🛡️ **识别被拦截的请求**：自动检测并重试被拦截的请求，也可以自定义处理逻辑。
- 🚦 **AutoThrottle**：根据网站的响应速度，自动调整每个域名的请求间隔。如果网站拦截请求或限制频率，就将间隔加倍，或遵守 `Retry-After` 指定的等待时间。之后再逐步加快。
- 🤖 **遵守 robots.txt**：启用 `robots_txt_obey`，即可遵守 `Disallow`、`Crawl-delay` 和 `Request-rate`。规则按域名缓存。
- 🧪 **开发模式**：首次运行时将响应保存到磁盘，之后直接复用。这样可以修改 `parse()`，而不必再次请求服务器。
- 🧩 **现成的爬虫模板**：使用 `CrawlSpider` 按规则跟踪链接，使用 `SitemapSpider` 从 sitemap 或 robots.txt 开始爬取，使用 `XMLFeedSpider` 和 `CSVFeedSpider` 读取 XML、RSS 和 CSV 数据源，或使用 `ShopifySpider` 获取公开 Shopify 商店的商品，每个商品变体生成一条数据。
- 🔗 **提取链接**：`LinkExtractor` 可用模式允许或排除链接，过滤域名和文件扩展名，用 CSS 或 XPath 限定范围，并规范化 URL。它既可配合模板使用，也可单独使用。
- 📦 **内置导出**：用钩子和自己的处理流程导出数据，或使用内置的 JSON、JSONL、CSV 和 XML 方法：`result.items.to_json()`、`to_jsonl()`、`to_csv()` 和 `to_xml()`。

### 使用会话获取页面

- **HTTP 请求**：用 `Fetcher` 发送快速、隐蔽的 HTTP 请求。支持模拟浏览器的 TLS 指纹和请求头，也支持 HTTP/3。
- **动态加载**：用 `StealthyFetcher` 的完整浏览器自动化功能抓取动态网站。支持 Playwright 的 Chromium 和 Google Chrome。
- **绕过反爬检测**：`StealthyFetcher` 隐藏自动化特征并模拟浏览器指纹，能自动处理多种 Cloudflare Turnstile 和 Interstitial 验证。
- **会话管理**：`FetcherSession` 和 `StealthySession` 可在多次请求之间保留 Cookie 和状态。
- **代理轮换**：`ProxyRotator` 支持在所有会话类型中按顺序或自定义规则切换代理，也可以为单次请求指定代理。
- **拦截域名和广告**：拦截指定域名及其子域名的请求，或启用浏览器 Fetcher 的广告拦截功能。内置列表包含约 3,500 个已知广告和跟踪域名。
- **防止 DNS 泄漏**：启用 DNS-over-HTTPS，通过 Cloudflare 的 DoH 服务发送 DNS 查询，防止使用代理时泄漏 DNS。
- **记录后台 API 响应**：在浏览器会话中启用 `record_requests=True`，再用 `session.network.search(limit=None)` 搜索已保存的响应。无需重复请求，即可读取多次页面访问中的 API 数据和 HTTP 错误。历史记录有大小上限，只保存文本响应的内容。
- **异步支持**：所有 Fetcher 都支持异步操作，并提供专用的异步会话类。

### 解析页面和提取数据

- 🔄 **重新定位元素**：网站结构改变后，用相似度算法重新找到元素。
- 🎯 **灵活选择**：支持 CSS、XPath、过滤器、文本、正则表达式等方式。
- 🔍 **相似元素**：自动查找与已选元素相似的元素。

### AI 功能


### 快速且经过实际使用

- 🚀 **速度快**：经过优化，性能超过大多数 Python 网页抓取库。
- 🔋 **内存占用低**：使用优化的数据结构，并按需加载。
- ⚡ **快速输出 JSON**：速度是标准库的 10 倍。
- 🏗️ **经过实际检验**：测试覆盖率达 92%，全部代码都有类型注解。过去一年中，数百人每天用它提取数据。

### 开发和数据提取工具

- 🚀 **命令行使用**：无需写代码，就能提取 URL 的内容。
- 🛠️ **DOM 导航**：访问父元素、同级元素和子元素。
- 🧬 **文本处理**：支持正则表达式、文本清理和优化的字符串操作。
- 📝 **生成选择器**：为任意元素生成可靠的 CSS 和 XPath 选择器。
- 🔌 **熟悉的 API**：与 Scrapy 和 BeautifulSoup 相似，并支持 Scrapy 和 Parsel 使用的伪元素。
- 📘 **完整的类型注解**：帮助编辑器检查和补全代码。每次修改都会用 **PyRight** 和 **MyPy** 自动检查全部代码。
- 🔋 **现成的 Docker 镜像**：每次发布新版本时，自动构建并发布包含所有浏览器的 Docker 镜像。

## 入门

下面是一些常见用法。

### 基本用法
使用会话发送 HTTP 请求
```python

with FetcherSession(impersonate='chrome') as session:  # 使用 Chrome 的最新版本 TLS fingerprint
    page = session.get('https://quotes.toscrape.com/', stealthy_headers=True)
    quotes = page.css('.quote .text::text').getall()

# 或使用一次性请求
page = Fetcher.get('https://quotes.toscrape.com/')
quotes = page.css('.quote .text::text').getall()
```
隐身模式
```python

with StealthySession(headless=True, solve_cloudflare=True) as session:  # 保持浏览器打开直到完成
    page = session.fetch('https://nopecha.com/demo/cloudflare', google_search=False)
    data = page.css('#padded_content a').getall()

# 或使用一次性请求样式，为此请求打开浏览器，完成后关闭
page = StealthyFetcher.fetch('https://nopecha.com/demo/cloudflare', solve_cloudflare=True)
data = page.css('#padded_content a').getall()
```
完整的浏览器自动化
```python

with StealthySession(headless=True, disable_resources=False, network_idle=True) as session:  # 保持浏览器打开直到完成
    page = session.fetch('https://quotes.toscrape.com/', load_dom=False)
    data = page.xpath('//span[@class="text"]/text()').getall()  # 如果您偏好 XPath 选择器

# 或使用一次性请求样式，为此请求打开浏览器，完成后关闭
page = StealthyFetcher.fetch('https://quotes.toscrape.com/')
data = page.css('.quote .text::text').getall()
```

### Spider
构建支持并发请求、多种会话、暂停和恢复的完整爬虫：
```python

class QuotesSpider(Spider):
    name = "quotes"
    start_urls = ["https://quotes.toscrape.com/"]
    concurrent_requests = 10

    async def parse(self, response: Response):
        for quote in response.css('.quote'):
            yield {
                "text": quote.css('.text::text').get(),
                "author": quote.css('.author::text').get(),
            }

        next_page = response.css('.next a')
        if next_page:
            yield response.follow(next_page[0].attrib['href'])

result = QuotesSpider().start()
print(f"抓取了 {len(result.items)} 条引用")
result.items.to_json("quotes.json")
```
在同一个 Spider 中使用多种会话：
```python

class MultiSessionSpider(Spider):
    name = "multi"
    start_urls = ["https://example.com/"]

    def configure_sessions(self, manager):
        manager.add("fast", FetcherSession(impersonate="chrome"))
        manager.add("stealth", AsyncStealthySession(headless=True), lazy=True)

    async def parse(self, response: Response):
        for link in response.css('a::attr(href)').getall():
            # 将受保护的页面路由到隐秘 Session
            if "protected" in link:
                yield Request(link, sid="stealth")
            else:
                yield Request(link, sid="fast", callback=self.parse)  # 显式 callback
```
保存进度，就能暂停和恢复长时间运行的任务。这样启动 Spider：
```python
QuotesSpider(crawldir="./crawl_data").start()
```
设置 `crawldir` 后，按 Ctrl+C 保存待处理请求和已访问 URL。使用同一个 `crawldir` 重启即可继续。请单独保存提取的数据。

也可以使用现成的模板，例如获取整个 Shopify 商店的商品目录：
```python

class MyStore(ShopifySpider):
    target_website = "example.com"

result = MyStore().start()  # 店铺中的所有商品，每个变体一条记录
```
模板从公开的商品集合接口读取商品，每个商品变体生成一条数据。

### 高级解析与导航
```python

# 丰富的元素选择和导航
page = Fetcher.get('https://quotes.toscrape.com/')

# 使用多种选择方法获取引用
quotes = page.css('.quote')  # CSS 选择器
quotes = page.xpath('//div[@class="quote"]')  # XPath
quotes = page.find_all('div', {'class': 'quote'})  # BeautifulSoup 风格
# 等同于
quotes = page.find_all('div', class_='quote')
quotes = page.find_all(['div'], class_='quote')
quotes = page.find_all(class_='quote')  # 等等...
# 按文本内容查找元素
quotes = page.find_by_text('Albert Einstein', first_match=False)

# 高级导航
quote_text = page.css('.quote')[0].css('.text::text').get()
quote_texts = page.css('.quote').css('.text::text').getall()  # 链式选择器
first_quote = page.css('.quote')[0]
author = first_quote.css('.author::text').get()
next_quote = first_quote.next
parent_container = first_quote.parent

# 元素关系和相似性
similar_elements = first_quote.find_similar()
below_elements = first_quote.below_elements
```
也可以直接使用解析器，无需先获取网页：
```python

page = Selector("<html>...</html>")
```
用法相同。

### 异步会话示例
```python
import asyncio

async def main():
    async with FetcherSession(http3=True) as http_session:  # `FetcherSession` 能识别上下文，同时支持同步和异步用法
        page1 = await http_session.get('https://quotes.toscrape.com/')
        page2 = await http_session.get('https://quotes.toscrape.com/page/2/', impersonate='chrome')
        print(len(page1.css('.quote')), len(page2.css('.quote')))

    async with AsyncStealthySession(max_pages=2) as browser_session:
        urls = ['https://quotes.toscrape.com/js/', 'https://quotes.toscrape.com/js/page/2/']
        pages = await asyncio.gather(*(browser_session.fetch(url, wait_selector='.quote') for url in urls))
        print([len(page.css('.quote')) for page in pages])

asyncio.run(main())
```

## CLI 和交互式 Shell


[![asciicast](https://asciinema.org/a/736339.svg)](https://asciinema.org/a/736339)

启动交互式网页抓取 Shell：
```bash
```
无需编程即可将页面直接提取到文件。使用 `--css-selector` 选择内容，或用 `--ai-targeted` 选择并清理 `body` 内容。使用 `.txt` 输出文本、`.md` 输出 Markdown，或 `.html` 输出 HTML。
```bash
```

> [!NOTE]

## 性能测试


### 文本提取速度（5,000 个嵌套元素）

|---|:-----------------:|:---------:|:------------:|
| 2 |   Parsel/Scrapy   |   2.06    |    1.035     |
| 3 |     原生 Lxml      |   2.56    |    1.286     |
| 4 |      PyQuery      |   23.98   |     ~12x     |
| 5 |    Selectolax     |  197.02   |     ~99x     |
| 6 |  MechanicalSoup   |  1545.15  |   ~776.5x    |
| 7 |   BS4 + Lxml   |  1562.1   |   ~785.0x    |
| 8 | BS4 + html5lib |  3412.73  |   ~1714.9x   |


### 相似元素和文本搜索


|-------------|:---------:|:------------:|
| AutoScraper |   12.58   |    5.47x     |



## 安装


```bash
```

> [!IMPORTANT]


将以下提示词粘贴到 Claude Code、Codex、Hermes、Openclaw 或任何可以使用 Shell 的智能体中：

```text

下载官方技能 ZIP 文件，并将其解压到当前智能体的技能目录中。

如果需要重启应用，请提醒我。
```


### 可选依赖

1. 要使用 Fetcher、相关类或下列扩展功能，请先安装 Fetcher 和浏览器的依赖：
    ```bash

    ```

    这会下载所有浏览器、所需的系统依赖，以及修改浏览器指纹的工具。

    也可以在 Python 代码中安装，无需运行命令：
    ```python

    install([], standalone_mode=False)          # normal install
    install(["--force"], standalone_mode=False) # force reinstall
    ```

2. 扩展功能：
   - 安装 MCP 服务器：
       ```bash
       ```
       ```bash
       ```
   - 安装交互式 Shell 和 `extract` 命令：
       ```bash
       ```
   - 安装所有功能：
       ```bash
       ```

### Docker
也可以从 DockerHub 下载包含所有扩展功能和浏览器的 Docker 镜像：
```bash
```
或从 GitHub 容器仓库下载：
```bash
```
镜像基于仓库的主分支构建，由 GitHub Actions 自动发布。

## 贡献


## 免责声明

> [!CAUTION]
> 本库仅用于学习和研究。使用本库即表示同意遵守当地和国际上的数据抓取及隐私法律。作者和贡献者不对软件被滥用承担责任。请遵守网站的服务条款和 robots.txt 文件。

## 🎓 引用
如果在研究中使用本库，请按以下格式引用：
```text
    year = {2024},
    note = {A Python Web Scraping framework for everything from a single request to a full-scale crawl!}
  }
```

## 许可证


## 致谢

本项目包含改编自以下项目的代码：

---
