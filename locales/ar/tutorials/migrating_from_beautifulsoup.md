---
---





|-----------------------------------------------------------------|---------------------------------------------------------------------------------------------------------------|-----------------------------------------------------------------------------------|
| تحليل HTML من نص | `soup = BeautifulSoup(html, 'html.parser')`                                                                   | `page = Selector(html)`                                                           |
| العثور على عنصر واحد | `element = soup.find('div', class_='example')`                                                                | `element = page.find('div', class_='example')`                                    |
| العثور على عدة عناصر | `elements = soup.find_all('div', class_='example')`                                                           | `elements = page.find_all('div', class_='example')`                               |
| العثور على عنصر واحد، مثال 2 | `element = soup.find('div', attrs={"class": "example"})`                                                      | `element = page.find('div', {"class": "example"})`                                |
| العثور على عنصر واحد، مثال 3 | `element = soup.find(re.compile("^b"))`                                                                       | `element = page.find(lambda e: re.search(r"^b", e.tag) is not None)` |
| العثور على عنصر واحد، مثال 4 | `element = soup.find(lambda e: len(list(e.children)) > 0)`                                                    | `element = page.find(lambda e: len(e.children) > 0)`                              |
| العثور على عنصر واحد، مثال 5 | `element = soup.find(["a", "b"])`                                                                             | `element = page.find(["a", "b"])`                                                 |
| العثور على عنصر حسب نصه | `element = soup.find(text="some text")`                                                                       | `element = page.find_by_text("some text", partial=False)`                         |
| استخدام CSS للعثور على أول عنصر مطابق | `elements = soup.select_one('div.example')`                                                                   | `elements = page.css('div.example').first`                                        |
| استخدام CSS للعثور على كل العناصر المطابقة | `elements = soup.select('div.example')`                                                                       | `elements = page.css('div.example')`                                              |
| عرض مصدر الصفحة أو العنصر بتنسيق واضح | `prettified = soup.prettify()`                                                                                | `prettified = page.prettify()`                                                    |
| عرض مصدر الصفحة أو العنصر دون تحسين التنسيق | `source = str(soup)`                                                                                          | `source = page.html_content`                                                      |
| قراءة اسم وسم العنصر | `name = element.name`                                                                                         | `name = element.tag`                                                              |
| استخراج نص العنصر | `string = element.string`                                                                                     | `string = element.text`                                                           |
| استخراج كل النص في المستند أو داخل وسم | `text = soup.get_text(strip=True)`                                                                            | `text = page.get_all_text(strip=True)`                                            |
| الوصول إلى قاموس الخصائص | `attrs = element.attrs`                                                                                       | `attrs = element.attrib`                                                          |
| استخراج الخصائص | `attr = element['href']`                                                                                      | `attr = element['href']`                                                          |
| الانتقال إلى العنصر الأب | `parent = element.parent`                                                                                     | `parent = element.parent`                                                         |
| قراءة كل أسلاف العنصر | `parents = list(element.parents)`                                                                             | `parents = list(element.iterancestors())`                                         |
| البحث عن عنصر بين أسلاف العنصر | `target_parent = element.find_parent("a")`                                                                    | `target_parent = element.find_ancestor(lambda p: p.tag == 'a')`                   |
| قراءة كل العناصر المجاورة | غير متاح                                                                                                           | `siblings = element.siblings`                                                     |
| قراءة العنصر المجاور التالي | `next_element = element.next_sibling`                                                                         | `next_element = element.next`                                                     |
| البحث عن عنصر بين العناصر المجاورة | `target_sibling = element.find_next_sibling("a")`<br/>`target_sibling = element.find_previous_sibling("a")`   | `target_sibling = element.siblings.search(lambda s: s.tag == 'a')`                |
| البحث عن عدة عناصر بين العناصر المجاورة | `target_sibling = element.find_next_siblings("a")`<br/>`target_sibling = element.find_previous_siblings("a")` | `target_sibling = element.siblings.filter(lambda s: s.tag == 'a')`                |
| البحث عن عنصر بين العناصر التالية | `target_parent = element.find_next("a")`                                                                      | `target_parent = element.below_elements.search(lambda p: p.tag == 'a')`           |
| البحث عن عدة عناصر بين العناصر التالية | `target_parent = element.find_all_next("a")`                                                                  | `target_parent = element.below_elements.filter(lambda p: p.tag == 'a')`           |
| البحث عن عنصر بين الأسلاف | `target_parent = element.find_previous("a")` ¹                                                                | `target_parent = element.path.search(lambda p: p.tag == 'a')`                     |
| البحث عن عدة عناصر بين الأسلاف | `target_parent = element.find_all_previous("a")` ¹                                                            | `target_parent = element.path.filter(lambda p: p.tag == 'a')`                     |
| قراءة العنصر المجاور السابق | `prev_element = element.previous_sibling`                                                                     | `prev_element = element.previous`                                                 |
| الانتقال إلى العناصر الأبناء | `children = list(element.children)`                                                                           | `children = element.children`                                                     |
| قراءة جميع العناصر التابعة | `children = list(element.descendants)`                                                                        | `children = element.below_elements`                                               |
| اختيار الروابط داخل فقرات story | `group = soup.select('p.story a')`                                                             | `group = page.css('p.story a')`              |




### تطبيق ذلك في مثال كامل {#putting-it-all-together}


**باستخدام BeautifulSoup:**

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


!!! abstract "**ملاحظات إضافية:**"



