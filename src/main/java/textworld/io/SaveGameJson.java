package textworld.io;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import textworld.exception.SaveException;
import textworld.game.GameSnapshot;

/** Перевод сохранения в JSON и обратно (Gson, дерево JsonObject). Файлы в кодировке UTF-8. */
public final class SaveGameJson {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final JsonFields F = new JsonFields(SaveException::new);

    private SaveGameJson() {
    }

    /**
     * Преобразует сохранение в читаемый JSON-текст.
     *
     * @param save сохранение
     * @return JSON
     */
    public static String toJson(SaveGame save) {
        JsonObject doc = new JsonObject();
        doc.addProperty("version", save.version());
        doc.addProperty("worldSource", save.worldSource());
        doc.add("journal", strings(save.journal()));

        GameSnapshot s = save.snapshot();
        JsonObject snap = new JsonObject();
        snap.addProperty("currentRoom", s.currentRoom());
        snap.add("inventory", strings(s.inventory()));
        JsonObject roomItems = new JsonObject();
        for (Map.Entry<String, List<String>> e : s.roomItems().entrySet()) {
            roomItems.add(e.getKey(), strings(e.getValue()));
        }
        snap.add("roomItems", roomItems);
        snap.add("unlockedExits", strings(s.unlockedExits()));
        snap.add("firedTriggers", strings(s.firedTriggers()));
        snap.addProperty("finished", s.finished());
        doc.add("snapshot", snap);
        return GSON.toJson(doc);
    }

    /**
     * Читает сохранение из JSON, проверяя структуру документа.
     *
     * @param reader источник JSON-текста
     * @return сохранение
     * @throws SaveException при некорректном JSON, неверной структуре или неподдерживаемой версии
     */
    public static SaveGame fromJson(Reader reader) {
        JsonElement root;
        try {
            root = JsonParser.parseReader(reader);
        } catch (JsonParseException e) {
            throw new SaveException("Некорректный JSON сохранения: " + e.getMessage());
        }
        JsonObject doc = F.object(root, "корень документа");
        int version = F.integer(doc, "version", "");
        if (version != SaveGame.CURRENT_VERSION) {
            throw new SaveException("Неподдерживаемая версия сохранения: " + version);
        }
        String source = F.string(doc, "worldSource", "");
        List<String> journal = F.strings(doc, "journal", "");

        JsonObject snap = F.object(doc.get("snapshot"), "snapshot");
        String current = F.string(snap, "currentRoom", "snapshot");
        List<String> inventory = F.strings(snap, "inventory", "snapshot");
        JsonObject roomItemsObject = F.object(snap.get("roomItems"), "snapshot.roomItems");
        Map<String, List<String>> roomItems = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> e : roomItemsObject.entrySet()) {
            roomItems.put(e.getKey(), F.stringList(e.getValue(), "snapshot.roomItems." + e.getKey()));
        }
        List<String> unlocked = F.strings(snap, "unlockedExits", "snapshot");
        List<String> fired = F.strings(snap, "firedTriggers", "snapshot");
        boolean finished = F.bool(snap, "finished", "snapshot");
        return new SaveGame(version, source, journal,
                new GameSnapshot(current, inventory, roomItems, unlocked, fired, finished));
    }

    /**
     * Записывает сохранение в файл (UTF-8).
     *
     * @param save сохранение
     * @param file путь к файлу
     */
    public static void write(SaveGame save, Path file) {
        try {
            Files.writeString(file, toJson(save), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new SaveException("Не удалось записать файл сохранения: " + file);
        }
    }

    /**
     * Читает сохранение из файла (UTF-8).
     *
     * @param file путь к файлу
     * @return сохранение
     */
    public static SaveGame read(Path file) {
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            return fromJson(reader);
        } catch (IOException e) {
            throw new SaveException("Не удалось прочитать файл сохранения: " + file);
        }
    }

    private static JsonArray strings(List<String> values) {
        JsonArray array = new JsonArray();
        values.forEach(array::add);
        return array;
    }
}
