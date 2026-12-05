# mmexan — виджеты-воспоминания для Android

Нативное Android-приложение на Kotlin: Jetpack Compose (редактор) + Jetpack Glance (AppWidget),
Room, WorkManager, ручное кадрирование и рендер финального Bitmap на Canvas.

**Версия:** 2.9 · **Package:** `com.mmexan` · **minSdk 26 / targetSdk 35**

## Возможности

- Виджеты-воспоминания на рабочий стол: фото, форма, рамка, подпись, дата и стикер.
- Material You с динамическими цветами обоев и праздничной темой.
- Своя галерея фотографий, кадрирование с зумом и свободным панорамированием.
- Фильтры по желанию: тёплый винтаж, ч/б, ретро, выцветший, виньетка.
- Ротация фото 15 минут / 30 минут / час / день, порядок по очереди или случайно.
- Выбор анимации исчезновения карточки: растворение, сжатие, улёт или мгновенно.
- Пасхалка: десять нажатий на аватарку художника в настройках.

Готовый APK: [Releases](../../releases).

## 1. Структура проекта

```
MemoriesWidget/
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
├── gradle/wrapper/gradle-wrapper.properties
└── app/
    ├── build.gradle.kts
    ├── proguard-rules.pro
    └── src/main/
        ├── AndroidManifest.xml
        ├── java/com/memories/widget/
        │   ├── MemoriesApp.kt                  // Application, синглтоны БД и репозитория
        │   ├── MainActivity.kt                 // Compose-хост, deep link из виджета
        │   ├── domain/
        │   │   └── Models.kt                   // ShapeType, FrameStyle, PhotoFilter, WidgetConfig, Photo, Crop
        │   ├── data/
        │   │   ├── Entities.kt                 // WidgetEntity, PhotoEntity, WidgetWithCount
        │   │   ├── Daos.kt                     // WidgetDao, PhotoDao
        │   │   ├── Mappers.kt                  // Entity <-> domain
        │   │   ├── AppDatabase.kt              // Room
        │   │   ├── PhotoStore.kt               // импорт, сжатие до 1600 px, EXIF-дата
        │   │   └── WidgetRepository.kt         // единая точка доступа к данным
        │   ├── render/
        │   │   ├── ShapePaths.kt               // квадрат/круг/овал/сердце/звезда/цветок/squircle/полароид
        │   │   ├── CropMath.kt                 // геометрия кропа: cover + zoom + pan + поворот
        │   │   ├── ColorFilters.kt             // ColorMatrix: винтаж, ч/б, ретро, выцветший, яркость/контраст
        │   │   ├── TextTools.kt                // шрифты, дата, «Прошло X дней/лет»
        │   │   ├── WidgetRenderer.kt           // финальный Bitmap: маска, фото, рамка, плёнка, текст, стикер
        │   │   └── RenderCache.kt              // PNG-кэш для Glance + очистка
        │   ├── widget/
        │   │   ├── MemoriesWidget.kt           // GlanceAppWidget + разметка виджета
        │   │   ├── MemoriesWidgetReceiver.kt   // приёмник, удаление/ресайз
        │   │   ├── WidgetActions.kt           // NextPhotoAction (ActionCallback)
        │   │   ├── WidgetGeometry.kt          // размер в px из appWidgetOptions, лимит пикселей
        │   │   ├── WidgetScheduler.kt         // уникальная периодическая работа на виджет
        │   │   ├── PhotoRotationWorker.kt     // смена индекса + обновление виджета
        │   │   ├── WidgetPinner.kt            // requestPinAppWidget
        │   │   ├── PinResultReceiver.kt       // appWidgetId -> привязка конфига
        │   │   └── WidgetUpdater.kt           // точечное обновление Glance по configId
        │   └── ui/
        │       ├── AppNav.kt
        │       ├── Components.kt              // SectionCard, ChoiceRow, SliderRow, ColorRow, EmojiRow
        │       ├── Labels.kt                  // русские подписи enum'ов
        │       ├── PinHelpDialog.kt
        │       ├── ContextExt.kt
        │       ├── theme/Theme.kt
        │       ├── home/HomeScreen.kt + HomeViewModel.kt
        │       ├── editor/EditorScreen.kt + EditorViewModel.kt + LivePreview.kt
        │       ├── crop/CropScreen.kt
        │       └── viewer/PhotoViewerScreen.kt
        └── res/
            ├── drawable/ (иконки, widget_preview, bg_badge)
            ├── mipmap-anydpi-v26/ic_launcher*.xml
            ├── values/ (strings, colors, themes)
            └── xml/
                ├── memories_widget_info.xml   // appwidget-provider
                ├── backup_rules.xml
                └── data_extraction_rules.xml
```

