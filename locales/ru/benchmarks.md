---
---

# Тесты производительности {#performance-benchmarks}


### Скорость извлечения текста: 5 000 вложенных элементов {#text-extraction-speed-test-5000-nested-elements}

|---|:-----------------:|:---------:|:------------:|
| 2 |   Parsel/Scrapy   |   2,06    |    1,035     |
| 3 |     Чистый Lxml      |   2,56    |    1,286     |
| 4 |      PyQuery      |   23,98   |     ~12x     |
| 5 |    Selectolax     |  197,02   |     ~99x     |
| 6 |  MechanicalSoup   |  1545,15  |   ~776,5x    |
| 7 |   BS4 + Lxml   |  1562,1  |   ~785,0x    |
| 8 | BS4 + html5lib |  3412,73  |   ~1714,9x   |


### Поиск похожих элементов и текста {#element-similarity-text-search-performance}


|-------------|:---------:|:------------:|
| AutoScraper |   12,58   |    5,47x    |

