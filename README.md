# Kimiko — исходники 1.1 / Source code 1.1

> ## 🧩 OwnVersion
> Ветка `OwnVersion` — моя версия из локальной папки `kimiko_myver`.
> Основана на `main`, обновлена до **Kimiko 1.1** (228 файлов).
> Репозиторий: https://github.com/vetmolol/Kimiko-1.1-1.21.11-src
>
> ```bash
> git clone -b OwnVersion https://github.com/vetmolol/Kimiko-1.1-1.21.11-src.git
> ```
>
> ## 🧩 OwnVersion (EN)
> Branch `OwnVersion` — my own version from local folder `kimiko_myver`.
> Based on `main`, updated to **Kimiko 1.1** (228 files).
> Repo: https://github.com/vetmolol/Kimiko-1.1-1.21.11-src
>
> ```bash
> git clone -b OwnVersion https://github.com/vetmolol/Kimiko-1.1-1.21.11-src.git
> ```
>
> ---

Русская версия

## Описание
Исходный код модификации **Kimiko 1.1** для Minecraft 1.21.11 (Fabric).

### 🔗 Ссылки
- Сайт проекта: https://kimiko.tech/

---

## Требования
- Minecraft 1.21.11 (Fabric)
- Fabric Loader, совместимый с 1.21.11
- Fabric API (если требуется модом)
- Java JDK 21

## Сборка
Клонируйте репозиторий и соберите проект.

Unix / macOS:

```bash
git clone https://github.com/vetmolol/Kimiko-1.1-1.21.11-src.git
cd Kimiko-1.1-1.21.11-src
./gradlew build
```

Windows (PowerShell или cmd.exe):

```powershell
git clone https://github.com/vetmolol/Kimiko-1.1-1.21.11-src.git
cd Kimiko-1.1-1.21.11-src
gradlew.bat build
```

Если возникают проблемы с зависимостями, выполните:

```bash
./gradlew --refresh-dependencies
```

Собранный артефакт появится в `build/libs/`. Полученный `.jar` можно поместить в папку `mods/` клиента.

---

## Установка (для игроков)
1. Установите Fabric Loader и (при необходимости) Fabric API.
2. Скопируйте полученный `kimiko-*.jar` в `minecraft/mods/`.
3. Запустите Minecraft с профилем Fabric.

---

## Разработка / запуск в IDE
- Откройте проект в IntelliJ IDEA или VSCode.
- Импортируйте Gradle-проект.
- Используйте конфигурацию `runClient` (Fabric Loom) для тестирования.

---

*Опубликовано автором:* [vetmolol](https://github.com/vetmolol)

---

English version

# Kimiko — source 1.1

## Overview
Source code for the Kimiko mod version 1.1 targeting Minecraft 1.21.11 (Fabric).

### Links
- Project website: https://kimiko.tech/

---

## Requirements
- Minecraft 1.21.11 (Fabric)
- Fabric Loader compatible with 1.21.11
- Fabric API (if required by the mod)
- Java JDK 21

## Build
Clone the repository and build the project.

Unix / macOS:

```bash
git clone https://github.com/vetmolol/Kimiko-1.1-1.21.11-src.git
cd Kimiko-1.1-1.21.11-src
./gradlew build
```

Windows (PowerShell or cmd.exe):

```powershell
git clone https://github.com/vetmolol/Kimiko-1.1-1.21.11-src.git
cd Kimiko-1.1-1.21.11-src
gradlew.bat build
```

If you have dependency issues run:

```bash
./gradlew --refresh-dependencies
```

The built artifact will appear in `build/libs/`. Place the resulting `.jar` into the `mods/` folder of the client.

---

## Installation (for players)
1. Install Fabric Loader and Fabric API (if required).
2. Copy the `kimiko-*.jar` into your `minecraft/mods/` directory.
3. Launch Minecraft using the Fabric profile.

---

## Development / IDE
- Open the project in IntelliJ IDEA or VSCode.
- Import the Gradle project.
- Use the `runClient` (Fabric Loom) configuration for testing.

---

Published by: [vetmolol](https://github.com/vetmolol)
