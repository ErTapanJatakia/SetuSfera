---
---





|---|---|---|
| Analyser du HTML depuis une chaîne | `soup = BeautifulSoup(html, 'html.parser')`                                                                   | `page = Selector(html)`                                                           |
| Trouver un élément | `element = soup.find('div', class_='example')`                                                                | `element = page.find('div', class_='example')`                                    |
| Trouver plusieurs éléments | `elements = soup.find_all('div', class_='example')`                                                           | `elements = page.find_all('div', class_='example')`                               |
| Trouver un élément (exemple 2) | `element = soup.find('div', attrs={"class": "example"})`                                                      | `element = page.find('div', {"class": "example"})`                                |
| Trouver un élément (exemple 3) | `element = soup.find(re.compile("^b"))`                                                                       | `element = page.find(lambda e: re.search(r"^b", e.tag) is not None)` |
| Trouver un élément (exemple 4) | `element = soup.find(lambda e: len(list(e.children)) > 0)`                                                    | `element = page.find(lambda e: len(e.children) > 0)`                              |
| Trouver un élément (exemple 5) | `element = soup.find(["a", "b"])`                                                                             | `element = page.find(["a", "b"])`                                                 |
| Trouver un élément par son texte | `element = soup.find(text="some text")`                                                                       | `element = page.find_by_text("some text", partial=False)`                         |
| Utiliser CSS pour trouver la première correspondance | `elements = soup.select_one('div.example')`                                                                   | `elements = page.css('div.example').first`                                        |
| Utiliser CSS pour trouver toutes les correspondances | `elements = soup.select('div.example')`                                                                       | `elements = page.css('div.example')`                                              |
| Obtenir le code de la page ou de l’élément avec une mise en forme lisible | `prettified = soup.prettify()`                                                                                | `prettified = page.prettify()`                                                    |
| Obtenir le code de la page ou de l’élément sans mise en forme supplémentaire | `source = str(soup)`                                                                                          | `source = page.html_content`                                                      |
| Obtenir le nom de balise d’un élément | `name = element.name`                                                                                         | `name = element.tag`                                                              |
| Extraire le texte d’un élément | `string = element.string`                                                                                     | `string = element.text`                                                           |
| Extraire tout le texte d’un document ou sous une balise | `text = soup.get_text(strip=True)`                                                                            | `text = page.get_all_text(strip=True)`                                            |
| Accéder au dictionnaire des attributs | `attrs = element.attrs`                                                                                       | `attrs = element.attrib`                                                          |
| Extraire des attributs | `attr = element['href']`                                                                                      | `attr = element['href']`                                                          |
| Accéder à l’élément parent | `parent = element.parent`                                                                                     | `parent = element.parent`                                                         |
| Obtenir tous les ancêtres d’un élément | `parents = list(element.parents)`                                                                             | `parents = list(element.iterancestors())`                                         |
| Chercher un élément parmi les ancêtres | `target_parent = element.find_parent("a")`                                                                    | `target_parent = element.find_ancestor(lambda p: p.tag == 'a')`                   |
| Obtenir tous les éléments frères | Non disponible                                                                                                           | `siblings = element.siblings`                                                     |
| Obtenir l’élément frère suivant | `next_element = element.next_sibling`                                                                         | `next_element = element.next`                                                     |
| Chercher un élément parmi les frères | `target_sibling = element.find_next_sibling("a")`<br/>`target_sibling = element.find_previous_sibling("a")`   | `target_sibling = element.siblings.search(lambda s: s.tag == 'a')`                |
| Chercher plusieurs éléments parmi les frères | `target_sibling = element.find_next_siblings("a")`<br/>`target_sibling = element.find_previous_siblings("a")` | `target_sibling = element.siblings.filter(lambda s: s.tag == 'a')`                |
| Chercher un élément parmi les éléments suivants | `target_parent = element.find_next("a")`                                                                      | `target_parent = element.below_elements.search(lambda p: p.tag == 'a')`           |
| Chercher plusieurs éléments parmi les éléments suivants | `target_parent = element.find_all_next("a")`                                                                  | `target_parent = element.below_elements.filter(lambda p: p.tag == 'a')`           |
| Chercher un élément parmi les ancêtres | `target_parent = element.find_previous("a")` ¹                                                                | `target_parent = element.path.search(lambda p: p.tag == 'a')`                     |
| Chercher plusieurs éléments parmi les ancêtres | `target_parent = element.find_all_previous("a")` ¹                                                            | `target_parent = element.path.filter(lambda p: p.tag == 'a')`                     |
| Obtenir l’élément frère précédent | `prev_element = element.previous_sibling`                                                                     | `prev_element = element.previous`                                                 |
| Accéder aux éléments enfants | `children = list(element.children)`                                                                           | `children = element.children`                                                     |
| Obtenir tous les descendants d’un élément | `children = list(element.descendants)`                                                                        | `children = element.below_elements`                                               |
| Sélectionner les liens dans les paragraphes de classe story | `group = soup.select('p.story a')`                                                             | `group = page.css('p.story a')`              |




### Un exemple complet {#putting-it-all-together}


**Avec BeautifulSoup :**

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


!!! abstract "**Notes supplémentaires :**"



