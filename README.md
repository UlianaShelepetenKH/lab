# Android Movie & Character Tracker

Навчальний Android-застосунок, створений у межах лабораторних робіт з розробки мобільних застосунків. Проєкт демонструє використання сучасних Android-технологій для побудови застосунку з навігацією, локальним збереженням даних, мережевими запитами, фоновими завданнями та сповіщеннями.

## Основні можливості

- Навігація між екранами за допомогою Navigation Compose.
- Типобезпечна передача параметрів між екранами.
- Авторизація користувача та збереження історії входів.
- Локальне збереження даних у Room.
- Безпечне зберігання конфіденційної інформації через EncryptedSharedPreferences.
- Отримання персонажів із Rick and Morty API.
- Кешування отриманих даних у локальній базі даних.
- Завантаження зображень за допомогою Coil.
- Виконання фонових завдань через WorkManager.
- Надсилання локальних сповіщень через NotificationManager.

## Використані технології

| Технологія | Призначення |
|---|---|
| Kotlin | Основна мова програмування |
| Jetpack Compose | Створення інтерфейсу |
| Material 3 | Компоненти інтерфейсу |
| Navigation Compose | Навігація між екранами |
| Room | Локальна база даних |
| Retrofit | HTTP-запити до API |
| Gson | Обробка JSON |
| Coil | Завантаження зображень |
| WorkManager | Фонові завдання |
| NotificationManager | Локальні сповіщення |
| EncryptedSharedPreferences | Безпечне зберігання даних |
| ViewModel | Керування станом екранів |
| Kotlin Coroutines | Асинхронні операції |
| Flow / StateFlow | Реактивна робота з даними |

## Архітектура

Проєкт використовує архітектурний підхід MVVM (Model–View–ViewModel).

- **Model** — сутності Room, DTO та моделі даних.
- **View** — екрани, створені за допомогою Jetpack Compose.
- **ViewModel** — керування станом інтерфейсу та взаємодія з Repository.
- **Repository** — отримання даних із мережі та локальної бази даних.

Основний потік даних:

`UI → ViewModel → Repository → Retrofit / Room`

## API

Для отримання інформації про персонажів використовується публічний Rick and Morty API:

https://rickandmortyapi.com/api/character

## Структура проєкту

```text
com.example.lab1/
├── data/
│   ├── Movie.kt
│   ├── UserEntity.kt
│   ├── ItemEntity.kt
│   ├── UserDao.kt
│   ├── ItemDao.kt
│   ├── AppDatabase.kt
│   ├── ApiService.kt
│   ├── CharacterDto.kt
│   └── ItemRepository.kt
├── notifications/
│   └── NotificationHelper.kt
├── worker/
│   └── SyncWorker.kt
├── ui/
│   ├── LoginScreen.kt
│   ├── HomeScreen.kt
│   ├── ProfileScreen.kt
│   ├── ItemsScreen.kt
│   └── SyncWorkerButton.kt
├── viewmodel/
│   └── ItemsViewModel.kt
├── NavigationRoutes.kt
├── AppNavigation.kt
└── MainActivity.kt
```


## Інструкція із запуску

1. Встановити Android Studio.
2. Відкрити проєкт через `File → Open`.
3. Дочекатися завершення Gradle Sync.
4. Переконатися, що емулятор або Android-пристрій використовує сумісну версію Android.
5. Запустити застосунок кнопкою **Run**.

Для мережевих запитів потрібне підключення до Інтернету.

## Тестування

Для перевірки логіки застосунку передбачено використання Unit-тестів, JUnit та MockK. Тестування ViewModel дає змогу перевіряти обробку станів і результатів роботи Repository без запуску інтерфейсу.

## Навчальна мета

Проєкт створено для практичного засвоєння принципів розробки Android-застосунків, роботи з локальними та мережевими даними, архітектури MVVM, асинхронних операцій, безпечного зберігання інформації та автоматизованого тестування.