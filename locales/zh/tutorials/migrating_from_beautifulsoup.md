---
---





|-----------------------------------------------------------------|---------------------------------------------------------------------------------------------------------------|-----------------------------------------------------------------------------------|
| 解析字符串中的 HTML | `soup = BeautifulSoup(html, 'html.parser')`                                                                   | `page = Selector(html)`                                                           |
| 查找单个元素 | `element = soup.find('div', class_='example')`                                                                | `element = page.find('div', class_='example')`                                    |
| 查找多个元素 | `elements = soup.find_all('div', class_='example')`                                                           | `elements = page.find_all('div', class_='example')`                               |
| 查找单个元素（示例 2） | `element = soup.find('div', attrs={"class": "example"})`                                                      | `element = page.find('div', {"class": "example"})`                                |
| 查找单个元素（示例 3） | `element = soup.find(re.compile("^b"))`                                                                       | `element = page.find(lambda e: re.search(r"^b", e.tag) is not None)` |
| 查找单个元素（示例 4） | `element = soup.find(lambda e: len(list(e.children)) > 0)`                                                    | `element = page.find(lambda e: len(e.children) > 0)`                              |
| 查找单个元素（示例 5） | `element = soup.find(["a", "b"])`                                                                             | `element = page.find(["a", "b"])`                                                 |
| 按文本内容查找元素 | `element = soup.find(text="some text")`                                                                       | `element = page.find_by_text("some text", partial=False)`                         |
| 用 CSS 选择器查找第一个匹配元素 | `elements = soup.select_one('div.example')`                                                                   | `elements = page.css('div.example').first`                                        |
| 用 CSS 选择器查找所有匹配元素 | `elements = soup.select('div.example')`                                                                       | `elements = page.css('div.example')`                                              |
| 获取格式化后的页面或元素源码 | `prettified = soup.prettify()`                                                                                | `prettified = page.prettify()`                                                    |
| 获取未格式化的页面或元素源码 | `source = str(soup)`                                                                                          | `source = page.html_content`                                                      |
| 获取元素的标签名 | `name = element.name`                                                                                         | `name = element.tag`                                                              |
| 提取元素的文本内容 | `string = element.string`                                                                                     | `string = element.text`                                                           |
| 提取文档或标签下的全部文本 | `text = soup.get_text(strip=True)`                                                                            | `text = page.get_all_text(strip=True)`                                            |
| 访问属性字典 | `attrs = element.attrs`                                                                                       | `attrs = element.attrib`                                                          |
| 提取属性 | `attr = element['href']`                                                                                      | `attr = element['href']`                                                          |
| 访问父元素 | `parent = element.parent`                                                                                     | `parent = element.parent`                                                         |
| 获取元素的所有祖先 | `parents = list(element.parents)`                                                                             | `parents = list(element.iterancestors())`                                         |
| 在祖先中查找一个元素 | `target_parent = element.find_parent("a")`                                                                    | `target_parent = element.find_ancestor(lambda p: p.tag == 'a')`                   |
| 获取所有兄弟元素 | 不支持                                                                                                           | `siblings = element.siblings`                                                     |
| 获取下一个兄弟元素 | `next_element = element.next_sibling`                                                                         | `next_element = element.next`                                                     |
| 在兄弟元素中查找一个元素 | `target_sibling = element.find_next_sibling("a")`<br/>`target_sibling = element.find_previous_sibling("a")`   | `target_sibling = element.siblings.search(lambda s: s.tag == 'a')`                |
| 在兄弟元素中查找多个元素 | `target_sibling = element.find_next_siblings("a")`<br/>`target_sibling = element.find_previous_siblings("a")` | `target_sibling = element.siblings.filter(lambda s: s.tag == 'a')`                |
| 在后续元素中查找一个元素 | `target_parent = element.find_next("a")`                                                                      | `target_parent = element.below_elements.search(lambda p: p.tag == 'a')`           |
| 在后续元素中查找多个元素 | `target_parent = element.find_all_next("a")`                                                                  | `target_parent = element.below_elements.filter(lambda p: p.tag == 'a')`           |
| 在祖先中查找一个元素 | `target_parent = element.find_previous("a")` ¹                                                                | `target_parent = element.path.search(lambda p: p.tag == 'a')`                     |
| 在祖先中查找多个元素 | `target_parent = element.find_all_previous("a")` ¹                                                            | `target_parent = element.path.filter(lambda p: p.tag == 'a')`                     |
| 获取上一个兄弟元素 | `prev_element = element.previous_sibling`                                                                     | `prev_element = element.previous`                                                 |
| 访问子元素 | `children = list(element.children)`                                                                           | `children = element.children`                                                     |
| 获取所有后代元素 | `children = list(element.descendants)`                                                                        | `children = element.below_elements`                                               |
| 选择 story 类段落内的链接 | `group = soup.select('p.story a')`                                                             | `group = page.css('p.story a')`              |




### 完整示例 {#putting-it-all-together}


**使用 BeautifulSoup：**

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


!!! abstract "**补充说明：**"



