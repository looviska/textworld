package textworld.io;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import textworld.exception.WorldFormatException;
import textworld.game.Trigger;
import textworld.game.World;
import textworld.model.Direction;
import textworld.model.Exit;
import textworld.model.Item;
import textworld.model.ItemTrait;
import textworld.model.Room;

/**
 * Читает описание мира из текстового файла (не из кода!).
 * Формат файла описан в README. При ошибке бросает {@link WorldFormatException} с номером строки.
 */
public final class WorldLoader {

    private record Line(int number, String directive, String body) { }

    private WorldLoader() {
    }

    /**
     * Загружает мир из ресурса внутри программы (classpath).
     *
     * @param resourcePath путь вида «/world.txt»
     * @return готовый мир
     */
    public static World loadResource(String resourcePath) {
        try (InputStream in = WorldLoader.class.getResourceAsStream(resourcePath)) {
            if (in == null) {
                throw new WorldFormatException("Ресурс не найден: " + resourcePath);
            }
            return load(new InputStreamReader(in, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new WorldFormatException("Не удалось прочитать ресурс: " + e.getMessage());
        }
    }

    /**
     * Загружает мир из файла на диске (UTF-8).
     *
     * @param file путь к файлу
     * @return готовый мир
     */
    public static World load(Path file) {
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            return load(reader);
        } catch (IOException e) {
            throw new WorldFormatException("Не удалось прочитать файл: " + e.getMessage());
        }
    }

    /**
     * Загружает мир из произвольного источника текста.
     *
     * @param reader источник
     * @return готовый мир
     */
    public static World load(Reader reader) {
        List<Line> lines = readLines(reader);
        Map<String, Room> rooms = new LinkedHashMap<>();
        Map<String, Item> items = new HashMap<>();
        List<Trigger> triggers = new ArrayList<>();
        String start = null;

        // Проход 1: комнаты
        for (Line l : lines) {
            if (l.directive().equals("room")) {
                String[] f = fields(l, 3);
                if (f[0].isEmpty()) {
                    throw err(l, "пустой идентификатор комнаты");
                }
                if (rooms.containsKey(f[0])) {
                    throw err(l, "комната «" + f[0] + "» уже объявлена");
                }
                rooms.put(f[0], new Room(f[0], f[1], f[2]));
            }
        }

        // Проход 2: предметы
        for (Line l : lines) {
            if (l.directive().equals("item")) {
                String[] f = fields(l, 5);
                if (items.containsKey(f[0])) {
                    throw err(l, "предмет «" + f[0] + "» уже объявлен");
                }
                Item item;
                try {
                    item = new Item(f[0], f[1], f[2], parseTraits(l, f[3]));
                } catch (IllegalArgumentException e) {
                    throw err(l, e.getMessage());
                }
                items.put(f[0], item);
                if (!f[4].equals("-")) {
                    room(l, rooms, f[4]).addItem(item);
                }
            }
        }

        // Проход 3: выходы, старт, триггеры
        for (Line l : lines) {
            switch (l.directive()) {
                case "room", "item" -> { }
                case "start" -> {
                    if (start != null) {
                        throw err(l, "стартовая комната уже задана");
                    }
                    room(l, rooms, l.body());
                    start = l.body();
                }
                case "exit" -> {
                    String[] t = tokens(l, 3);
                    connect(l, room(l, rooms, t[0]), direction(l, t[1]), new Exit(room(l, rooms, t[2])));
                }
                case "passage" -> {
                    String[] t = tokens(l, 3);
                    Room a = room(l, rooms, t[0]);
                    Room b = room(l, rooms, t[2]);
                    Direction d = direction(l, t[1]);
                    connect(l, a, d, new Exit(b));
                    connect(l, b, d.opposite(), new Exit(a));
                }
                case "locked" -> {
                    String[] t = tokens(l, 4);
                    if (!items.containsKey(t[3])) {
                        throw err(l, "ключ «" + t[3] + "» не объявлен директивой item");
                    }
                    connect(l, room(l, rooms, t[0]), direction(l, t[1]),
                            new Exit(room(l, rooms, t[2]), t[3]));
                }
                case "win" -> {
                    String[] f = fields(l, 4);
                    room(l, rooms, f[1]);
                    String required = f[2].equals("-") ? null : f[2];
                    if (required != null && !items.containsKey(required)) {
                        throw err(l, "предмет «" + required + "» не объявлен");
                    }
                    triggers.add(Trigger.winInRoom(f[0], f[1], required, f[3]));
                }
                case "onenter" -> {
                    String[] f = fields(l, 3);
                    room(l, rooms, f[1]);
                    triggers.add(Trigger.messageOnEnter(f[0], f[1], f[2]));
                }
                default -> throw err(l, "неизвестная директива «" + l.directive() + "»");
            }
        }

        if (start == null) {
            throw new WorldFormatException("Не задана стартовая комната (директива start).");
        }
        return new World(rooms, start, triggers);
    }

    private static List<Line> readLines(Reader reader) {
        List<Line> result = new ArrayList<>();
        try (BufferedReader in = new BufferedReader(reader)) {
            String raw;
            int number = 0;
            while ((raw = in.readLine()) != null) {
                number++;
                String text = raw.trim();
                if (text.isEmpty() || text.startsWith("#")) {
                    continue;
                }
                int space = text.indexOf(' ');
                String directive = (space < 0 ? text : text.substring(0, space)).toLowerCase(Locale.ROOT);
                String body = space < 0 ? "" : text.substring(space + 1).trim();
                result.add(new Line(number, directive, body));
            }
        } catch (IOException e) {
            throw new WorldFormatException("Ошибка чтения: " + e.getMessage());
        }
        return result;
    }

    private static String[] fields(Line l, int expected) {
        String[] parts = l.body().split("\\|", -1);
        if (parts.length != expected) {
            throw err(l, "ожидалось полей: " + expected + ", найдено: " + parts.length
                    + " (поля разделяются знаком |)");
        }
        for (int i = 0; i < parts.length; i++) {
            parts[i] = parts[i].trim();
        }
        return parts;
    }

    private static String[] tokens(Line l, int expected) {
        String[] parts = l.body().isEmpty() ? new String[0] : l.body().split("\\s+");
        if (parts.length != expected) {
            throw err(l, "ожидалось слов: " + expected + ", найдено: " + parts.length);
        }
        return parts;
    }

    private static Set<ItemTrait> parseTraits(Line l, String text) {
        Set<ItemTrait> traits = EnumSet.noneOf(ItemTrait.class);
        if (text.equals("-") || text.isBlank()) {
            return traits;
        }
        for (String part : text.split(",")) {
            try {
                traits.add(ItemTrait.valueOf(part.trim().toUpperCase(Locale.ROOT)));
            } catch (IllegalArgumentException e) {
                throw err(l, "неизвестный признак предмета «" + part.trim() + "»");
            }
        }
        return traits;
    }

    private static Room room(Line l, Map<String, Room> rooms, String id) {
        Room room = rooms.get(id);
        if (room == null) {
            throw err(l, "неизвестная комната «" + id + "»");
        }
        return room;
    }

    private static Direction direction(Line l, String text) {
        return Direction.parse(text).orElseThrow(() -> err(l, "неизвестное направление «" + text + "»"));
    }

    private static void connect(Line l, Room from, Direction direction, Exit exit) {
        try {
            from.addExit(direction, exit);
        } catch (IllegalArgumentException e) {
            throw err(l, e.getMessage());
        }
    }

    private static WorldFormatException err(Line l, String message) {
        return new WorldFormatException(l.number(), message);
    }
}
