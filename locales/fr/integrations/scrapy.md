---
---



!!! note "Installation"


## Utilisation {#usage}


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

Le décorateur fonctionne avec tous les types de callback pris en charge par Scrapy : fonctions classiques, générateurs, coroutines et générateurs asynchrones. Il conserve le type, le nom et la docstring du callback. L’inspection des callbacks et les contrats de Scrapy continuent donc de fonctionner.

Vous pouvez aussi passer une configuration de [Selector](../parsing/main_classes.md#selector) au décorateur. Elle sera transmise au `Response` créé :

```python
    def parse_product(self, response):
        ...
```

Si vous avez une réponse Scrapy en dehors d’un callback, par exemple dans un middleware ou un pipeline, utilisez directement le convertisseur :

```python

```

## Notes {#notes}

- Une copie superficielle du dictionnaire `meta` de la réponse est créée. Les objets enregistrés par d’autres middlewares restent donc accessibles. Par exemple, avec `scrapy-playwright`, la page reste dans `response.meta["playwright_page"]`.
- Les cookies sont lus dans les en-têtes `Set-Cookie` bruts et ajoutés au dictionnaire `cookies` de la réponse.
