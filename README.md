### /inventory-backend
```
inventory-backend/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── org/ims/inventory/
│   │   │       │
│   │   │       ├── InventoryApplication.java
│   │   │       │   # Точка входу Spring Boot
│   │   │       │
│   │   │       ├── catalog/
│   │   │       │   ├── controller/
│   │   │       │   │   └── ProductCatalogController.java
│   │   │       │   │       # API каталогу товарів
│   │   │       │   ├── domain/
│   │   │       │   │   ├── Product.java
│   │   │       │   │   ├── ProductCategory.java
│   │   │       │   │   └── UnitMeasure.java
│   │   │       │   │       # Сутності каталогу
│   │   │       │   ├── dto/
│   │   │       │   │   └── ProductCatalogDTO.java
│   │   │       │   │       # Передача даних каталогу
│   │   │       │   ├── repository/
│   │   │       │   │   ├── ProductCategoryRepository.java
│   │   │       │   │   ├── ProductRepository.java
│   │   │       │   │   └── UnitMeasureRepository.java
│   │   │       │   │       # Доступ до БД
│   │   │       │   └── service/
│   │   │       │       └── ProductCatalogService.java
│   │   │       │           # Бізнес-логіка каталогу
│   │   │       │
│   │   │       ├── common/
│   │   │       │   ├── controller/
│   │   │       │   │   └── VatRateController.java
│   │   │       │   ├── domain/
│   │   │       │   │   └── VatRate.java
│   │   │       │   ├── enums/
│   │   │       │   │   ├── DeliveryStatus.java
│   │   │       │   │   ├── DocumentStatus.java
│   │   │       │   │   └── Role.java
│   │   │       │   ├── exception/
│   │   │       │   │   ├── BusinessRuleViolationException.java
│   │   │       │   │   ├── GlobalExceptionHandler.java
│   │   │       │   │   ├── ImmutableFieldException.java
│   │   │       │   │   ├── InsufficientQuantityException.java
│   │   │       │   │   ├── InvalidDateException.java
│   │   │       │   │   ├── ResourceAlreadyExistsException.java
│   │   │       │   │   ├── ResourceInUseException.java
│   │   │       │   │   └── ResourceNotFoundException.java
│   │   │       │   │       # Обробка помилок
│   │   │       │   ├── repository/
│   │   │       │   │   └── VatRateRepository.java
│   │   │       │   ├── service/
│   │   │       │   │   └── VatRateService.java
│   │   │       │   └── util/
│   │   │       │       ├── FieldNormalizer.java
│   │   │       │       ├── Validator.java
│   │   │       │       └── VatCalculator.java
│   │   │       │           # Спільні утиліти
│   │   │       │
│   │   │       ├── receipt/
│   │   │       │   ├── inbound/
│   │   │       │   │   ├── controller/
│   │   │       │   │   │   ├── InboundReceiptController.java
│   │   │       │   │   │   └── InboundReceiptItemController.java
│   │   │       │   │   │       # API вхідних накладних
│   │   │       │   │   ├── domain/
│   │   │       │   │   │   ├── InboundReceipt.java
│   │   │       │   │   │   └── InboundReceiptItem.java
│   │   │       │   │   │       # Сутності надходження
│   │   │       │   │   ├── dto/
│   │   │       │   │   │   └── InboundReceiptDTO.java
│   │   │       │   │   ├── repository/
│   │   │       │   │   │   ├── InboundReceiptItemRepository.java
│   │   │       │   │   │   └── InboundReceiptRepository.java
│   │   │       │   │   └── service/
│   │   │       │   │       ├── InboundReceiptItemService.java
│   │   │       │   │       └── InboundReceiptService.java
│   │   │       │   │           # Логіка надходження товарів
│   │   │       │   │
│   │   │       │   └── outbound/
│   │   │       │       ├── controller/
│   │   │       │       │   ├── OutboundReceiptController.java
│   │   │       │       │   └── OutboundReceiptItemController.java
│   │   │       │       ├── domain/
│   │   │       │       │   ├── OutboundReceipt.java
│   │   │       │       │   └── OutboundReceiptItem.java
│   │   │       │       ├── dto/
│   │   │       │       │   └── OutboundReceiptDTO.java
│   │   │       │       ├── repository/
│   │   │       │       │   ├── OutboundReceiptItemRepository.java
│   │   │       │       │   └── OutboundReceiptRepository.java
│   │   │       │       └── service/
│   │   │       │           ├── OutboundReceiptItemService.java
│   │   │       │           └── OutboundReceiptService.java
│   │   │       │               # Логіка відвантаження товарів
│   │   │       │
│   │   │       ├── security/
│   │   │       │   ├── AccountPrincipal.java
│   │   │       │   ├── config/
│   │   │       │   │   └── SecurityConfig.java
│   │   │       │   │       # Налаштування безпеки
│   │   │       │   ├── controller/
│   │   │       │   │   └── AuthController.java
│   │   │       │   │       # API авторизації
│   │   │       │   ├── dto/
│   │   │       │   │   └── AuthDtos.java
│   │   │       │   └── service/
│   │   │       │       ├── AuthService.java
│   │   │       │       ├── JwtFilter.java
│   │   │       │       └── JwtService.java
│   │   │       │           # JWT-авторизація
│   │   │       │
│   │   │       ├── stock/
│   │   │       │   ├── controller/
│   │   │       │   │   └── StockController.java
│   │   │       │   │       # API складських залишків
│   │   │       │   ├── domain/
│   │   │       │   │   ├── Inventory.java
│   │   │       │   │   └── ProductBatch.java
│   │   │       │   │       # Залишки та партії товарів
│   │   │       │   ├── dto/
│   │   │       │   │   └── InventoryDTO.java
│   │   │       │   ├── repository/
│   │   │       │   │   ├── InventoryRepository.java
│   │   │       │   │   └── ProductBatchRepository.java
│   │   │       │   └── service/
│   │   │       │       └── StockService.java
│   │   │       │           # Облік складських залишків
│   │   │       │
│   │   │       └── user/
│   │   │           ├── controller/
│   │   │           │   ├── AccountController.java
│   │   │           │   └── CounterpartyController.java
│   │   │           ├── domain/
│   │           │   │   ├── Account.java
│   │           │   │   ├── Actor.java
│   │           │   │   └── Counterparty.java
│   │           │   ├── dto/
│   │           │   │   └── UserDTO.java
│   │           │   ├── repository/
│   │           │   │   ├── AccountRepository.java
│   │           │   │   ├── ActorRepository.java
│   │           │   │   └── CounterpartyRepository.java
│   │           │   └── service/
│   │           │       ├── AccountService.java
│   │           │       └── CounterpartyService.java
│   │           │           # Користувачі та контрагенти
│   │           │
│   │   └── resources/
│   │       ├── db/
│   │       │   └── migration/
│   │       │       └── V1__initial_schema.sql
│   │       │           # Початкова схема БД
│   │       └── application.properties
│   │           # Конфігурація застосунку
│   │
│   └── test/
│       └── java/org/ims/inventory/
│           └── InventoryApplicationTests.java
│               # Тести застосунку
│
├── gradle/
│   └── wrapper/
│       ├── gradle-wrapper.jar
│       └── gradle-wrapper.properties
│
├── build.gradle       # Залежності та збірка Gradle
├── settings.gradle    # Налаштування Gradle
├── gradlew            # Запуск Gradle (Linux/macOS)
└── gradlew.bat        # Запуск Gradle (Windows)
```

