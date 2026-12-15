# KVAS Android Edition 0.0.4

Клиентский Fabric-мод для Minecraft Java Edition 1.21.4 (Java 21), рассчитанный в том числе на запуск через Android-лаунчеры с поддержкой Fabric.

## Автоматическая сборка

Сборка запускается GitHub Actions при изменениях в папке `android-edition` или вручную через Actions → KVAS Android Edition Build → Run workflow.

После завершения откройте запуск workflow и скачайте артефакт `KVAS-Android-Edition-0.0.4`. Внутри будет JAR из `build/libs`.

## Управление

- ПК: Right Shift.
- Android без физической клавиатуры: откройте чат и выполните `/kvas`.

## Реализовано

- ClickGUI с 15 категориями.
- KillAura, Player ESP, Fullbright, Coordinates HUD, Auto Sprint.
- Локальное сохранение состояний реализованных модулей.

## Ограничения

Большинство пунктов каталога пока имеют статус SOON и не выполняют игровые действия. Совместимость и работу мода необходимо подтвердить успешной сборкой и тестом в Minecraft 1.21.4 через Zalith Launcher. Боевые модули могут нарушать правила многопользовательских серверов.
