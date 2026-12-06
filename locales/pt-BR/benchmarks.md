---
---

# Testes de desempenho {#performance-benchmarks}


### Velocidade de extração de texto (5.000 elementos aninhados) {#text-extraction-speed-test-5000-nested-elements}

|---|:-----------------:|:---------:|:------------:|
| 2 |   Parsel/Scrapy   |   2,06    |    1,035     |
| 3 |     Lxml puro      |   2,56    |    1,286     |
| 4 |      PyQuery      |   23,98   |     ~12x     |
| 5 |    Selectolax     |  197,02   |     ~99x     |
| 6 |  MechanicalSoup   |  1545,15  |   ~776,5x    |
| 7 |   BS4 com Lxml   |  1562,1  |   ~785,0x    |
| 8 | BS4 com html5lib |  3412,73  |   ~1714,9x   |


### Desempenho da busca de elementos semelhantes e de texto {#element-similarity-text-search-performance}


|-------------|:---------:|:------------:|
| AutoScraper |   12,58   |    5,47x    |

