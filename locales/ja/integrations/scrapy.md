---
---



!!! note "インストール"


## 使い方 {#usage}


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

このデコレーターは、Scrapy が対応するすべてのコールバック形式で使えます。通常の関数、ジェネレーター、コルーチン、非同期ジェネレーターに対応しています。ラッパーは元の形式、名前、docstring を保つため、Scrapy のコールバック検査やコントラクトも引き続き動作します。

デコレーターに [Selector](../parsing/main_classes.md#selector) の設定を渡すこともできます。その設定は、生成される `Response` に渡されます。

```python
    def parse_product(self, response):
        ...
```

ミドルウェアやパイプラインなど、コールバック以外の場所に Scrapy のレスポンスがある場合は、変換関数を直接使います。

```python

```

## 注意点 {#notes}

- レスポンスの `meta` 辞書は浅いコピーを作るため、他のミドルウェアが保存したオブジェクトにも引き続きアクセスできます。例えば `scrapy-playwright` のページは、そのまま `response.meta["playwright_page"]` にあります。
- 生の `Set-Cookie` ヘッダーから Cookie を解析し、レスポンスの `cookies` 辞書に格納します。
