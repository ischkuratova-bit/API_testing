# API testing (AQA)

##  О проекте

В этом проекте я реализовала набор автоматизированных тестов для проверки REST API учебного сервиса [Reqres.in](https://reqres.in/). Главная особенность — **сравнение трёх популярных HTTP-клиентов** (OkHttp, REST Assured, Retrofit) на одной и той же задаче. Это позволило мне на практике оценить их сильные и слабые стороны, удобство синтаксиса и применимость в разных сценариях.


---

##  Технологический стек

| Технология | Версия | Назначение |
|------------|--------|------------|
| **Java** | 11+ | Основной язык проекта |
| **JUnit 5** | 5.x | Тестовый фреймворк |
| **OkHttp** | 4.x | HTTP-клиент (Task 1) |
| **REST Assured** | 5.x | HTTP-клиент (Task 2) |
| **Retrofit 2** | 2.9+ | HTTP-клиент (Task 3) |
| **Jackson** | 2.x | Сериализация JSON (OkHttp) |
| **Gson** | 2.x | Сериализация JSON (Retrofit) |
| **Lombok** | 1.18.x | Уменьшение бойлерплейта |
| **Gradle** | 8.x | Система сборки |

---

##  Структура проекта

```

├── src/
│   ├── main/java/api/dto/
│   │   ├── UserRequest.java          # DTO для запросов (Lombok @Data)
│   │   ├── UserResponse.java         # DTO с Jackson + Gson (универсальный)
│   │   └── UserResponse2.java        # DTO на Java 17 Records
│   │
│   └── test/java/api/tests/
│       ├── task1/                    # OkHttp + Jackson
│       │   ├── TestBase.java
│       │   └── ReqresApiTest.java
│       │
│       ├── task2/                    # REST Assured + Records
│       │   ├── RestAssuredTestBase.java
│       │   └── ReqresApiRestAssuredTest.java
│       │
│       └── task3/                    # Retrofit 2 + Gson
│           ├── RetrofitTestBase.java
│           ├── ReqresApiService.java # Интерфейс API
│           └── ReqresApiRetrofitTest.java
│
├── experiments/
│   └── UResponse_ИИ.java            # Эксперимент с ИИ-генерацией кода
│
├── build.gradle
└── README.md
```

---

##  Что проверяется

### Эндпоинты API Reqres.in:
- ✅ `GET /users?page=2` — получение списка пользователей
- ✅ `GET /users/9999` — запрос несуществующего пользователя (404)
- ✅ `POST /users` — создание нового пользователя (201)
- ✅ `POST /users` (с пустыми полями) — обработка null-значений
- ✅ `PUT /users/2` — обновление данных пользователя (200)
- ✅ `DELETE /users/2` — удаление пользователя (204 No Content)

---

##  Три подхода к одной задаче

### Task 1: OkHttp + Jackson (низкоуровневый подход)
```java
Request request = new Request.Builder()
        .url(BASE_URL + "/users?page=2")
        .build();
try (Response response = client.newCall(request).execute()) {
    assertResponseStatus(response, 200);
    UserResponse userResponse = objectMapper.readValue(
        response.body().string(), UserResponse.class);
    assertEquals(2, userResponse.getPage());
}
```
**Особенности:** ручной разбор JSON, `try-with-resources`, полный контроль над запросом.

### Task 2: REST Assured (декларативный подход)
```java
UserResponse2 response = given()
        .queryParam("page", 2)
        .when()
        .get("/users")
        .then()
        .statusCode(200)
        .extract()
        .as(UserResponse2.class);
```
**Особенности:** fluent API (`given/when/then`), автоматическая сериализация, Java Records.

### Task 3: Retrofit 2 (типобезопасный подход)
```java
Response<UserResponse> response = apiService.getUsers(2).execute();
assertTrue(response.isSuccessful());
assertEquals(200, response.code());
assertEquals(2, response.body().getPage());
```
**Особенности:** интерфейс API с аннотациями `@GET/@POST`, типобезопасность через `Call<T>`.

---

##  Сравнение подходов

| Критерий | OkHttp | REST Assured | Retrofit |
|----------|--------|--------------|----------|
| **Объём кода** | Много | Минимум | Средне |
| **Читаемость** | Средняя | Высокая | Высокая |
| **Типобезопасность** | Ручная | Автоматическая | Компилятор |
| **Гибкость** | Максимальная | Средняя | Средняя |
| **Кривая обучения** | Крутая | Пологая | Средняя |
| **Для каких задач** | Сложные кейсы | Быстрые тесты | Продакшен |

---

##  Эксперимент с ИИ

В проекте представлен файл **`UResponse_ИИ.java`** — результат эксперимента по генерации DTO с помощью ИИ.

**Промпт для ИИ:**  
*"Преобразуй этот Java-класс с @Data в Java-запись: [код класса]"*

**Выявленные ошибки ИИ:**
1. ❌ Оставил `@Data` от Lombok (не нужен для records)
2. ❌ Импортировал `lombok.Data` (избыточно)
3. ❌ Нарушил Java Naming Convention (`per_page` вместо `perPage`)

**Вывод:** ИИ — полезный инструмент, но требует критической проверки и понимания базовых конвенций языка.

---

##  Быстрый старт

```bash
# Клонирование
git clone https://github.com/ваш-логин/AQA2.git
cd AQA2

# Запуск всех тестов
./gradlew test

# Запуск конкретной задачи
./gradlew test --tests "api.tests.task1.ReqresApiTest"
./gradlew test --tests "api.tests.task2.ReqresApiRestAssuredTest"
./gradlew test --tests "api.tests.task3.ReqresApiRetrofitTest"
```

---

##  Особенности реализации

### 1. Поддержка двух JSON-библиотек
В `UserResponse.java` используются аннотации **и для Jackson, и для Gson**:
```java
@SerializedName("createdAt")  // Gson
@JsonProperty("createdAt")     // Jackson
private String createdAt;
```
Это обеспечивает совместимость с разными HTTP-клиентами.

### 2. Защита от Rate Limiting
В `TestBase.java` добавлена пауза `Thread.sleep(1500)` между тестами, чтобы избежать ошибки **429 Too Many Requests** от Cloudflare.

### 3. Java Records
Файл `UserResponse2.java` демонстрирует современный подход с использованием **Java Records** (Java 16+) для неизменяемых DTO.

---

##  Решение типичных проблем

| Проблема | Решение |
|----------|---------|
| `429 Too Many Requests` | Увеличить `Thread.sleep()` в `TestBase` |
| `NullPointerException` при чтении body | Использовать `try-with-resources` для `Response` |
| Ошибка парсинга JSON | Проверить аннотации `@JsonProperty` / `@SerializedName` |
| `404` вместо `200` | Проверить корректность `BASE_URL` |

---

##  Ключевые навыки, полученные в проекте

✅ Работа с **REST API** на практике  
✅ Сравнение **3 HTTP-клиентов** в реальных задачах  
✅ Сериализация JSON через **Jackson, Gson, встроенные механизмы**  
✅ Понимание **HTTP-методов** и **кодов состояния**  
✅ Использование **Lombok** и **Java Records**  
✅ Написание **позитивных и негативных** тест-кейсов  
✅ Критическая оценка **ИИ-генерированного кода**  
✅ Паттерн **Test Base Class** для переиспользования инфраструктуры  

---