## 2. Зависимости (`app/build.gradle.kts`)

| Библиотека | Версия | Зачем |
|---|---|---|
| AGP / Kotlin / KSP | 8.7.3 / 2.0.21 / 2.0.21-1.0.28 | сборка, Compose-плагин, Room-кодогенерация |
| compose-bom | 2024.12.01 | ui, foundation, material3, icons-extended |
| activity-compose | 1.9.3 | setContent, photo picker contracts |
| lifecycle-* | 2.8.7 | ViewModel, collectAsStateWithLifecycle |
| navigation-compose | 2.8.5 | home / editor / crop / viewer |
| glance-appwidget, glance-material3 | 1.1.1 | AppWidget на Compose |
| room-runtime, room-ktx, compiler (ksp) | 2.6.1 | конфигурации и фото |
| work-runtime-ktx | 2.9.1 | автосмена фото (минимум 15 мин) |
| exifinterface | 1.3.7 | дата съёмки |
| material | 1.12.0 | базис XML-темы `Theme.Material3.DayNight` |

`compileSdk 35`, `minSdk 26` (нужен `requestPinAppWidget` и `java.time`), `targetSdk 35`, JVM 17.

## 3. Схема Room

`widgets` — одна строка на конфигурацию виджета:

| Поле | Тип | Смысл |
|---|---|---|
| id | Long PK autoGenerate | локальный id конфигурации |
| appWidgetId | Int? UNIQUE-по-смыслу | id экземпляра на рабочем столе, `null` пока не добавлен |
| name, isDraft | String, Boolean | название; черновик скрыт из списка и удаляется при выходе |
| photoMode | String | `GALLERY` / `SINGLE` |
| shape | String | `SQUARE, RECTANGLE, CIRCLE, OVAL, HEART, STAR, POLAROID, FLOWER, SQUIRCLE` |
| frameStyle, frameWidthDp, frameColor, frameColor2 | | рамка: нет/цветная/двойная/градиент/плёнка |
| shadowEnabled, shadowRadiusDp | | тень |
| filter, brightness, contrast | | эффекты Bitmap/ColorMatrix |
| cornerRadiusDp, paddingDp | | геометрия |
| title, note, showDate, showCounter, textColor, plateAlpha, font, sticker | | текст и стикеры |
| intervalMinutes, rotationOrder, currentIndex | | автосмена и текущее фото |
| sizePreset | String | `SMALL 2x2` / `MEDIUM 4x2` / `LARGE 4x4` (предпросмотр и стартовый размер) |
| createdAt, updatedAt | Long | сортировка и инвалидация кэша рендера |

`photos` — фото виджета:

| Поле | Тип | Смысл |
|---|---|---|
| id | Long PK | |
| widgetId | Long FK → widgets.id, CASCADE, index | |
| path | String, index | файл во `filesDir/photos/*.jpg` |
| sortIndex | Int | порядок в галерее |
| takenAt | Long? | дата из EXIF |
| zoom, offsetX, offsetY, rotationQuarter | Float/Float/Float/Int | ручной кроп (offset нормализован −1..1) |

Отношение 1:N, удаление виджета каскадно удаляет фото; файлы удаляются репозиторием,
если на путь больше не ссылается ни одна строка (важно для дубликатов).

## 3.1 Интерфейс (Material You)

- Тема: dynamic color на Android 12+, тёплая кремово-терракотовая схема как fallback.
- «Мои виджеты»: крупные карточки с реальным превью выбранной формы, бейджи
  «Альбом: N фото» / «15 мин», кнопки «На экран», дублирование, удаление; FAB по центру снизу.
- Конструктор: верхняя половина — превью на обоях рабочего стола (fallback — сетка иконок),
  нижняя — панель с 5 вкладками (Фото, Форма, Рамка, Текст, Ещё) и свайпом между ними,
  карусель форм с миниатюрами, haptic-отклик на выборе.
- После сохранения — экран «Установить на экран» с `requestPinAppWidget` и ручной инструкцией.
- Действие по тапу настраивается: следующее фото или открытие снимка; второе действие — на кнопке в углу.
- Анимации: пружинное сжатие кнопок (`spring`), haptic-тик на нажатиях, смена вкладок и кадров
  превью через `AnimatedContent(fadeIn + scaleIn)`, свайп между вкладками.
- Загрузка: морфинг-индикатор (суперэллипсы перетекают друг в друга) и shimmer-скелетоны
  вместо спиннеров.
- По умолчанию виджет чистый: только фото в выбранной форме. Текст, дата, шрифт, выравнивание
  и плашка включаются переключателем «Добавить подпись / дату».
