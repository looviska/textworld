package textworld.io;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * Безопасное чтение полей из дерева JSON (Gson). Любое нарушение формата превращается
 * в исключение, которое создаёт переданная фабрика, и сообщение содержит путь к проблемному месту.
 */
final class JsonFields {
    private final Function<String, ? extends RuntimeException> fail;

    /**
     * @param fail фабрика исключений: принимает текст ошибки, возвращает исключение
     */
    JsonFields(Function<String, ? extends RuntimeException> fail) {
        this.fail = fail;
    }

    JsonObject object(JsonElement element, String path) {
        if (element == null || !element.isJsonObject()) {
            throw fail.apply(path + ": ожидался JSON-объект");
        }
        return element.getAsJsonObject();
    }

    JsonArray array(JsonObject owner, String field, String path) {
        JsonElement e = owner.get(field);
        if (e == null || e.isJsonNull()) {
            throw fail.apply(where(path, field) + ": обязательное поле отсутствует");
        }
        if (!e.isJsonArray()) {
            throw fail.apply(where(path, field) + ": ожидался массив");
        }
        return e.getAsJsonArray();
    }

    JsonArray optionalArray(JsonObject owner, String field, String path) {
        JsonElement e = owner.get(field);
        return e == null || e.isJsonNull() ? new JsonArray() : array(owner, field, path);
    }

    String string(JsonObject owner, String field, String path) {
        String value = optionalString(owner, field, path);
        if (value == null) {
            throw fail.apply(where(path, field) + ": обязательное поле отсутствует");
        }
        if (value.isBlank()) {
            throw fail.apply(where(path, field) + ": значение не может быть пустым");
        }
        return value;
    }

    String optionalString(JsonObject owner, String field, String path) {
        JsonElement e = owner.get(field);
        if (e == null || e.isJsonNull()) {
            return null;
        }
        if (!e.isJsonPrimitive() || !e.getAsJsonPrimitive().isString()) {
            throw fail.apply(where(path, field) + ": ожидалась строка");
        }
        return e.getAsString();
    }

    boolean optionalBoolean(JsonObject owner, String field, String path, boolean defaultValue) {
        JsonElement e = owner.get(field);
        if (e == null || e.isJsonNull()) {
            return defaultValue;
        }
        if (!e.isJsonPrimitive() || !e.getAsJsonPrimitive().isBoolean()) {
            throw fail.apply(where(path, field) + ": ожидалось true или false");
        }
        return e.getAsBoolean();
    }

    boolean bool(JsonObject owner, String field, String path) {
        if (owner.get(field) == null || owner.get(field).isJsonNull()) {
            throw fail.apply(where(path, field) + ": обязательное поле отсутствует");
        }
        return optionalBoolean(owner, field, path, false);
    }

    int integer(JsonObject owner, String field, String path) {
        JsonElement e = owner.get(field);
        if (e == null || e.isJsonNull()) {
            throw fail.apply(where(path, field) + ": обязательное поле отсутствует");
        }
        if (!e.isJsonPrimitive() || !e.getAsJsonPrimitive().isNumber()) {
            throw fail.apply(where(path, field) + ": ожидалось число");
        }
        return e.getAsInt();
    }

    List<String> strings(JsonObject owner, String field, String path) {
        JsonArray array = array(owner, field, path);
        return stringList(array, where(path, field));
    }

    List<String> stringList(JsonElement element, String path) {
        if (element == null || !element.isJsonArray()) {
            throw fail.apply(path + ": ожидался массив строк");
        }
        List<String> result = new ArrayList<>();
        int i = 0;
        for (JsonElement item : element.getAsJsonArray()) {
            if (!item.isJsonPrimitive() || !item.getAsJsonPrimitive().isString()) {
                throw fail.apply(path + "[" + i + "]: ожидалась строка");
            }
            result.add(item.getAsString());
            i++;
        }
        return result;
    }

    static String where(String path, String field) {
        return path.isEmpty() ? field : path + "." + field;
    }
}
