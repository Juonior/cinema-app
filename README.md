<h1 align="center">CinePass</h1>

<p align="center">Кинотеатр в кармане — афиша, выбор мест и билеты с QR-кодом.</p>

<p align="center">
  <img src="https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin"/>
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white" alt="Compose"/>
  <img src="https://img.shields.io/badge/Min%20SDK-24-3DDC84?logo=android&logoColor=white" alt="Min SDK 24"/>
  <img src="https://img.shields.io/badge/Architecture-Clean%20%2B%20MVVM-FF6F00" alt="Architecture"/>
  <img src="https://img.shields.io/badge/Backend-Ktor%20%2B%20PostgreSQL-2C3E50?logo=ktor&logoColor=white" alt="Backend"/>
</p>

---

## О приложении

**CinePass** — клиент-серверное мобильное приложение для продажи билетов в кинотеатр.
Современный тёмный интерфейс на Jetpack Compose, ролевая модель (гость / пользователь /
администратор) и собственный REST-бэкенд на Ktor с PostgreSQL.

Приложение открывается сразу на афише в режиме гостя — вход требуется только для покупки
билетов и личных разделов.

## Возможности

- **Афиша и поиск** — подборка «Сейчас в кино» и «Скоро», поиск по названию, жанру и режиссёру.
- **Детальная страница фильма** — описание, рейтинг, длительность, расписание сеансов.
- **Покупка билета** — интерактивная схема зала с выбором мест (обычные / VIP), выбор способа оплаты, билет с QR-кодом.
- **Мои билеты** — активные и прошедшие; детальный просмотр зала и места; **сдача билета** до начала сеанса.
- **Избранное** — отметка фильмов сердечком и отдельный экран избранного.
- **Роли:**
  - *Гость* — просмотр афиши, поиска и карточек фильмов;
  - *Пользователь* — покупка, билеты, профиль, избранное;
  - *Администратор* — панель аналитики (выручка по кинотеатрам, продажи, средний чек) и настройки (изменение цен по форматам, сброс базы билетов).

## Скриншоты

### Вход · Афиша · Профиль

<table>
  <tr>
    <td align="center"><img src="https://i.postimg.cc/RVc045z9/image.png" width="230"/><br/><sub><b>Авторизация</b></sub></td>
    <td align="center"><img src="https://i.postimg.cc/wj2TRXvc/image.png" width="230"/><br/><sub><b>Афиша</b></sub></td>
    <td align="center"><img src="https://i.postimg.cc/JzpMzR6F/image.png" width="230"/><br/><sub><b>Профиль</b></sub></td>
  </tr>
</table>

### Покупка билета

<table>
  <tr>
    <td align="center"><img src="https://i.postimg.cc/MTMWLgY5/image.png" width="210"/><br/><sub><b>Фильм детально</b></sub></td>
    <td align="center"><img src="https://i.postimg.cc/0QT81ZWy/image.png" width="210"/><br/><sub><b>Выбор места</b></sub></td>
    <td align="center"><img src="https://i.postimg.cc/rmB82gn5/image.png" width="210"/><br/><sub><b>Выбор оплаты</b></sub></td>
    <td align="center"><img src="https://i.postimg.cc/HnbTY5Rv/image.png" width="210"/><br/><sub><b>Билет куплен</b></sub></td>
  </tr>
</table>

### Операции с билетами

<table>
  <tr>
    <td align="center"><img src="https://i.postimg.cc/37kdxzKP/image.png" width="230"/><br/><sub><b>Мои билеты</b></sub></td>
    <td align="center"><img src="https://i.postimg.cc/Mp6zwnDf/image.png" width="230"/><br/><sub><b>Билет — детально, ч.1</b></sub></td>
    <td align="center"><img src="https://i.postimg.cc/kgJ7C2ch/image.png" width="230"/><br/><sub><b>Билет — детально, ч.2</b></sub></td>
  </tr>
</table>

### Администрирование

<table>
  <tr>
    <td align="center"><img src="https://i.postimg.cc/qRnPyrwN/image.png" width="230"/><br/><sub><b>Профиль администратора</b></sub></td>
    <td align="center"><img src="https://i.postimg.cc/MHmg3Yg0/image.png" width="230"/><br/><sub><b>Панель аналитики</b></sub></td>
    <td align="center"><img src="https://i.postimg.cc/66VsQ9Th/image.png" width="230"/><br/><sub><b>Настройки</b></sub></td>
  </tr>
</table>

## Технологии

- **Kotlin** + **Jetpack Compose**, **Material 3**, тёмная фирменная тема
- **MVVM** поверх **Clean Architecture** (слои `domain` / `data` / `presentation`) с use case'ами
- **Navigation Compose** — навигация и нижний бар
- **Retrofit** + **OkHttp** + **kotlinx.serialization** — работа с REST API, JWT через интерцептор
- **DataStore** — хранение сессии (токен, роль) и избранного
- **Coil** — загрузка изображений
- **Coroutines / Flow** — асинхронность и реактивные состояния

## Архитектура

```
com.example.cinema_app
├── domain         // бизнес-модели, интерфейсы репозиториев, use cases
├── data           // реализации репозиториев, Retrofit-источники, DTO + мапперы, DataStore
├── presentation   // экраны Compose, ViewModel'и, навигация, тема, компоненты
└── di             // композиционный корень (AppContainer)
```

Слой `presentation` зависит только от `domain` (use cases), а `data` реализует контракты `domain`.
Это позволяет менять источник данных (моки ↔ реальный сервер) без правок UI.

## Бэкенд

Отдельный сервис на **Ktor** (JWT-авторизация, Swagger UI) c хранением пользователей, броней и
цен в **PostgreSQL** (Exposed + HikariCP), разворачивается через **Docker Compose**.
Эндпоинты: `/movies/*`, `/showtimes/{id}/seats`, `/auth/*`, `/me`, `/bookings`, `/admin/*`.

## Запуск

1. Клонировать репозиторий и открыть в Android Studio.
2. Указать адрес бэкенда в [`app/build.gradle.kts`](app/build.gradle.kts) — поле `API_BASE_URL`:
   - локальный сервер с эмулятора — `http://10.0.2.2:8080/`;
   - развёрнутый сервер — `http://<ip>:8080/`.
3. Запустить конфигурацию **app** на устройстве или эмуляторе (Android 7.0+, API 24).

## Демо-доступы

| Роль          | Email                          | Пароль |
|---------------|--------------------------------|--------|
| Пользователь  | `alex.morozov@cinepass.app`    | `12345`|
| Администратор | `admin@cinepass.app`           | `admin`|

Либо «Продолжить как гость» — для просмотра афиши без входа.
