# GemRB → Android APK с Icewind Dale 2 внутри — журнал

**Статус (2026-11-28): неиграбельно.** Касания срабатывают через раз; земля видна только с программным
рендерером; IEex-части IWD2EE не работают. Подробности и сборка — `platforms/android/README`.

Задача (2026-11-28): собрать APK GemRB для Android (arm64) и встроить в него папку игры
`C:\games\Icewind Dale 2 (ReBuild)` (GOG 2.1.0.13 + русификатор 2.6 + IWD2EE 3.4.2/IEex, ~1,6 ГБ).

## Решения

- Старый `platforms/android` (ndk-build/ant, Python 2, 2013) не используется — новая сборка:
  зависимости через NDK r28 + CMake 3.30.5/Ninja из `C:/Android/Sdk` (Windows-хост), GemRB с
  `STATIC_LINK` в одну `libmain.so` для SDL2 `SDLActivity`, Gradle только упаковывает.
- Python: официальная сборка CPython 3.14.x для `aarch64-linux-android` с python.org (3.15 не берём —
  C API GemRB может не собраться).
- Stdlib Python (с `.so` модулями) → внутренняя память приложения (filesDir): из `/storage/emulated`
  нельзя загружать `.so` (noexec). Игра и данные GemRB → `getExternalFilesDir()` (удаляется вместе с APK).
- IEex/IWD2EE: 47 Lua-скриптов IEex в `override` GemRB не исполнит — изменения мода, завязанные на IEex,
  работать не будут; базовая игра + русификатор должны.

## Рабочие папки

- `C:\dev\gemrb-android-work\src` — исходники зависимостей, `...\build\<lib>` — сборки, `...\prefix` — sysroot (include/lib).

## Журнал
- 2026-11-28 19:40 — зависимости собраны в `C:\dev\gemrb-android-work\prefix` скриптом `build-deps.sh`
  (SDL2 2.32.10 .so, OpenAL Soft 1.24.3 .so — 1.25 требует C++20 modules/Ninja ≥1.11, в SDK Ninja 1.10;
  ogg 1.3.6, vorbis 1.3.7, libpng 1.6.59, FreeType 2.15.0 — .a; API 28, c++_shared).
  Python 3.14.10 aarch64 с python.org распакован в `src/python-3.14.10-aarch64-linux-android/prefix`.
  Повтор: `bash C:/dev/gemrb-android-work/build-deps.sh [sdl|openal|ogg|vorbis|png|freetype]`.
- 2026-11-28 20:20 — `libmain.so` собрана (`bash C:/dev/gemrb-android-work/build-gemrb.sh [configure]`).
  Правки в репо: `gemrb/CMakeLists.txt` (ANDROID → SHARED `main`), `platforms/android/AndroidLogger.*`,
  `platforms/android/GemRB.cpp` под текущий API логгера. Грабли: `VORBIS_LIBRARY` передавать списком
  vorbisfile;vorbis;ogg (статика); конфигурировать только с `--fresh` (кеш `plugins` дублирует плагины).
  NEEDED: libpython3.14, libSDL2, libopenal, libc++_shared (+ системные).
- 2026-11-28 21:00 — bionic iconv знает только UTF-8/16/32/ASCII (нет ISO-8859-1/CP1251, которые нужны GemRB) →
  GNU libiconv 1.19 собран статически в WSL (`build-iconv-wsl.sh`, NDK r28c linux в `~/gemrb-android` WSL),
  подключён через `-DIconv_IS_BUILT_IN=FALSE -DIconv_INCLUDE_DIR/-DIconv_LIBRARY`. Добавлен
  `gemrb/unhardcoded/shared/russian.ini` (TLKEncoding=CP1251), в GemRB.cfg `Encoding=russian`.
- Gradle-проект: `platforms/android/project` (AGP 8.7.3, Gradle 8.9, Java, SDL Java из исходников SDL2),
  `SetupActivity` распаковывает assets по `bundle.manifest`, `GameActivity` (SDLActivity) задаёт PYTHONHOME.
  Игра подключается свойством `-Pgemrb.gameData=<папка>`.
