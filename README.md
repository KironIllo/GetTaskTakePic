# GeTaTaPi

Мобильное приложение-игра, которое даёт повод выйти на улицу: ИИ выдаёт задание найти объект в реальном мире, пользователь фотографирует его, а нейросеть проверяет, подходит ли фото под задание.

---

## О проекте

Людям не хватает простого и игрового повода выходить на улицу и двигаться. Обычные шагомеры и фитнес-приложения мотивируют цифрами, но не дают «квеста».

GeTaTaPi превращает прогулку в игру: выбранная тема и сложность → задание от ИИ → фото найденного объекта → мгновенная проверка нейросетью → результат. Стрики и статистика помогают сформировать привычку.

Понятная причина выйти из дома и ощущение прогресса без сложных настроек и обучающих туториалов - все тут.

---

## Как это работает

1. Пользователь выбирает тему и уровень сложности.
2. Приложение запрашивает у Llama задание на поиск объекта в реальном мире.
3. Пользователь фотографирует объект или выбирает фото из галереи.
4. Фото проходит проверку на адекватность и проверку соответствия заданию.
5. Результат: короткая вибрация — подошло, две «гудящие» — не подошло. Показывается пояснение от ИИ.
6. Фото можно сохранить в галерею устройства, опционально — с геометкой.
7. Стрики, статистика по темам и сложностям, «лучшие фото по мнению ИИ».

---

## Документация

| Файл | Содержание |
|---|---|
| [`docs/01-idea.md`](docs/01-idea.md) | Идея, функции |
| [`docs/02-tz.docx`](docs/02-tz.docx) | Техническое задание: цели, функциональные и нефункциональные требования, user stories, use-case диаграмма, обработка ошибок и офлайн, MoSCoW |
| [`docs/03-stack.docx`](docs/03-stack.docx) | Стек и архитектура: Clean Architecture + MVVM, обоснование инструментов, требования к серверу и приложению, сравнение вариантов серверной части, риски |
| [`docs/UseCase.drawio`](docs/UseCase.drawio) | Use-case диаграмма |
| [`docs/04-architecture.docx`](docs/04-architecture.docx) | Архитектура: слои, сущности и тд. |
| [`docs/05-design-system.docx`](docs/05-design-system.docx) | Дизайн приложения |
| [`docs/design`](docs/design/) | Дизайн приложения: Экраны, карта навигации |
| [`docs/08-backend.docx`](docs/08-backend.docx) | Проектирование: модель данных, спецификация API |
| [`docs/11-server-testing.docx`](docs/11-server-testing.docx) | Тестирование сервера: тест-план, тестовый набор, тест-кейсы |

---

## Стек

| Слой | Технологии |
|---|---|
| **Платформа** | Android, Kotlin, minSdk 26 |
| **UI** | Jetpack Compose, MVVM (StateFlow) |
| **Архитектура** | Clean Architecture (UI → Domain → Data) |
| **Камера / галерея** | CameraX, `ActivityResultContracts.PickVisualMedia` |
| **Сеть** | Retrofit + OkHttp |
| **DI** | Hilt |
| **Локальное хранилище** | Room + DataStore |
| **Backend** | Supabase (Auth, Postgres, Storage, Edge Functions) |
| **AI (задание и проверка)** | OpenRouter: NVIDIA Nemotron 3.5 Super VL и текстовая модель |

Ключ API не хранится в клиенте: запросы идут через прокси — Supabase Edge Function.

---

## Дизайн-система
[Figma: GeTaTaPi Design System](https://www.figma.com/design/i6iI66gVIJOcHyom3WmIaT/GeTaTaPi-project)
[Figma: GeTaTaPi Prototype](https://www.figma.com/proto/i6iI66gVIJOcHyom3WmIaT/GeTaTaPi-project)

---

## Статус проекта

Этап 1 — идея и техническое задание.

- [x] Выбор идеи, создание репозитория, `docs/01-idea.md`
- [x] Техническое задание: `docs/02-tz.docx`, use-case и activity диаграммы
- [x] Стек и паттерн: `docs/03-stack.docx`
- [x] Тег `v0.1-spec`

Этап 2 — Архитектура и дизайн

- [x] Проектирование архитектуры: `docs/04-architecture.docx`
- [x] Дизайн-система: `docs/05-design-system.docx`
- [x] Макеты экранов
- [x] Прототип и карта навигации
- [x] Тег `v0.2-design`

Этап 3. Серверная часть и ее тестирование

- [x] Модель данных, спецификация API `docs/08-backend.docx`, `openapi.yaml`
- [x] Хранилище, CRUD, авторизация `server/`
- [x] Внешние интеграции
- [x] Тестирование сервера `docs/11-server-testing.docx`, `server/test`
- [x] Тег `v0.3-backend`

Этап 4. Разработка мобильного приложения

- [x] Модули domain, data, presentation, di
- [x] Тема и дизайн-система `ui/theme`, `ui/components`
- [x] Domain-слой `data/remote`, `data/mapper`
- [x] Локальное хранилище `data/local`
- [x] Навигация и первый экран
- [x] Остальные экраны
- [x] Аппаратная часть
- [x] Обработка ошибок


[![Android CI](https://github.com/KironIllo/GetTaskTakePic/actions/workflows/android-build.yml/badge.svg)](https://github.com/KironIllo/GetTaskTakePic/actions/workflows/android-build.yml) [![Kover: domain 86.5%, presentation 65.1%](https://img.shields.io/badge/Kover-domain%2086.5%25%20%7C%20presentation%2065.1%25-brightgreen)](docs/25-app-testing.docx)

## Скачать и установить

[Скачать APK v1.0](https://github.com/KironIllo/GetTaskTakePic/releases/download/v1.0/GeTaTaPi-v1.0.apk) · [Страница релиза и QR-код](https://github.com/KironIllo/GetTaskTakePic/releases/tag/v1.0) · [История изменений](CHANGELOG.md)

Понадобится Android 8.0 (API 26) или новее. Откройте скачанный APK и при необходимости разрешите установку из выбранного источника. Для входа, получения заданий и проверки фото нужен интернет.

## Скриншоты

<img src="docs/23-phone-portrait.png" alt="Главный экран: выбор темы и сложности" width="240"> <img src="docs/23-task-portrait.png" alt="Карточка задания и выбор фото" width="240">

## Запуск из исходников

Откройте `GeTaTaPi` в Android Studio с JDK 17 и Android SDK 37.0. В `GeTaTaPi/local.properties` укажите `SUPABASE_URL` и клиентский `SUPABASE_ANON_KEY` своего проекта Supabase. Конфигурацию сервера см. в [документации](docs/08-backend.docx). Ключ провайдера ИИ остаётся на сервере.

```bash
cd GeTaTaPi
./gradlew :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

В Windows используйте `gradlew.bat`. Отчёт о тестировании и исходные цифры бейджа покрытия: [практики 25–27](docs/25-app-testing.docx), [баг-репорты](docs/bug-reports.md).

---