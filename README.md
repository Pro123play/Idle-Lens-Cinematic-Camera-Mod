# Idle-Lens-Cinematic-Camera-Mod
(EN)

**Idle Lens** is an independent, client-side cinematic AFK camera mod for **Minecraft 1.20.1 (Forge)**.  
Inspired by **[AFK Cinematics](https://modrinth.com/mod/afk-cinematics)**, this project is a **non-copyright-infringing backport with custom code to make the same stuff possible without infringing**, enhanced with new camera modes, cave-aware mob tracking, and full in-game configuration.

Step away from your keyboard and watch your world turn into a movie—complete with smooth orbital flybys, dynamic mob tracking (even through walls and caves), valuable artifact framing, and customizable cinema letterbox bars.

> **Source-Available & Copyright Notice:**  
> Inspired by **[AFK Cinematics](https://modrinth.com/mod/afk-cinematics)**, this mod is a clean-room, **non-copyright-infringing backport with custom code to make the same stuff possible without infringing**. The source code is publicly available on GitHub for transparency, educational inspection, and copyright verification, while this project itself remains **All Rights Reserved** (no redistribution or re-uploads without explicit permission from the author).

***

## ✨ Features

* **3 Seamless Director Control Modes (Switch on the fly):**
  * **Auto (AFK):** Activates automatically after a configurable period of inactivity. Any keyboard or mouse movement exits smoothly (unless Mouse Lock is active).
  * **Semi-Auto:** Triggered manually via hotkey. Automatically cycles angles and targets while ignoring mouse movements; exits on keyboard movement or toggle key.
  * **Manual:** Activated when skipping angles manually. Locks the camera in cinematic mode regardless of mouse or keyboard input until toggled off.
* **5 Target Modes:**
  * **Player Only:** Classic cinematic orbits and slow pans focused purely on your character.
  * **Player & Mobs:** Alternates between your character and nearby living entities—tracking moving mobs through caves, behind walls, and including modded creatures.
  * **Player, Artifacts & Light:** Highlights your character, armor stands, item frames containing valuable items (diamond, netherite, enchanted gear/books, clocks), and lonely torches/lanterns in the dark.
  * **Environment Only (Mobs & Decor):** Ignores the player completely and films the living world, mobs, and treasures around you.
  * **Mobs Only:** Tracks exclusively living creatures within scan radius.
* **Smooth Cinema Letterbox Bars:** Customizable black bars with independent Fade-In / Fade-Out transparency and slide animations.
* **Mouse Lock:** Prevents accidental mouse bumps from ruining a great shot or canceling Auto AFK mode.
* **In-Game Config GUI:** Full built-in configuration screen accessible directly from the Forge Mods menu (also compatible with *Configured* and *Catalogue*).
* **Gags & Fun (Easter Egg):** Optional toggle in settings to keep the camera orbiting while the world is frozen on the Pause menu, complete with a *"Hide Interface"* button for clean screenshots.

***

## ⌨️ Default Hotkeys

All keybindings can be customized in **Options → Controls → Key Binds** under the **Idle Lens** category:

| Default Key | Action | Description |
| :--- | :--- | :--- |
| **`V`** | **Toggle Cinematic (Semi-Auto)** | Starts or stops cinematic mode manually without waiting for the AFK timer. |
| **`B`** | **Next Angle / Target (Manual)** | Immediately switches to a new random camera angle/target and enters Manual mode. |
| **`C`** | **Cycle Target Mode** | Switches between *Player Only*, *Player & Mobs*, *Player & Artifacts*, *Environment Only*, and *Mobs Only*. |
| **`N`** | **Lock Mouse in Cinematic** | Toggles mouse lock so moving or clicking the mouse won't rotate your character or exit Auto mode. |

***

## ⚙️ Configuration

Click **Mods → Idle Lens: Cinematic Camera Mod → Config** in-game (or edit `config/afkcinematics-client.toml`) to customize:
* **AFK Timeout (sec):** Inactivity delay before Auto mode starts (default: `45`).
* **Scan Radius:** Search range in blocks for mobs, armor stands, frames, and torches (default: `48`).
* **Min / Max Shot Duration (sec):** How long each camera angle lasts (default: `5` – `9` sec).
* **Flyby Orbit Chance (%):** Probability of smooth 360° orbital flybys vs. slow panning shots (default: `75%`).
* **Cinema Black Bars:** Toggle letterbox bars, adjust their height, and set the Fade-In/Out duration in seconds (default: `1.5` sec).
* **Cinema FOV & Camera Speed:** Adjust telephoto zoom and camera movement speed.
* **Gags & Fun:** Enable camera motion while paused.

***

## 📦 Installation

1. Install **Minecraft 1.20.1** with **Minecraft Forge** (`47.3.0` or newer).
2. Download the latest `idle-lens-*.jar` from Releases.
3. Place the `.jar` file into your `.minecraft/mods` folder.
4. *(Client-side only — does not need to be installed on servers.)*

***
(RU)
Это независимый клиентский мод для **Minecraft 1.20.1 (Forge)**, добавляющий кинематографичную камеру для режима AFK (бездействия).
Проект вдохновлен модификацией **[AFK Cinematics](https://modrinth.com/mod/afk-cinematics)**. Это полностью самостоятельная реализация, созданная с нуля (clean-room разработка) без нарушения авторских прав оригинала. Мод дополнен новыми режимами работы камеры, функцией отслеживания существ (включая тех, что находятся в пещерах или за стенами) и полноценным внутриигровым меню настроек.

Отойдите от клавиатуры и превратите свой игровой мир в настоящий фильм: вас ждут плавные облеты вокруг объектов, динамическое слежение за существами (даже сквозь стены и в пещерах), эффектная фокусировка на ценных предметах и ​​настраиваемые кинематографические «черные полосы» (letterbox).

> **Открытый исходный код и информация об авторских правах:**
> Проект вдохновлен модификацией **[AFK Cinematics](https://modrinth.com/mod/afk-cinematics)**. Данный мод является полностью самостоятельной разработкой, созданной с нуля без нарушения авторских прав оригинала. Исходный код доступен на GitHub для обеспечения прозрачности, ознакомления в образовательных целях и проверки соблюдения авторских прав. При этом все права на сам проект защищены (**All Rights Reserved**): распространение или повторная публикация мода без прямого разрешения автора запрещены.

***

## ✨ Возможности

* **3 режима управления камерой (с возможностью переключения «на лету»):**
* **Автоматический (AFK):** Активируется сам по истечении заданного времени бездействия. Любое движение мышью или нажатие клавиши плавно отключает режим (если не включена блокировка мыши). 
* **Полуавтоматический:** Запускается вручную с помощью горячей клавиши. Камера автоматически меняет ракурсы и цели, игнорируя движения мыши; режим отключается при нажатии клавиш на клавиатуре или повторном использовании горячей клавиши. 
* **Ручной:** Активируется при самостоятельной смене ракурсов. Камера фиксируется в кинематографическом режиме и не реагирует на ввод с мыши или клавиатуры до тех пор, пока вы его не отключите.
* **5 режимов выбора целей:**
* **Только игрок:** Классические кинематографические облеты и плавные панорамы, сфокусированные исключительно на вашем персонаже. 
* **Игрок и существа:** Камера поочередно фокусируется на вашем персонаже и ближайших живых существах — отслеживая их перемещения даже в пещерах или за стенами (включая существ из других модов). * **Игрок, артефакты и источники света:** камера фокусируется на вашем персонаже, стойках для брони, рамках с ценными предметами (алмазы, незерит, зачарованное снаряжение/книги, часы), а также на отдельно стоящих факелах или фонарях в темноте. 
* **Только окружение (существа и декор):** игрок полностью игнорируется; камера снимает окружающий мир, существ и сокровища. 
* **Только существа:** камера отслеживает исключительно живых существ в радиусе сканирования.
* **Кинематографичные «черные полосы»:** настраиваемые черные полосы по краям экрана с независимой регулировкой появления/исчезновения (плавное проявление) и анимацией скольжения.
* **Блокировка мыши:** предотвращает случайные движения мышью, которые могут испортить удачный кадр или прервать автоматический режим AFK.
* **Внутриигровое меню настроек (GUI):** полноценное меню конфигурации, доступное прямо из списка модов Forge (также совместимо с модами *Configured* и *Catalogue*).
* **Развлечения и «пасхалки»:** в настройках можно включить опцию, позволяющую камере продолжать движение, даже когда игра поставлена ​​на паузу; также доступна кнопка «Скрыть интерфейс» для создания «чистых» скриншотов.

***

## ⌨️ Стандартные горячие клавиши

Все сочетания клавиш можно изменить в разделе **Настройки → Управление → Назначение клавиш** (категория **Idle Lens**):

| Клавиша | Действие | Описание |
| :--- | :--- | :--- |
| **`V`** | **Вкл./выкл. кинематографичный режим (полуавтоматический)** | Запуск или остановка режима вручную, не дожидаясь срабатывания таймера AFK. |
| **`B`** | **Следующий ракурс / объект (ручной режим)** | Мгновенный переход к новому случайному ракурсу или объекту; активация ручного режима. |
| **`C`** | **Смена режима отслеживания** | Переключение между режимами: *Только игрок*, *Игрок и существа*, *Игрок и артефакты*, *Только окружение* и *Только существа*. |
| **`N`** | **Блокировка мыши в кинематографичном режиме** | Включение/отключение блокировки мыши: движения или клики не будут поворачивать персонажа и не отключат автоматический режим. | ---

## ⚙️ Настройка

В игре перейдите в раздел **Mods → Idle Lens: Cinematic Camera Mod → Config** (или отредактируйте файл `config/afkcinematics-client.toml`), чтобы настроить следующие параметры:
* **Тайм-аут AFK (сек.):** Время бездействия, по истечении которого включается автоматический режим (по умолчанию: `45`).
* **Радиус поиска:** Дальность (в блоках) для обнаружения мобов, стоек для брони, рамок и факелов (по умолчанию: `48`).
* **Мин./макс. длительность кадра (сек.):** Продолжительность отображения каждого ракурса камеры (по умолчанию: от `5` до `9` сек.).
* **Вероятность кругового облета (%):** Шанс того, что камера совершит плавный круговой облет (360°) вместо медленного панорамирования (по умолчанию: `75%`).
* **Кинематографические черные полосы:** Включение/отключение черных полос (как в кино), настройка их высоты, а также длительности их появления и исчезновения (по умолчанию: `1,5` сек.).
* **Угол обзора (FOV) и скорость камеры:** Настройка зума (телеобъектива) и скорости движения камеры.
* **Развлечения и эффекты:** Возможность включить движение камеры даже во время паузы в игре.

***

## 📦 Установка

1. Установите **Minecraft 1.20.1** с использованием **Minecraft Forge** (версии `47.3.0` или новее).
2. Скачайте актуальный файл `idle-lens-*.jar` из раздела релизов (Releases).
3. Поместите скачанный `.jar`-файл в папку `.minecraft/mods`.
4. *(Мод работает только на стороне клиента — установка на сервер не требуется.)*
***

***
