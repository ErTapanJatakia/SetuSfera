---
---



!!! note "安装"


## 使用方法 {#usage}


```python
import scrapy


class QuotesSpider(scrapy.Spider):
    name = "quotes"
    start_urls = ["https://quotes.toscrape.com"]

        first_quote = response.find_by_text("The world as we have created it", partial=True)
        for quote in [first_quote, *first_quote.find_similar()]:
            card = quote.parent
            yield {
                "text": quote.get_all_text(strip=True),
                "author": card.find("small", class_="author").text,
                "tags": [tag.text for tag in card.find_all("a", class_="tag")],
            }
        next_page = response.css("li.next a::attr(href)").get()
        if next_page:
            yield scrapy.Request(response.urljoin(next_page), callback=self.parse)
```

装饰器支持 Scrapy 的所有回调类型：普通函数、生成器、协程和异步生成器。它会保留回调的类型、名称和文档字符串，因此 Scrapy 的回调检查和 Contracts 仍然正常工作。

也可以向装饰器传入 [Selector](../parsing/main_classes.md#selector) 配置，它会转交给生成的 `Response`：

```python
    def parse_product(self, response):
        ...
```

如果在回调之外持有 Scrapy 响应，例如在中间件或 Pipeline 中，可以直接调用转换函数：

```python

```

## 注意事项 {#notes}

- 响应的 `meta` 字典会进行浅拷贝，因此其他中间件存入的对象仍然可用。例如，使用 `scrapy-playwright` 时，页面仍保存在 `response.meta["playwright_page"]` 中。
- Cookie 会从原始 `Set-Cookie` 响应头中解析出来，并存入响应的 `cookies` 字典。
