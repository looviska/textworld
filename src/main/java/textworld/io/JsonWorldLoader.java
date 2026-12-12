package textworld.io;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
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
 * Загружает мир из JSON-файла (библиотека Gson) и проверяет ссылочную целостность:
 * выход в несуществующую комнату, ключ без предмета и другие ошибки обнаруживаются при загрузке.
 * Сообщения об ошибках содержат путь к месту в документе, например {@code exits[2].to}.
 * Формат файла описан в README.
 */
public final class JsonWorldLoader {
    private static final JsonFields F = new JsonFields(WorldFormatException::new);

    private JsonWorldLoader() {
    }

    /**
     * Загружает мир из ресурса внутри программы (classpath).
     *
     * @param resourcePath путь вида «/world.json»
     * @return готовый мир
     */
    public static World loadResource(String resourcePath) {
        try (InputStream in = JsonWorldLoader.class.getResourceAsStream(resourcePath)) {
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
            throw new WorldFormatException("Не удалось прочитать файл: " + file);
        }
    }

    /**
     * Загружает мир из произвольного источника JSON-текста.
     *
     * @param reader источник
     * @return готовый мир
     * @throws WorldFormatException при некорректном JSON или нарушении целостности
     */
    public static World load(Reader reader) {
        JsonObject doc = F.object(parse(reader), "корень документа");
        Map<String, Room> rooms = new LinkedHashMap<>();
        Map<String, Item> items = new HashMap<>();
        List<Trigger> triggers = new ArrayList<>();

        JsonArray roomArray = F.array(doc, "rooms", "");
        for (int i = 0; i < roomArray.size(); i++) {
            String path = "rooms[" + i + "]";
            JsonObject r = F.object(roomArray.get(i), path);
            String id = F.string(r, "id", path);
            if (rooms.containsKey(id)) {
                throw err(path + ".id", "комната «" + id + "» уже объявлена");
            }
            String description = F.optionalString(r, "description", path);
            rooms.put(id, new Room(id, F.string(r, "name", path), description == null ? "" : description));
        }

        JsonArray itemArray = F.optionalArray(doc, "items", "");
        for (int i = 0; i < itemArray.size(); i++) {
            String path = "items[" + i + "]";
            JsonObject o = F.object(itemArray.get(i), path);
            String id = F.string(o, "id", path);
            if (items.containsKey(id)) {
                throw err(path + ".id", "предмет «" + id + "» уже объявлен");
            }
            String description = F.optionalString(o, "description", path);
            Item item;
            try {
                item = new Item(id, F.string(o, "name", path), description == null ? "" : description,
                        traits(o, path));
            } catch (IllegalArgumentException e) {
                throw err(path, e.getMessage());
            }
            items.put(id, item);
            String roomId = F.optionalString(o, "room", path);
            if (roomId != null) {
                room(rooms, roomId, path + ".room").addItem(item);
            }
        }

        JsonArray exitArray = F.optionalArray(doc, "exits", "");
        for (int i = 0; i < exitArray.size(); i++) {
            String path = "exits[" + i + "]";
            JsonObject e = F.object(exitArray.get(i), path);
            Room from = room(rooms, F.string(e, "from", path), path + ".from");
            Room to = room(rooms, F.string(e, "to", path), path + ".to");
            String dirText = F.string(e, "direction", path);
            Direction direction = Direction.parse(dirText)
                    .orElseThrow(() -> err(path + ".direction", "неизвестное направление «" + dirText + "»"));
            String key = F.optionalString(e, "key", path);
            boolean twoWay = F.optionalBoolean(e, "twoWay", path, false);
            if (key != null) {
                if (twoWay) {
                    throw err(path, "замок (поле key) возможен только на одностороннем выходе");
                }
                if (!items.containsKey(key)) {
                    throw err(path + ".key", "ключ «" + key + "» не объявлен в items");
                }
            }
            try {
                from.addExit(direction, key == null ? new Exit(to) : new Exit(to, key));
                if (twoWay) {
                    to.addExit(direction.opposite(), new Exit(from));
                }
            } catch (IllegalArgumentException ex) {
                throw err(path, ex.getMessage());
            }
        }

        String start = F.string(doc, "start", "");
        room(rooms, start, "start");

        JsonArray triggerArray = F.optionalArray(doc, "triggers", "");
        for (int i = 0; i < triggerArray.size(); i++) {
            String path = "triggers[" + i + "]";
            JsonObject t = F.object(triggerArray.get(i), path);
            String id = F.string(t, "id", path);
            String type = F.string(t, "type", path);
            String roomId = F.string(t, "room", path);
            room(rooms, roomId, path + ".room");
            String text = F.string(t, "text", path);
            switch (type) {
                case "onEnter" -> triggers.add(Trigger.messageOnEnter(id, roomId, text));
                case "win" -> {
                    String itemId = F.optionalString(t, "item", path);
                    if (itemId != null && !items.containsKey(itemId)) {
                        throw err(path + ".item", "предмет «" + itemId + "» не объявлен в items");
                    }
                    triggers.add(Trigger.winInRoom(id, roomId, itemId, text));
                }
                default -> throw err(path + ".type",
                        "неизвестный тип триггера «" + type + "» (допустимы onEnter и win)");
            }
        }
        return new World(rooms, start, triggers);
    }

    private static JsonElement parse(Reader reader) {
        try {
            return JsonParser.parseReader(reader);
        } catch (JsonParseException e) {
            throw new WorldFormatException("Некорректный JSON: " + e.getMessage());
        }
    }

    private static Set<ItemTrait> traits(JsonObject item, String path) {
        Set<ItemTrait> traits = EnumSet.noneOf(ItemTrait.class);
        List<String> names = F.optionalArray(item, "traits", path).size() == 0
                ? List.of() : F.strings(item, "traits", path);
        for (int i = 0; i < names.size(); i++) {
            try {
                traits.add(ItemTrait.valueOf(names.get(i).trim().toUpperCase(Locale.ROOT)));
            } catch (IllegalArgumentException e) {
                throw err(path + ".traits[" + i + "]", "неизвестный признак предмета «" + names.get(i) + "»");
            }
        }
        return traits;
    }

    private static Room room(Map<String, Room> rooms, String id, String path) {
        Room room = rooms.get(id);
        if (room == null) {
            throw err(path, "неизвестная комната «" + id + "»");
        }
        return room;
    }

    private static WorldFormatException err(String path, String message) {
        return new WorldFormatException(path + ": " + message);
    }
}