- Память: рендер виджета ограничен 900 px и 700 000 пикселей, исходные Bitmap рециклируются,
  PNG-кэш чистится; фото всегда лежит во `filesDir/photos`, поэтому удаление оригинала
  в галерее виджет не ломает.

## 4. Как это работает**Импорт фото.** `PickMultipleVisualMedia` / `PickVisualMedia` (системный Photo Picker,
без разрешений). `PhotoStore` декодирует с `inSampleSize`, сжимает в JPEG (≤1600 px),
читает `TAG_DATETIME_ORIGINAL` и кладёт файл во внутреннее хранилище.

**Рендер.** `WidgetRenderer.render(context, config, photo, w, h)`:
1. padding + толщина рамки → `inner`;
2. для `POLAROID` резервируется нижняя белая полоса, для `FILM` — верхняя/нижняя перфорация;
3. `ShapePaths.build()` даёт `Path` (superellipse для squircle, безье для сердца, полярная роза для цветка);
4. фото грузится под размер, кроп считается `CropMath` (cover-масштаб × zoom, pan, поворот 90°);
5. `ColorMatrixColorFilter` + виньетка, затем рамка (solid/двойная/градиент), тень через `setShadowLayer`;
6. текст: заголовок, дата EXIF, счётчик, заметка, плашка, стикер — с авто-уменьшением под площадь.

Результат кэшируется в `cacheDir/widget_render/<hash>.png`; хэш включает `updatedAt`, id фото,
кроп, размеры и все поля конфига.

**Виджет.** `MemoriesWidget : GlanceAppWidget`, `SizeMode.Exact`. В `provideGlance`
читается `appWidgetId` по `GlanceId`, конфиг из Room (если виджет добавлен из системного
списка — создаётся дефолтный), размер берётся из `AppWidgetManager.getAppWidgetOptions`
(лимит 1 000 000 px, чтобы не ловить OOM/лимиты RemoteViews), рендерится файл и отдаётся
в `Image(provider = ImageProvider(file))`.

**Интерактив.** Вся площадь — `actionRunCallback<NextPhotoAction>()`: инкремент
`currentIndex` (последовательно или случайно) + `update`. Кнопка `↗` — `actionStartActivity`
с `EXTRA_PHOTO_ID`, `MainActivity` открывает полноэкранный просмотрщик.

**Автосмена.** На каждый конфиг — уникальная `PeriodicWorkRequest`
(`photo_rotation_<id>`, 15/30/60/1440 мин, `ExistingPeriodicWorkPolicy.UPDATE`).
Воркер меняет `currentIndex` и обновляет только привязанные Glance-инстансы.
При удалении виджета с рабочего стола работа отменяется, конфиг остаётся в приложении.

**Добавление на рабочий стол.** `AppWidgetManager.requestPinAppWidget()` c
`PendingIntent` на `PinResultReceiver`: в колбэке приходит `EXTRA_APPWIDGET_ID`,
конфиг привязывается, планировщик запускается, виджет перерисовывается. Если
лаунчер не поддерживает пин — показывается инструкция (долгий тап → «Виджеты»).

**Ресайз.** `memories_widget_info.xml`: `resizeMode="horizontal|vertical"`,
`minResizeWidth/Height 110dp`, `maxResize 360dp`. При изменении размера
`onAppWidgetOptionsChanged` → `WidgetUpdater.updateWidgetId` → `provideGlance`
заново считает пиксели и рендерит Bitmap под новое соотношение сторон.

## 5. Сборка

1. Открыть папку `MemoriesWidget` в Android Studio (Ladybug/Meerkat или новее).
2. Создать `local.properties` с `sdk.dir=...` (Android Studio сделает сам).
3. `./gradlew :app:assembleDebug` или Run.
4. Первый запуск: «Новый виджет» → добавить фото → настроить → «Сохранить» →
   на главном экране «На главный экран».

## 6. Осознанные ограничения

- Поворот в кропе — шагами 90°, чтобы не появлялись пустые углы; зум и пан свободные.
- Шрифты — системные семейства (sans/serif/mono/cursive/condensed); для кастомных
  `.ttf` добавьте `res/font` и расширьте `TextTools.typeface`.
- `sizePreset` влияет на предпросмотр и стартовый размер; фактический размер на
  рабочем столе задаёт лаунчер, `requestPinAppWidget` не принимает span.
- Эмодзи-стикеры рисуются системным шрифтом; на устройствах без нужного эмодзи
  может отобразиться квадрат.
- Виджет нельзя удалить программно с чужого рабочего стола: после удаления конфига
  в приложении экземпляр на экране остаётся пустым (появится «Нет фотографий»),
  пока пользователь не уберёт его вручную. Если виджет добавлен из системного
  списка, для него автоматически создаётся пустая конфигурация — её можно
  настроить и она появится в списке «Мои виджеты».
