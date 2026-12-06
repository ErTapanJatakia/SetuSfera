---
---



!!! note "Установка"


## Использование {#usage}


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

Декоратор работает со всеми видами обработчиков Scrapy: обычными функциями, генераторами, корутинами и асинхронными генераторами. Обёртка сохраняет вид, имя и строку документации обработчика, поэтому проверка обработчиков и контракты Scrapy продолжают работать.

Декоратору можно передать настройки [Selector](../parsing/main_classes.md#selector). Они попадут в создаваемый `Response`:

```python
    def parse_product(self, response):
        ...
```

Если ответ Scrapy доступен вне обработчика, например в middleware или конвейере обработки, используйте преобразователь напрямую:

```python

```

## Примечания {#notes}

- Словарь `meta` ответа копируется поверхностно, поэтому объекты, сохранённые другими middleware, остаются доступны. Например, при использовании `scrapy-playwright` страница по-прежнему находится в `response.meta["playwright_page"]`.
- Cookie извлекаются из исходных заголовков `Set-Cookie` и помещаются в словарь `cookies` ответа.
