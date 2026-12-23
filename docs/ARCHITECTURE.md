## Чистая архитектура (по фото преподавателя)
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
Направление зависимостей: Presentation → Application → Domain; Infrastructure реализует интерфейсы Domain. Main связывает компоненты. Отдельного пакета strategy нет: Comparator расположен в ClothingService. В MainFrame вложенные компоненты Swing и консольный режим.
