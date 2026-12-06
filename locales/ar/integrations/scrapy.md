---
---



!!! note "التثبيت"


## الاستخدام {#usage}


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

يعمل هذا الـ decorator مع جميع أنواع callback التي يدعمها Scrapy: الدوال العادية، والمولّدات، وcoroutines، والمولّدات غير المتزامنة. ويحتفظ الغلاف بنوع الدالة واسمها وdocstring الخاصة بها، فتظل آليات فحص دوال callback وعقود اختبارها في Scrapy تعمل.

يمكنك أيضًا تمرير إعدادات [Selector](../parsing/main_classes.md#selector) إلى الـ decorator، وستُمرّر إلى كائن `Response` الناتج:

```python
    def parse_product(self, response):
        ...
```

إذا كان لديك كائن استجابة من Scrapy خارج دالة callback، مثل middleware أو pipeline، فاستخدم دالة التحويل مباشرة:

```python

```

## ملاحظات {#notes}

- يُنسخ قاموس `meta` في الاستجابة نسخًا سطحيًا، لذلك تظل الكائنات التي خزّنها middleware آخر متاحة. مثلًا، عند استخدام `scrapy-playwright`، تظل الصفحة موجودة في `response.meta["playwright_page"]`.
- تُقرأ cookies من ترويسات `Set-Cookie` الخام وتُضاف إلى قاموس `cookies` في الاستجابة.
