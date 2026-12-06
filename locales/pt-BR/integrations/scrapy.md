---
---



!!! note "Instalação"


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

O decorador funciona com todos os tipos de callback aceitos pelo Scrapy: funções comuns, geradores, corrotinas e geradores assíncronos. Ele preserva o tipo, o nome e a docstring do callback, para que a inspeção de callbacks e os contratos do Scrapy continuem funcionando.

Você também pode passar configurações de [Selector](../parsing/main_classes.md#selector) ao decorador. Elas serão repassadas ao `Response` gerado:

```python
    def parse_product(self, response):
        ...
```

Se você tiver uma resposta do Scrapy fora de um callback, por exemplo em middlewares ou pipelines, use o conversor diretamente:

```python

```

## Notas {#notes}

- É feita uma cópia rasa do dicionário `meta` da resposta. Assim, os objetos salvos por outros middlewares continuam acessíveis. Por exemplo, com `scrapy-playwright`, a página continua em `response.meta["playwright_page"]`.
- Os cookies são lidos dos cabeçalhos `Set-Cookie` originais e colocados no dicionário `cookies` da resposta.
