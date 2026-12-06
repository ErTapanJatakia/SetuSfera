---
---



!!! note "Instalación"


## Uso {#usage}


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

El decorador funciona con todos los tipos de callback que admite Scrapy: funciones normales, generadores, corrutinas y generadores asíncronos. Conserva el tipo, el nombre y el docstring del callback, por lo que la inspección de callbacks y los contratos de Scrapy siguen funcionando.

También puedes pasar la configuración de [Selector](../parsing/main_classes.md#selector) al decorador, que la enviará al `Response` generado:

```python
    def parse_product(self, response):
        ...
```

Si tienes una respuesta de Scrapy fuera de un callback, por ejemplo en middlewares o pipelines, usa el conversor directamente:

```python

```

## Notas {#notes}

- Se crea una copia superficial del diccionario `meta` de la respuesta. Los objetos que otros middlewares guardan dentro siguen disponibles. Por ejemplo, con `scrapy-playwright`, la página sigue en `response.meta["playwright_page"]`.
- Las cookies se leen de los encabezados `Set-Cookie` originales y se guardan en el diccionario `cookies` de la respuesta.
