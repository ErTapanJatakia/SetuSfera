---
---






|-----------------------------------------------------------------|---------------------------------------------------------------------------------------------------------------|-----------------------------------------------------------------------------------|
| 文字列の HTML を解析 | `soup = BeautifulSoup(html, 'html.parser')`                                                                   | `page = Selector(html)`                                                           |
| 1 つの要素を検索 | `element = soup.find('div', class_='example')`                                                                | `element = page.find('div', class_='example')`                                    |
| 複数の要素を検索 | `elements = soup.find_all('div', class_='example')`                                                           | `elements = page.find_all('div', class_='example')`                               |
| 1 つの要素を検索（例 2） | `element = soup.find('div', attrs={"class": "example"})`                                                      | `element = page.find('div', {"class": "example"})`                                |
| 1 つの要素を検索（例 3） | `element = soup.find(re.compile("^b"))`                                                                       | `element = page.find(lambda e: re.search(r"^b", e.tag) is not None)` |
| 1 つの要素を検索（例 4） | `element = soup.find(lambda e: len(list(e.children)) > 0)`                                                    | `element = page.find(lambda e: len(e.children) > 0)`                              |
| 1 つの要素を検索（例 5） | `element = soup.find(["a", "b"])`                                                                             | `element = page.find(["a", "b"])`                                                 |
| テキストの内容で要素を検索 | `element = soup.find(text="some text")`                                                                       | `element = page.find_by_text("some text", partial=False)`                         |
| CSS セレクターで最初の一致を検索 | `elements = soup.select_one('div.example')`                                                                   | `elements = page.css('div.example').first`                                        |
| CSS セレクターですべての一致を検索 | `elements = soup.select('div.example')`                                                                       | `elements = page.css('div.example')`                                              |
| ページや要素の整形済みソースを取得 | `prettified = soup.prettify()`                                                                                | `prettified = page.prettify()`                                                    |
| ページや要素の未整形のソースを取得 | `source = str(soup)`                                                                                          | `source = page.html_content`                                                      |
| 要素のタグ名を取得 | `name = element.name`                                                                                         | `name = element.tag`                                                              |
| 要素のテキストを抽出 | `string = element.string`                                                                                     | `string = element.text`                                                           |
| 文書全体またはタグ内のすべてのテキストを抽出 | `text = soup.get_text(strip=True)`                                                                            | `text = page.get_all_text(strip=True)`                                            |
| 属性の辞書にアクセス | `attrs = element.attrs`                                                                                       | `attrs = element.attrib`                                                          |
| 属性を抽出 | `attr = element['href']`                                                                                      | `attr = element['href']`                                                          |
| 親要素に移動 | `parent = element.parent`                                                                                     | `parent = element.parent`                                                         |
| 要素のすべての祖先を取得 | `parents = list(element.parents)`                                                                             | `parents = list(element.iterancestors())`                                         |
| 祖先要素の中から要素を検索 | `target_parent = element.find_parent("a")`                                                                    | `target_parent = element.find_ancestor(lambda p: p.tag == 'a')`                   |
| すべての兄弟要素を取得 | 非対応                                                                                                           | `siblings = element.siblings`                                                     |
| 次の兄弟要素を取得 | `next_element = element.next_sibling`                                                                         | `next_element = element.next`                                                     |
| 兄弟要素の中から 1 つの要素を検索 | `target_sibling = element.find_next_sibling("a")`<br/>`target_sibling = element.find_previous_sibling("a")`   | `target_sibling = element.siblings.search(lambda s: s.tag == 'a')`                |
| 兄弟要素の中から複数の要素を検索 | `target_sibling = element.find_next_siblings("a")`<br/>`target_sibling = element.find_previous_siblings("a")` | `target_sibling = element.siblings.filter(lambda s: s.tag == 'a')`                |
| 後続の要素から 1 つの要素を検索 | `target_parent = element.find_next("a")`                                                                      | `target_parent = element.below_elements.search(lambda p: p.tag == 'a')`           |
| 後続の要素から複数の要素を検索 | `target_parent = element.find_all_next("a")`                                                                  | `target_parent = element.below_elements.filter(lambda p: p.tag == 'a')`           |
| 祖先の中から 1 つの要素を検索 | `target_parent = element.find_previous("a")` ¹                                                                | `target_parent = element.path.search(lambda p: p.tag == 'a')`                     |
| 祖先の中から複数の要素を検索 | `target_parent = element.find_all_previous("a")` ¹                                                            | `target_parent = element.path.filter(lambda p: p.tag == 'a')`                     |
| 前の兄弟要素を取得 | `prev_element = element.previous_sibling`                                                                     | `prev_element = element.previous`                                                 |
| 子要素に移動 | `children = list(element.children)`                                                                           | `children = element.children`                                                     |
| すべての子孫要素を取得 | `children = list(element.descendants)`                                                                        | `children = element.below_elements`                                               |
| story クラスの段落内のリンクを選択 | `group = soup.select('p.story a')`                                                             | `group = page.css('p.story a')`              |




### 全体を組み合わせた例 {#putting-it-all-together}


**BeautifulSoup の場合：**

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


!!! abstract "**補足：**"



