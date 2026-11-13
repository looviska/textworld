package textworld.game;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import textworld.model.Room;

/** Описание мира: комнаты, стартовая комната и триггеры. */
public final class World {
    private final Map<String, Room> rooms;
    private final String startRoomId;
    private final List<Trigger> triggers;

    /**
     * Создаёт мир.
     *
     * @param rooms       комнаты по идентификаторам
     * @param startRoomId идентификатор стартовой комнаты
     * @param triggers    триггеры
     * @throws IllegalArgumentException если стартовой комнаты нет среди комнат
     */
    public World(Map<String, Room> rooms, String startRoomId, List<Trigger> triggers) {
        if (!rooms.containsKey(startRoomId)) {
            throw new IllegalArgumentException("Стартовая комната не найдена: " + startRoomId);
        }
        this.rooms = Collections.unmodifiableMap(new LinkedHashMap<>(rooms));
        this.startRoomId = startRoomId;
        this.triggers = List.copyOf(triggers);
    }

    /**
     * Ищет комнату по идентификатору.
     *
     * @param id идентификатор
     * @return комната или пустой Optional
     */
    public Optional<Room> room(String id) {
        return Optional.ofNullable(rooms.get(id));
    }

    /**
     * Все комнаты мира.
     *
     * @return коллекция комнат
     */
    public Collection<Room> rooms() {
        return rooms.values();
    }

    /**
     * Стартовая комната.
     *
     * @return комната
     */
    public Room startRoom() {
        return rooms.get(startRoomId);
    }

    /**
     * Триггеры мира.
     *
     * @return неизменяемый список
     */
    public List<Trigger> triggers() {
        return triggers;
    }
}
