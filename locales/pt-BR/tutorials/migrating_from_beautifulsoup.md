---
---





|---|---|---|
| Analisar HTML de uma string | `soup = BeautifulSoup(html, 'html.parser')`                                                                   | `page = Selector(html)`                                                           |
| Encontrar um elemento | `element = soup.find('div', class_='example')`                                                                | `element = page.find('div', class_='example')`                                    |
| Encontrar vários elementos | `elements = soup.find_all('div', class_='example')`                                                           | `elements = page.find_all('div', class_='example')`                               |
| Encontrar um elemento (exemplo 2) | `element = soup.find('div', attrs={"class": "example"})`                                                      | `element = page.find('div', {"class": "example"})`                                |
| Encontrar um elemento (exemplo 3) | `element = soup.find(re.compile("^b"))`                                                                       | `element = page.find(lambda e: re.search(r"^b", e.tag) is not None)` |
| Encontrar um elemento (exemplo 4) | `element = soup.find(lambda e: len(list(e.children)) > 0)`                                                    | `element = page.find(lambda e: len(e.children) > 0)`                              |
| Encontrar um elemento (exemplo 5) | `element = soup.find(["a", "b"])`                                                                             | `element = page.find(["a", "b"])`                                                 |
| Encontrar um elemento pelo texto | `element = soup.find(text="some text")`                                                                       | `element = page.find_by_text("some text", partial=False)`                         |
| Usar CSS para encontrar a primeira correspondência | `elements = soup.select_one('div.example')`                                                                   | `elements = page.css('div.example').first`                                        |
| Usar CSS para encontrar todas as correspondências | `elements = soup.select('div.example')`                                                                       | `elements = page.css('div.example')`                                              |
| Obter o código da página ou do elemento com formatação legível | `prettified = soup.prettify()`                                                                                | `prettified = page.prettify()`                                                    |
| Obter o código da página ou do elemento sem formatação adicional | `source = str(soup)`                                                                                          | `source = page.html_content`                                                      |
| Obter o nome da tag de um elemento | `name = element.name`                                                                                         | `name = element.tag`                                                              |
| Extrair o texto de um elemento | `string = element.string`                                                                                     | `string = element.text`                                                           |
| Extrair todo o texto de um documento ou de uma tag | `text = soup.get_text(strip=True)`                                                                            | `text = page.get_all_text(strip=True)`                                            |
| Acessar o dicionário de atributos | `attrs = element.attrs`                                                                                       | `attrs = element.attrib`                                                          |
| Extrair atributos | `attr = element['href']`                                                                                      | `attr = element['href']`                                                          |
| Acessar o elemento pai | `parent = element.parent`                                                                                     | `parent = element.parent`                                                         |
| Obter todos os ancestrais de um elemento | `parents = list(element.parents)`                                                                             | `parents = list(element.iterancestors())`                                         |
| Buscar um elemento entre os ancestrais | `target_parent = element.find_parent("a")`                                                                    | `target_parent = element.find_ancestor(lambda p: p.tag == 'a')`                   |
| Obter todos os elementos irmãos | Não disponível                                                                                                           | `siblings = element.siblings`                                                     |
| Obter o próximo elemento irmão | `next_element = element.next_sibling`                                                                         | `next_element = element.next`                                                     |
| Buscar um elemento entre os irmãos | `target_sibling = element.find_next_sibling("a")`<br/>`target_sibling = element.find_previous_sibling("a")`   | `target_sibling = element.siblings.search(lambda s: s.tag == 'a')`                |
| Buscar vários elementos entre os irmãos | `target_sibling = element.find_next_siblings("a")`<br/>`target_sibling = element.find_previous_siblings("a")` | `target_sibling = element.siblings.filter(lambda s: s.tag == 'a')`                |
| Buscar um elemento entre os elementos seguintes | `target_parent = element.find_next("a")`                                                                      | `target_parent = element.below_elements.search(lambda p: p.tag == 'a')`           |
| Buscar vários elementos entre os elementos seguintes | `target_parent = element.find_all_next("a")`                                                                  | `target_parent = element.below_elements.filter(lambda p: p.tag == 'a')`           |
| Buscar um elemento entre os ancestrais | `target_parent = element.find_previous("a")` ¹                                                                | `target_parent = element.path.search(lambda p: p.tag == 'a')`                     |
| Buscar vários elementos entre os ancestrais | `target_parent = element.find_all_previous("a")` ¹                                                            | `target_parent = element.path.filter(lambda p: p.tag == 'a')`                     |
| Obter o elemento irmão anterior | `prev_element = element.previous_sibling`                                                                     | `prev_element = element.previous`                                                 |
| Acessar os elementos filhos | `children = list(element.children)`                                                                           | `children = element.children`                                                     |
| Obter todos os descendentes de um elemento | `children = list(element.descendants)`                                                                        | `children = element.below_elements`                                               |
| Selecionar links dentro de parágrafos com a classe story | `group = soup.select('p.story a')`                                                             | `group = page.css('p.story a')`              |




### Um exemplo completo {#putting-it-all-together}


**Com BeautifulSoup:**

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


!!! abstract "**Notas adicionais:**"