- 2026-11-28 21:35 — APK собран: `C:\dev\gemrb-android-work\out\IWD2-GemRB-0.9.5-1-arm64-v8a.apk`
  (1 663 395 767 байт, `com.des1roer.gemrb.iwd2`, debug-подпись; 12 607 файлов игры = столько же на диске без exe/dll/manual/…).
  Команда: `cd platforms/android/project && ./gradlew.bat assembleDebug "-Pgemrb.gameData=C:/games/Icewind Dale 2 (ReBuild)"`.
  НЕ проверено на устройстве (POCO Pad не подключён по adb).
- 2026-11-28 19:46 — проверено на POCO Pad: распаковка ~20 с, Python/KEY/TLK грузятся, ролики (Bink) играют,
  главное меню с русскими подписями. Две правки:
  * Ориентация: окно GemRB resizable → SDL уходил в портрет. `SDL_IOS_ORIENTATIONS=LandscapeLeft LandscapeRight`
    в `GameActivity` (env до старта SDL).
  * Подписи пропадали при `Encoding=russian` (CP1251): BAM-шрифты сопоставляют глиф с исходным байтом
    (`chr = cycle+1`), поэтому нужна однобайтовая ISO-8859-1 (по умолчанию) — русификатор кладёт кириллицу на
    позиции байтов CP1251. `russian.ini` удалён, в конфиге кодировку не задаём. GNU libiconv всё равно нужен:
    bionic не умеет даже ISO-8859-1.
  На планшете GemRB.cfg исправлен вручную (`Encoding=default`); APK с исправлениями пересобран, но на планшет
  поверх не ставился (установку прервал пользователь).
- 2026-11-28 20:00 — чит на золото: кнопка «+100 000 золота» в игровом окне настроек IWD2 (GUIOPT win 2,
  под «GemRB options»), `GUIOPTExtra.AddGoldCheatButton` → `GemRB.GameSetPartyGold(100000, 1)` (= Game::AddGold).
  Надпись кириллицей передаётся как байты CP1251 в Latin-1 (BAM-шрифты по байту). Скрипты залиты на планшет
  adb push'ем, APK пересобран; в игре на устройстве кнопку ещё не видели.
- 2026-11-28 20:25 — игра на POCO Pad: отряд создаётся (после фикса MXSPLBON), катсцена Хедрона, автосейв.
  * Вылет при «Готово» в создании отряда: IWD2EE расширил MXSPLBON.2DA до 80, GemRB MaximumAbility=40 →
    assert в GameData::GetBonusSpells. Теперь строки вне диапазона пропускаются с WARNING.
  * Чёрная земля: тайлы TIS (стандартные v1) не рисуются с SDL-рендерером opengles2 на устройстве; с
    `SDL_RENDER_DRIVER=software` земля видна (подтвердил пользователь). `GameActivity` читает
    `SDLRenderDriver=` из GemRB.cfg; новые конфиги пишутся с `software`. Причину в GLES2 не искал.
  * Камера уезжала: edge-scroll по «мыши», которая на тач-экране стоит у края. При TouchInput прокрутка у краёв
    отключена (GameControl), панорамирование — жестом двумя пальцами.
  * Быстрые диалоги: OpenAL `alBufferData` → AL_INVALID_VALUE на озвучке; размер буфера теперь кратен кадру,
    при ошибке логируются Hz/каналы/сэмплы. На устройстве ещё НЕ проверено.
  * Перевод «GemRB options» / «Hidden options»: `GUIScripts/Localization.py` (T(), CP1251→Latin-1 для BAM).
