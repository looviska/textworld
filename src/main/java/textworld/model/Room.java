package textworld.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Комната: название, описание, выходы по направлениям и лежащие в ней предметы. */
public final class Room {
    private final String id;
    private final String name;
    private final String description;
    private final Map<Direction, Exit> exits = new EnumMap<>(Direction.class);
    private final List<Item> items = new ArrayList<>();

    /**
     * Создаёт комнату без выходов и предметов.
     *
     * @param id          уникальный идентификатор
     * @param name        название
     * @param description описание
     */
    public Room(String id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }

    /**
     * Идентификатор комнаты.
     *
     * @return id
     */
    public String id() {
        return id;
    }

    /**
     * Название комнаты.
     *
     * @return название
     */
    public String name() {
        return name;
    }

    /**
     * Описание комнаты.
     *
     * @return описание
     */
    public String description() {
        return description;
    }

    /**
     * Добавляет выход.
     *
     * @param direction направление
     * @param exit      выход
     * @throws IllegalArgumentException если в этом направлении выход уже есть
     */
    public void addExit(Direction direction, Exit exit) {
        if (exits.containsKey(direction)) {
            throw new IllegalArgumentException(
                    "В комнате «" + id + "» уже есть выход «" + direction.russianName() + "»");
        }
        exits.put(direction, exit);
    }

    /**
     * Ищет выход по направлению.
     *
     * @param direction направление
     * @return выход или пустой Optional
     */
    public Optional<Exit> exit(Direction direction) {
        return Optional.ofNullable(exits.get(direction));
    }

    /**
     * Все выходы (только для чтения).
     *
     * @return неизменяемое отображение «направление → выход»
     */
    public Map<Direction, Exit> exits() {
        return Collections.unmodifiableMap(exits);
    }

    /**
     * Предметы в комнате (только для чтения).
     *
     * @return неизменяемый список
     */
    public List<Item> items() {
        return Collections.unmodifiableList(items);
    }

    /**
     * Кладёт предмет в комнату.
     *
     * @param item предмет
     */
    public void addItem(Item item) {
        items.add(item);
    }

    /**
     * Убирает предмет из комнаты.
     *
     * @param item предмет
     * @return true, если предмет был в комнате
     */
    public boolean removeItem(Item item) {
        return items.remove(item);
    }

    /**
     * Ищет предмет в комнате по названию или идентификатору.
     *
     * @param query запрос игрока
     * @return найденный предмет или пустой Optional
     */
    public Optional<Item> findItem(String query) {
        return items.stream().filter(i -> i.matches(query)).findFirst();
    }

    @Override
    public String toString() {
        return "Room[" + id + "]";
    }
}
