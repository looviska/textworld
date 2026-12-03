package textworld.game;

import java.util.List;
import textworld.model.Direction;
import textworld.model.Room;

/**
 * Событие, которое произошло в игре. Механика не печатает текст, а возвращает события;
 * вывод (консоль, GUI, тесты) решает сам, как их показать.
 * Интерфейс запечатан (sealed): допустимы только перечисленные ниже записи (records),
 * поэтому {@code switch} по событию компилятор проверяет на полноту.
 */
public sealed interface GameEvent {

    /**
     * Игрок перешёл в другую комнату.
     *
     * @param fromRoomId откуда
     * @param toRoomId   куда
     * @param direction  в каком направлении
     */
    record Moved(String fromRoomId, String toRoomId, Direction direction) implements GameEvent { }

    /**
     * Описание комнаты.
     *
     * @param roomName    название
     * @param description описание
     * @param itemNames   названия предметов в комнате
     * @param exits       все выходы
     * @param lockedExits запертые выходы
     */
    record RoomDescribed(String roomName, String description, List<String> itemNames,
                         List<Direction> exits, List<Direction> lockedExits) implements GameEvent {
        /** Защитные копии списков. */
        public RoomDescribed {
            itemNames = List.copyOf(itemNames);
            exits = List.copyOf(exits);
            lockedExits = List.copyOf(lockedExits);
        }

        /**
         * Строит описание по комнате.
         *
         * @param room комната
         * @return событие-описание
         */
        public static RoomDescribed of(Room room) {
            List<String> names = room.items().stream().map(i -> i.name()).toList();
            List<Direction> exits = List.copyOf(room.exits().keySet());
            List<Direction> locked = room.exits().entrySet().stream()
                    .filter(e -> e.getValue().isLocked())
                    .map(e -> e.getKey())
                    .toList();
            return new RoomDescribed(room.name(), room.description(), names, exits, locked);
        }
    }

    /**
     * Игрок взял предмет.
     *
     * @param itemName название предмета
     */
    record ItemTaken(String itemName) implements GameEvent { }

    /**
     * Игрок бросил предмет.
     *
     * @param itemName название предмета
     */
    record ItemDropped(String itemName) implements GameEvent { }

    /**
     * Выход отперт ключом.
     *
     * @param direction направление выхода
     * @param keyName   название ключа
     */
    record ExitUnlocked(Direction direction, String keyName) implements GameEvent { }

    /**
     * Список предметов игрока.
     *
     * @param itemNames названия предметов
     */
    record InventoryListed(List<String> itemNames) implements GameEvent {
        /** Защитная копия списка. */
        public InventoryListed {
            itemNames = List.copyOf(itemNames);
        }
    }

    /**
     * Произвольное сообщение (например, от триггера).
     *
     * @param text текст
     */
    record Message(String text) implements GameEvent { }

    /**
     * Действие отменено.
     *
     * @param commandDescription описание отменённой команды
     */
    record Undone(String commandDescription) implements GameEvent { }

    /**
     * Игра выиграна.
     *
     * @param text финальный текст
     */
    record GameWon(String text) implements GameEvent { }
}