- 2026-11-28 20:32 — вылет `assertion "actionTimer"` в Control::HandleTouchActionTimer: второе касание до
  срабатывания 500-мс таймера долгого нажатия перезаписывало actionTimer, старый таймер оставался. Теперь
  StartActionTimer сначала ClearActionTimer(), обработчик без assert. Курсор на тач-экране скрыт
  (`MouseFeedback=1`, по совету GemRB.cfg.sample). Установлено на планшет 20:32, не проверено.
- 2026-11-28 22:55 — APK с чистой GOG-версией (`C:\games\iwd2`, русская, только DDrawFix):
  `C:\dev\gemrb-android-work\out\IWD2-GOG-GemRB-0.9.5-1-arm64-v8a.apk` (1,49 ГБ), отдельный пакет
  `com.des1roer.gemrb.iwd2gog` / «Icewind Dale 2 GOG (GemRB)», чтобы файлы ReBuild/IWD2EE не смешались.
  Gradle: свойства `gemrb.appId`, `gemrb.appLabel`; исключения без учёта регистра + GOG-мусор.
  Команда: `./gradlew.bat clean assembleDebug "-Pgemrb.gameData=C:/games/iwd2" "-Pgemrb.appId=com.des1roer.gemrb.iwd2gog" "-Pgemrb.appLabel=Icewind Dale 2 GOG (GemRB)"`
  (clean обязателен при смене папки игры: на Windows cd2/CD2 дают Duplicate resources).
  Установлен на POCO Pad, дошёл до главного меню (русский текст). Игровой процесс не проверен.
- 2026-11-28 23:08 — тапы для перемещения не срабатывали: (1) любое дрожание пальца → SDL_FINGERMOTION →
  GameControl::OnTouchGesture сразу ставил isSelectionRect → OnMouseUp делал MakeSelection вместо движения;
  теперь рамка только после сдвига > mouseDragRadius от точки касания. (2) GetTouchFingers брал сырые
  SDL_GetTouchFinger (доли окна), а события касаний SDL уже переводит в логическую область 4:3 → при первом
  движении палец «прыгал» на ширину полосы; теперь SDL_RenderWindowToLogical. Установлено (iwd2gog), не проверено.
- 2026-11-28 23:25 — главная причина «тап не перемещает»: у касания нет наведения, а курсор/актор под
  указателем пересчитываются только при отрисовке (WillDraw→UpdateCursor, OnMouseOver). Быстрый тап
  обрабатывался по старой позиции указателя (часто IE_CURSOR_BLOCKED у края) → OnMouseUp отбрасывал движение.
  GameControl::HoverAtTouch() на касание и отпускание: screenMousePos + OnMouseOver + UpdateCursor.
  ПРОВЕРЕНО на POCO Pad (adb tap, GOG-версия): отряд идёт в точку тапа, кнопка «Продолжить» в диалоге жмётся.
- 2026-11-28 23:35 — ИИ по классу: `GUIScripts/iwd2/Game.py` AssignClassAI() при первом EnterGame кампании
  (флаг GLOBAL GEMRB_CLASS_AI в сейве) ставит встроенные скрипты игры (SCRPDESC.2DA, папка Scripts):
  волш./чародей +cmbtcst, мошенник +thief_s, варвар/боец/монах/паладин +fgtr_a, следопыт +rng_1,
  клерик +clerc_p, друид +druid_a, бард +bardsng; включает GS_PARTYAI. Game.py залит на планшет adb push;
  APK пересобран (не установлен — у пользователя несохранённая игра). На устройстве ещё не проверено.
- 2026-11-28 23:50 — PR в upstream: https://github.com/gemrb/gemrb/pull/2580 (ветка форка `touch-input-fixes`
  от upstream/master): только исправления движка и тач-ввода (MXSPLBON assert, actionTimer, edge-scroll при
  touch, OpenAL frame trim, hover на тап, порог drag, GetTouchFingers → логические координаты). Чит, перевод,
  автоназначение ИИ и Android-проект остаются только в master форка. В описании PR — строка об ИИ-ассистенте
  (шаблон upstream просит), без подписи Claude.
