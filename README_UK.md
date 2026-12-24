<div align="center">
    <img src="assets/images/logo/logo.svg" alt="IMS Logo" width="150" height="auto" />
    <h1>Inventory Management System</h1>
    <p>Open Source Inventory Management System</p>
    <h3><a href="/README.md">English</a> • Українська</h3>
</div>

![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.0.1-6DB33F?logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Database-4169E1?logo=postgresql&logoColor=white)
![Hibernate](https://img.shields.io/badge/Hibernate-ORM-59666C?logo=hibernate&logoColor=white)
![Gradle](https://img.shields.io/badge/Gradle-Build-02303A?logo=gradle&logoColor=white)

![GitHub last commit](https://img.shields.io/github/last-commit/eternaltempted/inventory-management-system)
![GitHub repo size](https://img.shields.io/github/repo-size/eternaltempted/inventory-management-system)
![GitHub issues](https://img.shields.io/github/issues/eternaltempted/inventory-management-system)
![GitHub stars](https://img.shields.io/github/stars/eternaltempted/inventory-management-system)

## Про проєкт 📦
IMS (або Inventory Management System) - система управління складськими залишками з відкритим вихідним кодом, що надає можливість гнучко керувати процесами складського обліку та документації. Основною частиною системи є розроблена серверна частина застосунку на Java/Spring Boot на основі реляційної бази даних PostgreSQL 18.7. Клієнтську частину застосунку реалізовано за допомогою React з використанням DaisyUI та Tailwind CSS як готових бібліотек для стилізації вебінтерфейсу. 

Клієнтська частина взаємодіє з серверною частиною застосунку за допомогою REST API та використовує кінцеві точки для відправки HTTP-запитів до серверної частини у форматі JSON. Для відправки запитів до сервера користувачу необхідно бути авторизованим в системі, інакше запит буде відхилено з статусом `401 Unauthorized`.

Переглянути документацію застосунку можна тут: **soon**

## Використання 🕹️

> [!WARNING]
> ## Попередження щодо використання продукту
> Програмний продукт знаходиться в активній розробці, тож деякі функції або компоненти можуть некоректно працювати та відображатися на сторінках. У разі виявлення проблем, будь ласка, зверніться до <a href="https://github.com/eternaltempted/inventory-management-system/issues/new">сторінки Issues</a> та повідомте про недолік.

Для того, щоб розпочати використання застосунку, вам необхідно здійснити кілька дій, які потребують правильної ініціалізації окремих компонентів системи:

1. Завантажте PostgreSQL Server, Node.js та JDK 21 на комп'ютер.
2. Створіть сервер бази даних для заповнення даних до конфігурації сервера `application.properties`.
3. Заповніть конфігурацію сервера `application.properties`, вказавши наступні дані:

```yaml
# Конфігурація PostgreSQL
spring.datasource.url=jdbc:postgresql://<адреса>:<порт>/<назва бази даних>
spring.datasource.username=<юзернейм>
spring.datasource.password=<пароль>

# Секретний ключ JWT довжиною 32 байти
security.jwt.secret=<ключ>
```

4. Запустіть термінал в директорії серверної частини застосунку та введіть команду `./gradlew bootRun (Linux/MacOS)` або `.\gradlew bootRun (Windows)`.
5. Після успішної ініціалізації сервера запустіть термінал в директорії клієнтської частини `/inventory-frontend` та введіть команди: `npm ci` та `npm run dev`.
6. Здійсніть вхід на сайт `http://localhost:5173` та введіть дані адміністратора. Дані адміністратора відображаються в терміналі при першому успішному запуску сервера. Після цього продукт готовий до використання.

## Функціонал 🎯
Використовуючи застосунок, можна здійснювати багато важливих операцій, що стосуються складського обліку та документообігу на підприємстві. Актуальні функції вебзастосунку наведено нижче.

- Реєстрація акту надходження товарів до складу
- Реєстрація акту відвантаження товарів зі складу
- Створення довідникової інформації про товарні позиції
- Керування товарними позиціями складу
- Керування інвентарем та партіями складу
- Керування користувачами системи
- Керування контрагентами підприємства

## Технологічний стек 🏗️

### Серверна частина застосунку (Backend)
Програмний продукт реалізовано з використанням **Java 21, Spring Boot та Gradle.** **Spring Cache** використовується для кешування довідникової інформації підприємства та автоматичне очищення кешу у разі актуалізації даних. **Spring Security** використовується для забезпечення механізмів безпеки системи, наприклад, обмеження доступу до окремих кінцевих точок для інших користувачів системи. **Spring Data JPA** та **Hibernate** використовується для роботи з реляційною базою даних через Java-об'єкти. **Flyway** використовується для керування версіями SQL-міграцій бази даних. **JJWT** використовується для формування токенів автентифікації з застосуванням корисних даних (payload). У якості бази даних обрано **PostgreSQL**.

### Клієнтська частина застосунку (Frontend)
Програмний продукт реалізовано з використанням вебстандартів **HTML, CSS, JavaScript** та застосуванням бібліотеки **React** для побудови інтерфейсу. Інструмент **Vite** використовується для розробки та збирання проєкту, та **Node.js** використано для роботи інструментів розробки та пакетного менеджера `npm`. Стилізація компонентів забезпечується бібліотеками **Tailwind CSS** та **DaisyUI**, що надають готові компоненти.

## Ліцензія ⚠️
Програмний продукт розповсюджується за ліцензією <a href="https://choosealicense.com/licenses/mit/">MIT</a>. Дивіться <a href="/LICENSE.txt">LICENSE.txt</a> для отримання додаткової інформації.

## Автор 🧑🏼‍🦱
Продукт розробляється та підтримується розробником eternaltempted.

GitHub: https://github.com/eternaltempted