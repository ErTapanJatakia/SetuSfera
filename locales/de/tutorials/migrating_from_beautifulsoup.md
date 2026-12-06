---
---





|-----------------------------------------------------------------|---------------------------------------------------------------------------------------------------------------|-----------------------------------------------------------------------------------|
| HTML aus einer Zeichenfolge parsen | `soup = BeautifulSoup(html, 'html.parser')`                                                                   | `page = Selector(html)`                                                           |
| Ein Element finden | `element = soup.find('div', class_='example')`                                                                | `element = page.find('div', class_='example')`                                    |
| Mehrere Elemente finden | `elements = soup.find_all('div', class_='example')`                                                           | `elements = page.find_all('div', class_='example')`                               |
| Ein Element finden (Beispiel 2) | `element = soup.find('div', attrs={"class": "example"})`                                                      | `element = page.find('div', {"class": "example"})`                                |
| Ein Element finden (Beispiel 3) | `element = soup.find(re.compile("^b"))`                                                                       | `element = page.find(lambda e: re.search(r"^b", e.tag) is not None)` |
| Ein Element finden (Beispiel 4) | `element = soup.find(lambda e: len(list(e.children)) > 0)`                                                    | `element = page.find(lambda e: len(e.children) > 0)`                              |
| Ein Element finden (Beispiel 5) | `element = soup.find(["a", "b"])`                                                                             | `element = page.find(["a", "b"])`                                                 |
| Ein Element anhand seines Texts finden | `element = soup.find(text="some text")`                                                                       | `element = page.find_by_text("some text", partial=False)`                         |
| Den ersten Treffer mit CSS auswählen | `elements = soup.select_one('div.example')`                                                                   | `elements = page.css('div.example').first`                                        |
| Alle Treffer mit CSS auswählen | `elements = soup.select('div.example')`                                                                       | `elements = page.css('div.example')`                                              |
| Den Quelltext einer Seite oder eines Elements lesbar formatieren | `prettified = soup.prettify()`                                                                                | `prettified = page.prettify()`                                                    |
| Den Quelltext einer Seite oder eines Elements ohne zusätzliche Formatierung erhalten | `source = str(soup)`                                                                                          | `source = page.html_content`                                                      |
| Den Tag-Namen eines Elements erhalten | `name = element.name`                                                                                         | `name = element.tag`                                                              |
| Den Text eines Elements extrahieren | `string = element.string`                                                                                     | `string = element.text`                                                           |
| Den gesamten Text eines Dokuments oder unter einem Tag extrahieren | `text = soup.get_text(strip=True)`                                                                            | `text = page.get_all_text(strip=True)`                                            |
| Auf das Wörterbuch der Attribute zugreifen | `attrs = element.attrs`                                                                                       | `attrs = element.attrib`                                                          |
| Attribute extrahieren | `attr = element['href']`                                                                                      | `attr = element['href']`                                                          |
| Zum Elternelement wechseln | `parent = element.parent`                                                                                     | `parent = element.parent`                                                         |
| Alle Vorfahren eines Elements erhalten | `parents = list(element.parents)`                                                                             | `parents = list(element.iterancestors())`                                         |
| Ein Element unter den Vorfahren suchen | `target_parent = element.find_parent("a")`                                                                    | `target_parent = element.find_ancestor(lambda p: p.tag == 'a')`                   |
| Alle Geschwisterelemente erhalten | Nicht verfügbar                                                                                                           | `siblings = element.siblings`                                                     |
| Das nächste Geschwisterelement erhalten | `next_element = element.next_sibling`                                                                         | `next_element = element.next`                                                     |
| Ein Geschwisterelement suchen | `target_sibling = element.find_next_sibling("a")`<br/>`target_sibling = element.find_previous_sibling("a")`   | `target_sibling = element.siblings.search(lambda s: s.tag == 'a')`                |
| Mehrere Geschwisterelemente suchen | `target_sibling = element.find_next_siblings("a")`<br/>`target_sibling = element.find_previous_siblings("a")` | `target_sibling = element.siblings.filter(lambda s: s.tag == 'a')`                |
| Ein Element unter den folgenden Elementen suchen | `target_parent = element.find_next("a")`                                                                      | `target_parent = element.below_elements.search(lambda p: p.tag == 'a')`           |
| Mehrere Elemente unter den folgenden Elementen suchen | `target_parent = element.find_all_next("a")`                                                                  | `target_parent = element.below_elements.filter(lambda p: p.tag == 'a')`           |
| Ein Element unter den Vorfahren suchen | `target_parent = element.find_previous("a")` ¹                                                                | `target_parent = element.path.search(lambda p: p.tag == 'a')`                     |
| Mehrere Elemente unter den Vorfahren suchen | `target_parent = element.find_all_previous("a")` ¹                                                            | `target_parent = element.path.filter(lambda p: p.tag == 'a')`                     |
| Das vorherige Geschwisterelement erhalten | `prev_element = element.previous_sibling`                                                                     | `prev_element = element.previous`                                                 |
| Zu den Kindelementen wechseln | `children = list(element.children)`                                                                           | `children = element.children`                                                     |
| Alle Nachfahren eines Elements erhalten | `children = list(element.descendants)`                                                                        | `children = element.below_elements`                                               |
| Links in Absätzen mit der Klasse story auswählen | `group = soup.select('p.story a')`                                                             | `group = page.css('p.story a')`              |




### Ein vollständiges Beispiel {#putting-it-all-together}


**Mit BeautifulSoup:**

```python
import requests
from bs4 import BeautifulSoup

url = 'https://example.com'
response = requests.get(url)
soup = BeautifulSoup(response.text, 'html.parser')

links = soup.find_all('a')
for link in links:
    print(link['href'])
```


```python

url = 'https://example.com'
page = Fetcher.get(url)

links = page.css('a::attr(href)').getall()
for link in links:
    print(link)
```


!!! abstract "**Weitere Hinweise:**"



