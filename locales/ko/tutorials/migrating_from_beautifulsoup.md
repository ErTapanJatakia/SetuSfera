---
---






|-----------------------------------------------------------------|---------------------------------------------------------------------------------------------------------------|-----------------------------------------------------------------------------------|
| 문자열의 HTML 파싱 | `soup = BeautifulSoup(html, 'html.parser')`                                                                   | `page = Selector(html)`                                                           |
| 요소 하나 찾기 | `element = soup.find('div', class_='example')`                                                                | `element = page.find('div', class_='example')`                                    |
| 여러 요소 찾기 | `elements = soup.find_all('div', class_='example')`                                                           | `elements = page.find_all('div', class_='example')`                               |
| 요소 하나 찾기(예제 2) | `element = soup.find('div', attrs={"class": "example"})`                                                      | `element = page.find('div', {"class": "example"})`                                |
| 요소 하나 찾기(예제 3) | `element = soup.find(re.compile("^b"))`                                                                       | `element = page.find(lambda e: re.search(r"^b", e.tag) is not None)` |
| 요소 하나 찾기(예제 4) | `element = soup.find(lambda e: len(list(e.children)) > 0)`                                                    | `element = page.find(lambda e: len(e.children) > 0)`                              |
| 요소 하나 찾기(예제 5) | `element = soup.find(["a", "b"])`                                                                             | `element = page.find(["a", "b"])`                                                 |
| 텍스트 내용으로 요소 찾기 | `element = soup.find(text="some text")`                                                                       | `element = page.find_by_text("some text", partial=False)`                         |
| CSS 선택자로 첫 번째 일치 요소 찾기 | `elements = soup.select_one('div.example')`                                                                   | `elements = page.css('div.example').first`                                        |
| CSS 선택자로 모든 일치 요소 찾기 | `elements = soup.select('div.example')`                                                                       | `elements = page.css('div.example')`                                              |
| 페이지나 요소의 보기 좋게 정리한 소스 가져오기 | `prettified = soup.prettify()`                                                                                | `prettified = page.prettify()`                                                    |
| 페이지나 요소의 정리하지 않은 소스 가져오기 | `source = str(soup)`                                                                                          | `source = page.html_content`                                                      |
| 요소의 태그 이름 가져오기 | `name = element.name`                                                                                         | `name = element.tag`                                                              |
| 요소의 텍스트 추출 | `string = element.string`                                                                                     | `string = element.text`                                                           |
| 문서 전체나 태그 아래의 모든 텍스트 추출 | `text = soup.get_text(strip=True)`                                                                            | `text = page.get_all_text(strip=True)`                                            |
| 속성 딕셔너리에 접근 | `attrs = element.attrs`                                                                                       | `attrs = element.attrib`                                                          |
| 속성 추출 | `attr = element['href']`                                                                                      | `attr = element['href']`                                                          |
| 부모로 이동 | `parent = element.parent`                                                                                     | `parent = element.parent`                                                         |
| 요소의 모든 조상 가져오기 | `parents = list(element.parents)`                                                                             | `parents = list(element.iterancestors())`                                         |
| 조상 중에서 요소 찾기 | `target_parent = element.find_parent("a")`                                                                    | `target_parent = element.find_ancestor(lambda p: p.tag == 'a')`                   |
| 모든 형제 요소 가져오기 | 지원 안 함                                                                                                           | `siblings = element.siblings`                                                     |
| 다음 형제 요소 가져오기 | `next_element = element.next_sibling`                                                                         | `next_element = element.next`                                                     |
| 형제 중에서 요소 하나 찾기 | `target_sibling = element.find_next_sibling("a")`<br/>`target_sibling = element.find_previous_sibling("a")`   | `target_sibling = element.siblings.search(lambda s: s.tag == 'a')`                |
| 형제 중에서 여러 요소 찾기 | `target_sibling = element.find_next_siblings("a")`<br/>`target_sibling = element.find_previous_siblings("a")` | `target_sibling = element.siblings.filter(lambda s: s.tag == 'a')`                |
| 뒤에 나오는 요소 중 하나 찾기 | `target_parent = element.find_next("a")`                                                                      | `target_parent = element.below_elements.search(lambda p: p.tag == 'a')`           |
| 뒤에 나오는 요소 중 여러 개 찾기 | `target_parent = element.find_all_next("a")`                                                                  | `target_parent = element.below_elements.filter(lambda p: p.tag == 'a')`           |
| 조상 중에서 요소 하나 찾기 | `target_parent = element.find_previous("a")` ¹                                                                | `target_parent = element.path.search(lambda p: p.tag == 'a')`                     |
| 조상 중에서 여러 요소 찾기 | `target_parent = element.find_all_previous("a")` ¹                                                            | `target_parent = element.path.filter(lambda p: p.tag == 'a')`                     |
| 이전 형제 요소 가져오기 | `prev_element = element.previous_sibling`                                                                     | `prev_element = element.previous`                                                 |
| 자식으로 이동 | `children = list(element.children)`                                                                           | `children = element.children`                                                     |
| 모든 자손 요소 가져오기 | `children = list(element.descendants)`                                                                        | `children = element.below_elements`                                               |
| story 클래스가 있는 문단 안의 링크 선택 | `group = soup.select('p.story a')`                                                             | `group = page.css('p.story a')`              |




### 전체 예제 {#putting-it-all-together}


**BeautifulSoup 사용:**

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


!!! abstract "**추가 참고 사항:**"