### /inventory-frontend
```
inventory-frontend/
│
├── assets/
│   └── favicon.svg                 # Іконка застосунку
│
├── src/
│   │
│   ├── components/
│   │   ├── ProtectedRoute.jsx      # Захист маршрутів
│   │   │
│   │   ├── forms/
│   │   │   ├── catalog/
│   │   │   │   ├── CategoryDetails.jsx
│   │   │   │   ├── CategoryForm.jsx
│   │   │   │   ├── MeasureDetails.jsx
│   │   │   │   ├── MeasureForm.jsx
│   │   │   │   ├── ProductDetails.jsx
│   │   │   │   └── ProductForm.jsx
│   │   │   │       # Форми та деталі каталогу
│   │   │   │
│   │   │   ├── receipt/
│   │   │   │   ├── InboundReceiptForm.jsx
│   │   │   │   ├── InboundReceiptItemForm.jsx
│   │   │   │   ├── OutboundReceiptForm.jsx
│   │   │   │   └── OutboundReceiptItemForm.jsx
│   │   │   │       # Форми вхідних та вихідних накладних
│   │   │   │
│   │   │   └── user/
│   │   │       └── CounterpartyForm.jsx
│   │   │           # Форма контрагента
│   │   │
│   │   ├── modals/
│   │   │   ├── ConfirmModal.jsx    # Підтвердження дій
│   │   │   ├── FormModal.jsx       # Модальне вікно форми
│   │   │   └── Modal.jsx           # Базове модальне вікно
│   │   │
│   │   └── ui/
│   │       ├── Notification.jsx    # Сповіщення
│   │       ├── PageLayout.jsx      # Макет сторінки
│   │       ├── Pagination.jsx      # Пагінація
│   │       ├── Table.jsx           # Таблиця даних
│   │       │
│   │       ├── cards/
│   │       │   └── DeveloperCard.jsx
│   │       │       # Картка розробника
│   │       │
│   │       ├── footer/
│   │       │   └── Footer.jsx      # Нижня частина інтерфейсу
│   │       │
│   │       └── header/
│   │           ├── Header.jsx
│   │           ├── UserManagementModal.jsx
│   │           ├── UserMenu.jsx
│   │           └── UserSettingsModal.jsx
│   │               # Верхня панель та керування користувачем
│   │
│   ├── hooks/
│   │   ├── catalog/
│   │   │   ├── useCategoryEventHandler.js
│   │   │   ├── useCounterpartyEventHandler.js
│   │   │   ├── useMeasureEventHandler.js
│   │   │   └── useProductEventHandler.js
│   │   │       # Обробка подій каталогу
│   │   │
│   │   └── receipt/
│   │       ├── useInboundReceiptEventHandler.js
│   │       └── useOutboundReceiptEventHandler.js
│   │           # Обробка подій накладних
│   │
│   ├── mappers/
│   │   ├── catalog/
│   │   │   ├── CategoryMapper.js
│   │   │   ├── MeasureMapper.js
│   │   │   └── ProductMapper.js
│   │   │       # Перетворення даних каталогу
│   │   │
│   │   ├── receipt/
│   │   │   ├── InboundReceiptItemMapper.js
│   │   │   ├── InboundReceiptMapper.js
│   │   │   ├── OutboundReceiptItemMapper.js
│   │   │   └── OutboundReceiptMapper.js
│   │   │       # Перетворення даних накладних
│   │   │
│   │   ├── stock/
│   │   │   └── StockMapper.js      # Перетворення даних залишків
│   │   │
│   │   └── user/
│   │       ├── CounterpartyMapper.js
│   │       └── UserMapper.js
│   │           # Перетворення даних користувачів
│   │
│   ├── pages/
│   │   ├── LoginPage.jsx           # Авторизація
│   │   │
│   │   ├── catalog/
│   │   │   ├── CategoryPage.jsx    # Категорії товарів
│   │   │   ├── MeasurePage.jsx     # Одиниці вимірювання
│   │   │   └── ProductPage.jsx     # Товари
│   │   │
│   │   ├── main/
│   │   │   ├── DashboardPage.jsx   # Головна панель
│   │   │   └── MainLayout.jsx      # Основний макет
│   │   │
│   │   ├── receipt/
│   │   │   ├── InboundReceiptPage.jsx
│   │   │   └── OutboundReceiptPage.jsx
│   │   │       # Сторінки накладних
│   │   │
│   │   ├── stock/
│   │   │   └── StockPage.jsx       # Складські залишки
│   │   │
│   │   └── user/
│   │       └── CounterpartyPage.jsx
│   │           # Контрагенти
│   │
│   ├── services/
│   │   ├── VatRateService.js      # Робота зі ставками ПДВ
│   │   │
│   │   ├── catalog/
│   │   │   └── ProductService.js  # API каталогу
│   │   │
│   │   ├── core/
│   │   │   ├── ApiService.js      # Базова взаємодія з API
│   │   │   └── AuthService.js     # Авторизація
│   │   │
│   │   ├── receipt/
│   │   │   ├── InboundReceiptService.js
│   │   │   └── OutboundReceiptService.js
│   │   │       # API накладних
│   │   │
│   │   ├── stock/
│   │   │   └── StockService.js    # API складських залишків
│   │   │
│   │   └── user/
│   │       ├── CounterpartyService.js
│   │       └── UserService.js
│   │           # API користувачів
│   │
│   ├── util/
│   │   └── DateFormatter.js       # Форматування дат
│   │
│   ├── App.jsx                    # Кореневий компонент
│   ├── main.jsx                   # Точка входу React
│   └── index.css                  # Глобальні стилі
│
├── index.html                     # HTML-шаблон
├── package.json                   # Залежності проєкту
├── package-lock.json              # Фіксація версій залежностей
├── vite.config.js                 # Конфігурація Vite
└── eslint.config.js               # Налаштування ESLint
```