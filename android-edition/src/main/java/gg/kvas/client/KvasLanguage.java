package gg.kvas.client;

import java.util.Map;

/** Client-side interface language. English is the default; choice is stored in KVAS config. */
public final class KvasLanguage {
    private static boolean russian = false;
    private static final Map<String, String> RU = Map.ofEntries(
        Map.entry("ANDROID EDITION", "ANDROID EDITION"),
        Map.entry("PROFILE", "ПРОФИЛЬ"),
        Map.entry("MODULES", "МОДУЛИ"),
        Map.entry("Implementation pending", "Функция ещё не реализована"),
        Map.entry("WHITE WIREFRAME  /  KVAS CLIENT", "БЕЛЫЙ WIREFRAME  /  KVAS CLIENT"),
        Map.entry("Combat", "Бой"),
        Map.entry("Movement", "Передвижение"),
        Map.entry("Player", "Игрок"),
        Map.entry("Visuals", "Визуальное"),
        Map.entry("Render", "Графика"),
        Map.entry("World", "Мир"),
        Map.entry("Mining", "Шахта"),
        Map.entry("Automation", "Автоматизация"),
        Map.entry("Inventory", "Инвентарь"),
        Map.entry("HUD", "Интерфейс"),
        Map.entry("Network", "Сеть"),
        Map.entry("Chat", "Чат"),
        Map.entry("Misc", "Разное"),
        Map.entry("Customize", "Настройки"),
        Map.entry("KVAS", "KVAS"),
        Map.entry("KillAura", "Аура атаки"),
        Map.entry("Player ESP", "Подсветка игроков"),
        Map.entry("Fullbright", "Полная яркость"),
        Map.entry("Coordinates", "Координаты"),
        Map.entry("Auto Sprint", "Авто-бег"),
        Map.entry("Attacks nearby player targets", "Атакует ближайшие цели"),
        Map.entry("Highlights other players", "Подсвечивает других игроков"),
        Map.entry("Raises client world brightness", "Повышает яркость мира"),
        Map.entry("Displays XYZ coordinates", "Показывает координаты XYZ"),
        Map.entry("Keeps sprint enabled while moving", "Включает бег при движении")
    );

    private KvasLanguage() {}
    public static boolean isRussian() { return russian; }
    public static void toggle() { russian = !russian; }
    public static void setLanguage(String language) { russian = "ru".equalsIgnoreCase(language); }
    public static String tr(String value) { return russian ? RU.getOrDefault(value, value) : value; }
    public static String category(String value) { return tr(value); }
    public static String moduleName(String value) { return tr(value); }
    public static String moduleDescription(String name, String fallback) { return tr(fallback); }
}
