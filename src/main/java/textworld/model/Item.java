package textworld.model;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

/**
 * Предмет. Неизменяемая запись (record): после создания поля не меняются.
 *
 * @param id          уникальный идентификатор (используется в файле мира)
 * @param name        название, которое видит игрок
 * @param description описание
 * @param traits      признаки предмета
 */
public record Item(String id, String name, String description, Set<ItemTrait> traits) {

    /** Компактный конструктор: проверяет данные и делает защитную копию признаков. */
    public Item {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(description, "description");
        Objects.requireNonNull(traits, "traits");
        if (id.isBlank() || name.isBlank()) {
            throw new IllegalArgumentException("id и название предмета не могут быть пустыми");
        }
        traits = Set.copyOf(traits);
    }

    /**
     * Статическая фабрика: создаёт предмет с признаками, перечисленными через запятую.
     *
     * @param id          идентификатор
     * @param name        название
     * @param description описание
     * @param traits      признаки (можно не указывать)
     * @return новый предмет
     */
    public static Item of(String id, String name, String description, ItemTrait... traits) {
        Set<ItemTrait> set = traits.length == 0 ? Set.of() : EnumSet.copyOf(Arrays.asList(traits));
        return new Item(id, name, description, set);
    }

    /**
     * Проверяет наличие признака.
     *
     * @param trait признак
     * @return true, если признак есть
     */
    public boolean hasTrait(ItemTrait trait) {
        return traits.contains(trait);
    }

    /**
     * Можно ли взять предмет.
     *
     * @return true, если есть признак PORTABLE
     */
    public boolean isPortable() {
        return hasTrait(ItemTrait.PORTABLE);
    }

    /**
     * Подходит ли предмет под запрос игрока (по идентификатору или названию, без учёта регистра).
     *
     * @param query что ввёл игрок
     * @return true, если запрос совпал
     */
    public boolean matches(String query) {
        if (query == null) {
            return false;
        }
        String q = query.trim();
        return id.equalsIgnoreCase(q) || name.equalsIgnoreCase(q);
    }
}
