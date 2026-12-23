# BuyAll
Экзаменационный проект UIB, тема 14 — платформа для покупки и продажи одежды.

## Быстрый запуск (IntelliJ IDEA)
1. Распаковать ZIP. File → Open → папка BuyAll (или pom.xml).
2. Выбрать JDK 17 или новее: File → Project Structure → Project SDK.
3. Нажать Load Maven Changes (Maven установит H2). Открыть src/main/java/com/example/app/Main.java и нажать зелёный треугольник Run.
4. Готово: база H2 создаётся автоматически в data/buyall.mv.db.

Демо: buyer / buyer123 (покупатель), seller / seller123 (продавец), admin / admin123 (администратор). Это локальные учебные аккаунты; не использовать как производственные пароли. Регистрация создаёт нового покупателя/продавца. Оплата только имитация.

## Сборка и проверки
- Maven: `mvn clean package`. Зависимость H2 объявлена в pom.xml.
- Локальная сборка с JDK: `sh build.sh` (Windows: `build.cmd`).
- Интеграционные и графические проверки: `sh test.sh` (Windows: `test.cmd`). Они не используют рабочую базу.

## Возможности
- Регистрация и вход; проверка пароля, уникального логина.
- Каталог, поиск, фильтр категории, сортировка по цене и названию.
- Создание, чтение, изменение и снятие объявлений. Продавец меняет свои, администратор любые.
- Карточка подробностей, корзина с количеством, два демонстрационных способа оплаты.
- Покупка с атомарным списанием остатка и историей; запрет покупки собственного объявления.
- JDBC + H2, PreparedStatement, SQL, внешние ключи, индексы, транзакция.
- Фоновый Thread/Runnable для запросов; изменения Swing только в EDT.

## Чистая архитектура
```
src/main/java/com/example/app
├── application
│   ├── usecase
│   │   ├── ClothingUseCase.java / ClothingService.java
│   │   ├── AuthUseCase.java / AuthService.java
│   │   ├── OrderUseCase.java / OrderService.java
│   │   └── PasswordHasher.java
│   └── dto/ClothingDto.java
├── domain
│   ├── entity/Clothing.java, User.java, Customer.java, Admin.java, Cart.java, Order.java
│   ├── repository/ClothingRepository.java, UserRepository.java, OrderRepository.java
│   └── BusinessException.java
├── infrastructure
│   ├── repository/ClothingRepositoryImpl.java, UserRepositoryImpl.java, OrderRepositoryImpl.java
│   └── datasource/DatabaseConfig.java
├── presentation
│   ├── controller/MarketController.java
│   └── ui/MainFrame.java
└── Main.java
src/main/resources/db.properties, schema.sql
```
MainFrame → MarketController → ClothingUseCase → ClothingService → ClothingRepository → ClothingRepositoryImpl → H2.
Направление зависимостей: Presentation → Application → Domain; Infrastructure реализует интерфейсы Domain. Main связывает компоненты. 

## Материалы
docs/REPORT.html — оформленный отчёт с иллюстрациями: открыть в браузере, печатать в PDF через Ctrl/Cmd+P (A4).
docs/DEFENSE.md — план выступления 5–7 минут и ответы.
docs/test-results.txt, docs/gui-test.txt — фактические результаты тестов.
