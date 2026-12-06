---
---



!!! note "Installation"


## Verwendung {#usage}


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

Der Dekorator unterstützt alle Callback-Arten von Scrapy: normale Funktionen, Generatoren, Coroutinen und asynchrone Generatoren. Er behält die Art, den Namen und den Docstring des Callbacks bei. Scrapy kann den Callback also weiterhin untersuchen und seine Contracts prüfen.

Sie können dem Dekorator auch eine [Selector](../parsing/main_classes.md#selector)-Konfiguration übergeben. Sie wird an das erzeugte `Response` weitergegeben:

```python
    def parse_product(self, response):
        ...
```

Wenn Sie eine Scrapy-Antwort außerhalb eines Callbacks haben, zum Beispiel in einer Middleware oder Pipeline, verwenden Sie den Konverter direkt:

```python

```

## Hinweise {#notes}

- Das Wörterbuch `meta` der Antwort wird flach kopiert. Darin gespeicherte Objekte anderer Middlewares bleiben also erreichbar. Mit `scrapy-playwright` ist die Seite zum Beispiel weiterhin unter `response.meta["playwright_page"]` verfügbar.
- Cookies werden aus den rohen `Set-Cookie`-Headern gelesen und in das Wörterbuch `cookies` der Antwort eingefügt.
