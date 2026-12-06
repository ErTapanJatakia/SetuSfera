---
title: "Своё хранилище для адаптивного парсинга"
---

# Своя система хранения и поиска {#writing-your-retrieval-system}


Например, можно использовать Firebase и общую базу данных для нескольких пауков на разных компьютерах. Такая удалённая база позволяет паукам обмениваться данными адаптивного парсинга.

Чтобы класс хранилища работал, выполните три условия:

2. Добавьте над классом декоратор `functools.lru_cache`, чтобы использовать шаблон Singleton, как в других классах.
3. Реализуйте методы `save` и `retrieve` с указанными типами:
    - Метод `save` ничего не возвращает и получает два аргумента от библиотеки.
        * Второй представляет собой строковый идентификатор для поиска. Сочетание этого идентификатора и аргумента `url` из конструктора должно быть уникальным для каждой записи. Иначе данные `adaptive` смешаются.
    - Метод `retrieve` принимает строковый идентификатор. Вместе с `url`, полученным при создании объекта, он используется для поиска словаря элемента в базе данных. Если запись найдена, метод возвращает её, иначе `None`.


Если класс соответствует этим условиям, остальное несложно. Для многопоточного приложения убедитесь, что класс безопасно работает с несколькими потоками. Класс по умолчанию поддерживает такую работу.



## Практический пример: хранилище Redis {#real-world-example-redis-storage}

Вот практический пример с Redis, созданный с помощью ИИ:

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
