# LessonImageUpload

Учебный Android-проект: загрузка картинок в **бесплатное** онлайн-хранилище [ImgBB](https://imgbb.com/).

Приложение показывает полный цикл: **выбор картинки из галереи → кодирование в Base64 → HTTP-запрос через Retrofit → получение публичной ссылки → отображение и копирование URL**.

## Почему ImgBB

- Полностью бесплатный (в том числе для учебных проектов).
- Регистрация за 10 секунд, API-ключ выдают сразу.
- Простейший REST API — не нужен OAuth.
- Прямые CDN-ссылки на загруженные изображения.

Документация API: <https://api.imgbb.com/>.

## Стек

- Kotlin + Jetpack Compose (Material 3)
- Retrofit 2 + OkHttp (сеть)
- Gson (парсинг JSON)
- Coil 3 (отображение картинок по URL)
- ViewModel + StateFlow (MVVM)
- Coroutines (асинхронная загрузка)

## Структура проекта

```
app/src/main/java/com/example/lesson_image_upload/
├── MainActivity.kt              # Точка входа, подключает Compose-экран
├── data/
│   ├── ImgBBApi.kt              # Retrofit-интерфейс (POST /1/upload)
│   ├── ImgBBResponse.kt         # Data-классы ответа ImgBB
│   ├── RetrofitClient.kt        # Singleton Retrofit + OkHttp
│   └── ImageUploadRepository.kt # Чтение Uri, Base64, вызов API
└── ui/
    ├── UploadViewModel.kt       # MVVM: состояние и бизнес-логика
    ├── UploadScreen.kt          # Compose-UI
    └── theme/                   # Material 3 тема
```

## Как запустить

### 1. Получите бесплатный API-ключ ImgBB

1. Зарегистрируйтесь на <https://imgbb.com/>.
2. Перейдите на <https://api.imgbb.com/> и нажмите **Get API key**.
3. Скопируйте ключ (строка вида `abcdef0123456789...`).

### 2. Добавьте ключ в `local.properties`

Откройте файл `local.properties` в корне проекта (или создайте его, скопировав `local.properties.example`) и добавьте строку:

```properties
IMGBB_API_KEY=ваш_ключ_здесь
```

Ключ подхватывается через `buildConfigField` в `app/build.gradle.kts` и попадает в `BuildConfig.IMGBB_API_KEY`. В VCS файл `local.properties` **не** коммитится.

### 3. Соберите и запустите

Откройте проект в Android Studio (Koala/Meerkat или новее) и запустите на устройстве/эмуляторе с Android 7.0+ (API 24+).

## Как это работает (кратко для студентов)

1. **Пикер.** `ActivityResultContracts.GetContent()` вызывает системный photo picker — на Android 13+ он не требует `READ_MEDIA_IMAGES`.
2. **Чтение файла.** По `Uri` открываем `InputStream` через `ContentResolver` и читаем байты.
3. **Кодирование.** Превращаем байты в строку Base64 (`Base64.NO_WRAP`).
4. **Отправка.** Retrofit делает `POST https://api.imgbb.com/1/upload?key=...` с form-полем `image=<base64>`.
5. **Парсинг.** Gson превращает JSON в `ImgBBResponse`. Берём `data.display_url`.
6. **Отображение.** Coil загружает картинку по URL, рядом — кнопки «Копировать» и «Открыть в браузере».

## Возможные улучшения (задания на дом)

- [ ] Добавить камеру (`TakePicture`) как альтернативный источник.
- [ ] Сохранять историю загрузок в Room DB.
- [ ] Поддержать multipart-загрузку (без Base64) через `MultipartBody.Part`.
- [ ] Показывать прогресс через `ProgressRequestBody`.
- [ ] Вынести `ImageUploadRepository` через Hilt/DI.
- [ ] Написать unit-тесты на `UploadViewModel` и instrumented-тесты на экран.

## Альтернативные бесплатные хранилища

Если захочется сменить провайдера:

| Сервис | Плюсы | Минусы |
|---|---|---|
| **ImgBB** | Простейший API, моментальный ключ | Только картинки |
| Imgur | Популярный, есть альбомы | Нужна OAuth-регистрация приложения |
| Cloudinary | Трансформации на лету | Сложнее API, квоты по трафику |
| Firebase Storage | Интеграция с Google | Нужен google-services.json, Firebase-проект |
| Supabase Storage | Open-source, S3-совместимый | Нужен аккаунт Supabase |
