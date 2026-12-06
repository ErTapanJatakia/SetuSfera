---
---

# اختبارات الأداء {#performance-benchmarks}


### اختبار سرعة استخراج النص من 5000 عنصر متداخل {#text-extraction-speed-test-5000-nested-elements}

|---|:-----------------:|:---------:|:------------:|
| 2 |   Parsel/Scrapy   |   2.06    |    1.035     |
| 3 |     Raw Lxml      |   2.56    |    1.286     |
| 4 |      PyQuery      |   23.98   |     ~12x     |
| 5 |    Selectolax     |  197.02   |     ~99x     |
| 6 |  MechanicalSoup   |  1545.15  |   ~776.5x    |
| 7 |   BS4 with Lxml   |  1562.1  |   ~785.0x    |
| 8 | BS4 with html5lib |  3412.73  |   ~1714.9x   |


### أداء البحث عن النص والعناصر المتشابهة {#element-similarity-text-search-performance}


|-------------|:---------:|:------------:|
| AutoScraper |   12.58   |    5.47x    |

