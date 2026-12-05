# Публикация mmexan на GitHub

Пошагово, без установки программ — всё делается в браузере.

## 1. Создать репозиторий

1. Откройте https://github.com/new
2. **Repository name:** `mmexan`
3. **Visibility:** Public
4. Не ставьте галочки README / .gitignore / license — они уже подготовлены.
5. Нажмите **Create repository**.

## 2. Загрузить исходники

В пустом репозитории нажмите **uploading an existing file**.

Перетащите в окно **содержимое** папки `mmexan-source-2.9` (не саму папку, а файлы внутри:
`app`, `gradle`, `build.gradle.kts`, `settings.gradle.kts`, `gradle.properties`,
`README.md`, `.gitignore`).

> `.gitignore` и `local.properties` браузер может не показать в проводнике — включите
> отображение скрытых файлов. `local.properties`, `build/`, `.gradle/`, `dist/` и ключи
> подписи загружать нельзя: они исключены намеренно.

Нажмите **Commit changes**.

## 3. Выпустить релиз с APK

1. В репозитории откройте **Releases → Draft a new release**.
2. **Choose a tag:** `v2.9` → **Create new tag on publish**.
3. **Release title:** `mmexan 2.9`.
4. **Describe this release** — вставьте changelog:

```
• Material You: тональная палитра, выразительная типографика, мягкие карточки
• Выбор анимации исчезновения виджета: растворение, сжатие, улёт, мгновенно
• Фильтры стали необязательными — новые виджеты создаются без фильтра
• Виджет заполняет всю ячейку — без чёрных полос
• В настройках указан художник, за аватаркой спрятан сюрприз
```

5. Перетащите в **Attach binaries** файл `mmexan-2.9-full.apk` (35 МБ, лимит GitHub — 2 ГБ).
6. **Publish release**.

Ссылка вида `https://github.com/<логин>/mmexan/releases/latest` — её можно давать пользователям.

## 4. Если позже поставите Git

```bash
cd MemoriesWidget
git init
git add .
git commit -m "mmexan 2.9"
git branch -M main
git remote add origin https://github.com/<логин>/mmexan.git
git push -u origin main
```

Обновление версии:

1. Поднять `versionCode` и `versionName` в `app/build.gradle.kts`.
2. Собрать `assembleRelease`, подписать APK.
3. Новый тег `v3.0` и релиз с новым APK.

## Что нельзя публиковать

- `MemoriesWidget-release.jks` и пароли к нему — ключ подписи, без него обновления приложения невозможны.
- `local.properties` — локальный путь к Android SDK.
- `dist/` и `app/build/` — старые сборки и артефакты.
