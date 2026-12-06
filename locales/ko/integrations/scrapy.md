---
---



!!! note "설치"


## 사용법 {#usage}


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

이 데코레이터는 Scrapy가 지원하는 모든 콜백 형태에서 작동합니다. 일반 함수, 제너레이터, 코루틴, 비동기 제너레이터를 지원합니다. 래퍼는 콜백의 형태, 이름, docstring을 유지하므로 Scrapy의 콜백 검사와 contract 기능도 계속 작동합니다.

데코레이터에 [Selector](../parsing/main_classes.md#selector) 설정을 전달할 수도 있습니다. 이 설정은 생성되는 `Response`에 전달됩니다.

```python
    def parse_product(self, response):
        ...
```

미들웨어나 파이프라인처럼 콜백 밖에서 Scrapy 응답을 가지고 있다면 변환 함수를 직접 사용하세요.

```python

```

## 참고 사항 {#notes}

- 응답의 `meta` 딕셔너리는 얕게 복사하므로 다른 미들웨어가 저장한 객체에도 계속 접근할 수 있습니다. 예를 들어 `scrapy-playwright`를 사용하면 페이지는 여전히 `response.meta["playwright_page"]`에 있습니다.
- 원본 `Set-Cookie` 헤더에서 쿠키를 파싱해 응답의 `cookies` 딕셔너리에 넣습니다.
