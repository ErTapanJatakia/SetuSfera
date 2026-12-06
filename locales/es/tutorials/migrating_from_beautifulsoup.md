---
---





|---|---|---|
| Analizar HTML desde una cadena | `soup = BeautifulSoup(html, 'html.parser')`                                                                   | `page = Selector(html)`                                                           |
| Buscar un elemento | `element = soup.find('div', class_='example')`                                                                | `element = page.find('div', class_='example')`                                    |
| Buscar varios elementos | `elements = soup.find_all('div', class_='example')`                                                           | `elements = page.find_all('div', class_='example')`                               |
| Buscar un elemento (ejemplo 2) | `element = soup.find('div', attrs={"class": "example"})`                                                      | `element = page.find('div', {"class": "example"})`                                |
| Buscar un elemento (ejemplo 3) | `element = soup.find(re.compile("^b"))`                                                                       | `element = page.find(lambda e: re.search(r"^b", e.tag) is not None)` |
| Buscar un elemento (ejemplo 4) | `element = soup.find(lambda e: len(list(e.children)) > 0)`                                                    | `element = page.find(lambda e: len(e.children) > 0)`                              |
| Buscar un elemento (ejemplo 5) | `element = soup.find(["a", "b"])`                                                                             | `element = page.find(["a", "b"])`                                                 |
| Buscar un elemento por su texto | `element = soup.find(text="some text")`                                                                       | `element = page.find_by_text("some text", partial=False)`                         |
| Usar CSS para buscar la primera coincidencia | `elements = soup.select_one('div.example')`                                                                   | `elements = page.css('div.example').first`                                        |
| Usar CSS para buscar todas las coincidencias | `elements = soup.select('div.example')`                                                                       | `elements = page.css('div.example')`                                              |
| Obtener el código de la página o el elemento con formato legible | `prettified = soup.prettify()`                                                                                | `prettified = page.prettify()`                                                    |
| Obtener el código de la página o el elemento sin formato adicional | `source = str(soup)`                                                                                          | `source = page.html_content`                                                      |
| Obtener el nombre de etiqueta de un elemento | `name = element.name`                                                                                         | `name = element.tag`                                                              |
| Extraer el texto de un elemento | `string = element.string`                                                                                     | `string = element.text`                                                           |
| Extraer todo el texto de un documento o de una etiqueta | `text = soup.get_text(strip=True)`                                                                            | `text = page.get_all_text(strip=True)`                                            |
| Acceder al diccionario de atributos | `attrs = element.attrs`                                                                                       | `attrs = element.attrib`                                                          |
| Extraer atributos | `attr = element['href']`                                                                                      | `attr = element['href']`                                                          |
| Ir al elemento padre | `parent = element.parent`                                                                                     | `parent = element.parent`                                                         |
| Obtener todos los antepasados de un elemento | `parents = list(element.parents)`                                                                             | `parents = list(element.iterancestors())`                                         |
| Buscar un elemento entre los antepasados | `target_parent = element.find_parent("a")`                                                                    | `target_parent = element.find_ancestor(lambda p: p.tag == 'a')`                   |
| Obtener todos los elementos hermanos | No disponible                                                                                                           | `siblings = element.siblings`                                                     |
| Obtener el siguiente elemento hermano | `next_element = element.next_sibling`                                                                         | `next_element = element.next`                                                     |
| Buscar un elemento entre los hermanos | `target_sibling = element.find_next_sibling("a")`<br/>`target_sibling = element.find_previous_sibling("a")`   | `target_sibling = element.siblings.search(lambda s: s.tag == 'a')`                |
| Buscar varios elementos entre los hermanos | `target_sibling = element.find_next_siblings("a")`<br/>`target_sibling = element.find_previous_siblings("a")` | `target_sibling = element.siblings.filter(lambda s: s.tag == 'a')`                |
| Buscar un elemento entre los elementos que siguen | `target_parent = element.find_next("a")`                                                                      | `target_parent = element.below_elements.search(lambda p: p.tag == 'a')`           |
| Buscar varios elementos entre los elementos que siguen | `target_parent = element.find_all_next("a")`                                                                  | `target_parent = element.below_elements.filter(lambda p: p.tag == 'a')`           |
| Buscar un elemento entre los antepasados | `target_parent = element.find_previous("a")` ¹                                                                | `target_parent = element.path.search(lambda p: p.tag == 'a')`                     |
| Buscar varios elementos entre los antepasados | `target_parent = element.find_all_previous("a")` ¹                                                            | `target_parent = element.path.filter(lambda p: p.tag == 'a')`                     |
| Obtener el elemento hermano anterior | `prev_element = element.previous_sibling`                                                                     | `prev_element = element.previous`                                                 |
| Ir a los elementos hijos | `children = list(element.children)`                                                                           | `children = element.children`                                                     |
| Obtener todos los descendientes de un elemento | `children = list(element.descendants)`                                                                        | `children = element.below_elements`                                               |
| Seleccionar enlaces dentro de párrafos con la clase story | `group = soup.select('p.story a')`                                                             | `group = page.css('p.story a')`              |




### Un ejemplo completo {#putting-it-all-together}


**Con BeautifulSoup:**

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


!!! abstract "**Notas adicionales:**"



