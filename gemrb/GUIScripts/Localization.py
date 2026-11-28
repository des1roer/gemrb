# SPDX-FileCopyrightText: 2026 Contributors to the GemRB project <https://gemrb.org>
#
# SPDX-License-Identifier: GPL-2.0-or-later

# Localization.py - Russian text for GemRB's own GUI strings, which are not in dialog.tlk

import GemRB

_russian = None

def IsRussianGame ():
	global _russian
	if _russian is None:
		sample = GemRB.GetString (13729) or "" # "Load Game"
		_russian = sum (1 for ch in sample if "\xc0" <= ch <= "\xff") >= 3
	return _russian

def T (text):
	translated = RU.get (text)
	if translated is None or not IsRussianGame ():
		return text
	# BAM fonts index glyphs by the raw TLK byte and the Russian translation draws cyrillic at the
	# CP1251 byte positions, so the text is handed over as those bytes rather than as unicode
	return translated.encode ("cp1251").decode ("latin-1")

RU = {
	"+100 000 gold": "+100 000 золота",
	"GemRB options": "Опции GemRB",
	"Enhancements": "Улучшения",
	"Hidden options": "Скрытые настройки",
	"Back": "Назад",
	"Extra configuration windows and GemRB-only option setting.":
		"Дополнительные окна настроек и параметры, которые есть только в GemRB.",

	"Detailed configuration from gem-%s": "Подробные настройки из gem-%s",
	"Here you can change various settings that may otherwise not be exposed in the options window. It's the same as editing the [color=0xff0000]gem-%s[/color] file directly.\n\nFirst some of the more interesting options are listed, then every other that appears in the file, except for the list of already seen movies. Some may require a restart to truly take effect.":
		"Здесь можно изменить настройки, которых нет в обычном окне параметров. Это то же самое, что править файл [color=0xff0000]gem-%s[/color] вручную.\n\nСначала идут самые полезные параметры, затем все остальные из файла, кроме списка уже просмотренных роликов. Некоторые вступают в силу только после перезапуска.",

	# ini keys: the most interesting ones (inimeta.2da)
	"Maximum Frame Rate": "Скорость игрового времени",
	"Zoom Lock": "Запрет масштабирования",
	"Cheats": "Читы",
	"Suppress Extra Difficulty Damage": "Без доп. урона на сложности",
	"Maximum HP": "Максимум HP на уровне",
	"Heal Party on Rest": "Лечить отряд при отдыхе",
	"Infravision": "Инфразрение",
	"3E Thief Sneak Attack": "Скрытая атака по 3E",
	"Display Movie Subtitles": "Субтитры в роликах",
	"Display Subtitles": "Показывать субтитры",
	"Duplicate Floating Text": "Дублировать текст в журнал",
	"Subtitles": "Реплики героев в журнал",
	"Bored Timeout": "Таймер скуки",
	"Hotkeys On Tooltips": "Клавиши в подсказках",
	"HP Over Head": "HP над головой",
	"EnableRollFeedback": "Подробные броски",
	"Strref On": "Номера строк (отладка)",
	"DefaultCharGenPointsPool": "Очки при создании героя",
	"All other keys are less important:": "Остальные параметры менее важны:",

	# ini keys: everything else gem-icewind2.ini has
	"BitsPerPixel": "Глубина цвета, бит",
	"GUIEnhancements": "Улучшения интерфейса",
	"Debug Mode": "Режим отладки",
	"3D Acceleration": "3D-ускорение",
	"Full Screen": "Полный экран",
	"Volume Music": "Громкость музыки",
	"Gamma Correction": "Гамма-коррекция",
	"Brightness Correction": "Коррекция яркости",
	"Volume Voices": "Громкость голосов",
	"Volume Ambients": "Громкость окружения",
	"Volume SFX": "Громкость эффектов",
	"Volume Movie": "Громкость роликов",
	"Tooltips": "Задержка подсказок",
	"Translucent Shadows": "Полупрозрачные тени",
	"Weather": "Погода",
	"Story Mode": "Сюжетный режим",
	"Sound Processing": "Обработка звука",
	"Nightmare Mode": "Режим кошмара",
	"Mouse Scroll Speed": "Прокрутка мышью",
	"Keyboard Scroll Speed": "Прокрутка клавишами",
	"Health Bar Settings": "Полоски здоровья",
	"Locator Feedback Level": "Отклик указателя",
	"GUI Feedback Level": "Отклик интерфейса",
	"Gore": "Кровь",
	"Footsteps": "Звук шагов",
	"Music Processing": "Обработка музыки",
	"Attack Sounds": "Звуки атак",
	"Old Portrait Health": "Здоровье на портрете",
	"Critical Hit Screen Shake": "Тряска при критах",
	"Always Dither": "Всегда сглаживать",
	"Selection Sounds Frequency": "Частота реплик выбора",
	"Command Sounds Frequency": "Частота реплик приказов",
	"Environmental Audio": "Объемный звук",
	"Difficulty Level": "Уровень сложности",
	"Auto Pause State": "Автопауза",
	"Always Run": "Всегда бегом",
	"Darkvision": "Темное зрение",
	"Effect Text Level": "Текст эффектов",
	"Auto Pause Center": "Центрировать при паузе",

	# descriptions of the interesting ini keys
	"Important: this is not drawing FPS! This setting determines how quickly the game ticks its own clock. The default of 30 means 15 ticks per second. This influences effect application, script action execution, walking and in general speeds up or slows down the gameplay.":
		"Важно: это не частота кадров! Настройка задает, как быстро идут внутренние часы игры. По умолчанию 30, то есть 15 тиков в секунду. От нее зависят эффекты, выполнение скриптов, ходьба - в целом она ускоряет или замедляет игру.",
	"Set to 0 to enable zooming in and out with the mouse wheel. Middle button click resets the zoom level.":
		"Выключите, чтобы приближать и отдалять колесом мыши. Нажатие средней кнопки сбрасывает масштаб.",
	"Toggle the availability of the debug console accessible with ctrl-space and cheat keys.":
		"Включает отладочную консоль (Ctrl+Пробел) и чит-клавиши.",
	"Scale up enemy damage at higher difficulty levels?":
		"Увеличивать урон врагов на высоких уровнях сложности?",
	"Roll HP on level up or use the maximum the dice allow?":
		"Бросать кубики за HP при повышении уровня или сразу брать максимум?",
	"When resting outside, do you want to rest until fully healed? Healing spells will be cast every 8 hours, but this can still make you sleep for hundreds of days. You can fail quests that rely on timers.":
		"Отдыхать на природе до полного исцеления? Лечебные заклинания будут читаться каждые 8 часов, но сон все равно может растянуться на сотни дней. Задания с таймером можно провалить.",
	"Color actors detected by infravision differently?":
		"Выделять цветом существ, замеченных инфразрением?",
	"Use sneak attack damage calculations instead of the backstab multiplier?":
		"Считать урон скрытой атаки вместо множителя удара в спину?",
	"Display subtitles in movies? Same as Display Subtitles.":
		"Показывать субтитры в роликах? То же, что \"Показывать субтитры\".",
	"Same as Display Movie Subtitles.":
		"То же, что \"Субтитры в роликах\".",
	"Duplicate any floating text to the message window?":
		"Дублировать весь всплывающий текст в окно сообщений?",
	"Print character quotes (from their voice set) to the message window? Otherwise only the audio will play. Can also be used to override the two movie subtitle settings if they are disabled.":
		"Выводить реплики персонажей (из их озвучки) в окно сообщений? Иначе будет только звук. Также заменяет обе настройки субтитров роликов, если они выключены.",
	"How often do pcs get bored and comment on it or area specifics.":
		"Как часто герои скучают и комментируют это или местность.",
	"Should button tooltips show their associated hotkey?":
		"Показывать в подсказках кнопок их горячие клавиши?",
	"Always display PC hitpoints over their heads, not just when pressing TAB?":
		"Всегда показывать HP героев над головой, а не только по TAB?",
	"IWD2: the optional detailed feedback on combat and action rolls.":
		"IWD2: подробный вывод бросков в бою и при действиях.",
	"Debug option to prefix every string with its string reference from dialog.tlk.":
		"Отладка: добавлять к каждой строке ее номер из dialog.tlk.",
	"IWD2: the starting points to distribute when creating characters.":
		"IWD2: сколько очков распределять при создании персонажа.",

	# GUI enhancements window
	"GemRB GUI enhancements": "Улучшения интерфейса GemRB",
	"New color for empty containers": "Пустые контейнеры серым",
	"Autoidentify on item transfer": "Опознавать при передаче",
	"Open bag contents directly": "Сразу открывать сумки",
	"Stop scrolling on focus loss": "Не прокручивать без фокуса",
	"Outline learnable scrolls": "Выделять изучаемые свитки",
	"Remember already identified items": "Помнить опознанные вещи",
	"Snap portrait window to top window": "Портреты рядом с окнами",
	"Here you can toggle various little improvements over the originals.":
		"Здесь можно включить небольшие улучшения по сравнению с оригиналом.",
	"Chests, stashes and other containers will be drawn in grey when highlighted instead of the default color. This makes it easy to distinguish those you have already fully looted.":
		"Сундуки, тайники и другие контейнеры при подсветке рисуются серым вместо обычного цвета. Так легко отличить уже полностью обысканные.",
	"When moving items between pcs or containers, plus when opening an item description, try autoidentifying the item first to save a few clicks. It's still based on lore.":
		"При передаче вещей между героями и контейнерами, а также при открытии описания сначала пытаться опознать предмет, чтобы сэкономить пару нажатий. По-прежнему зависит от знаний.",
	"Skip displaying the bag/quiver/ammo belt description window and open their item list immediately instead.":
		"Не показывать описание сумки, колчана или пояса для боеприпасов, а сразу открывать их содержимое.",
	"When the mouse leaves the GemRB window, stop any area scrolling that was triggered near the border.":
		"Когда указатель покидает окно GemRB, останавливать прокрутку карты, начатую у края экрана.",
	"Lightly outline inventory slots with spell scrolls that can still be learned from.":
		"Слегка подсвечивать ячейки со свитками заклинаний, которые еще можно выучить.",
	"Within the same session, remember any items that were identified. This means that if another of its kind is found, it will be autoidentified. And if you already have several copies, only identifying one is needed.":
		"В пределах сеанса запоминать опознанные предметы: найденные позже такие же будут опознаны сразу, а из нескольких одинаковых достаточно опознать один.",
	"When a top window like the inventory or store is opened, move the portrait window next to it for easier switching between party members.":
		"Когда открыто окно вроде инвентаря или магазина, ставить рядом с ним портреты, чтобы удобнее переключаться между героями.",
}
