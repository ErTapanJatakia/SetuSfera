---
title: "اكتب نظام تخزين خاصًا للتحليل التكيفي"
---

# كتابة نظام الاسترجاع الخاص بك {#writing-your-retrieval-system}


قد ترغب مثلًا في استخدام Firebase ومشاركة قاعدة البيانات بين عدة عناكب على أجهزة مختلفة. هذه فكرة مفيدة، لأن قاعدة البيانات المتاحة عبر الإنترنت تسمح للعناكب بمشاركة بيانات التحليل التكيفي.

لكي يعمل صنف التخزين الخاص بك، يجب أن يحقق هذه المتطلبات الثلاثة:

2. أن يستخدم decorator باسم `functools.lru_cache` فوق الصنف، ليتبع نمط Singleton مثل الأصناف الأخرى.
3. أن ينفّذ الدالتين `save` و`retrieve` وفقًا لتلميحات الأنواع:
    - لا تُرجع دالة `save` قيمة، وتستقبل معاملين من المكتبة:
        * الثاني نص يمثل المعرّف المستخدم للاسترجاع. يجب أن يكون الجمع بين هذا المعرّف ومعامل `url` الممرّر عند الإنشاء فريدًا لكل سجل، وإلا ستختلط بيانات `adaptive`.
    - تستقبل دالة `retrieve` نصًا يمثل المعرّف. تستخدمه مع `url` الممرّر عند الإنشاء لاسترجاع قاموس العنصر من قاعدة البيانات. إذا كان موجودًا تُرجعه، وإلا تُرجع `None`.


إذا استوفى الصنف هذه الشروط، فبقية الخطوات بسيطة. وإذا كنت ستستخدم المكتبة في تطبيق متعدد threads، فتأكد أن الصنف يدعم ذلك بأمان. الصنف الافتراضي آمن للاستخدام مع threads متعددة.


## مثال عملي: التخزين باستخدام Redis {#real-world-example-redis-storage}

إليك مثالًا عمليًا أكثر باستخدام Redis، أنشأه الذكاء الاصطناعي:

```python
import redis
import orjson
from functools import lru_cache

@lru_cache(None)
class RedisStorage(StorageSystemMixin):
    def __init__(self, host='localhost', port=6379, db=0, url=None):
        super().__init__(url)
        self.redis = redis.Redis(
            host=host,
            port=port,
            db=db,
            decode_responses=False
        )
        
    def save(self, element, identifier: str) -> None:
        # Convert element to dictionary
        element_dict = _StorageTools.element_to_dict(element)
        
        # Create key
        
        # Store as JSON
        self.redis.set(
            key,
            orjson.dumps(element_dict)
        )
        
    def retrieve(self, identifier: str) -> dict | None:
        # Get data
        data = self.redis.get(key)
        
        # Parse JSON if exists
        if data:
            return orjson.loads(data)
        return None
```
