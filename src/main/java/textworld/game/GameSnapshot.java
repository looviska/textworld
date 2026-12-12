package textworld.game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import textworld.model.Direction;
import textworld.model.Exit;
import textworld.model.Item;
import textworld.model.Room;

/**
 * Снимок состояния партии. Неизменяемая запись, в которой хранятся только идентификаторы:
 * по ним состояние можно записать в JSON и сравнить с восстановленным.
 *
 * @param currentRoom   идентификатор текущей комнаты игрока
 * @param inventory     идентификаторы предметов в инвентаре (в порядке получения)
 * @param roomItems     предметы по комнатам: идентификатор комнаты → идентификаторы предметов
 * @param unlockedExits отпертые выходы в виде «комната:НАПРАВЛЕНИЕ»
 * @param firedTriggers идентификаторы сработавших триггеров
 * @param finished      закончена ли игра
 */
public record GameSnapshot(String currentRoom, List<String> inventory, Map<String, List<String>> roomItems,
                           List<String> unlockedExits, List<String> firedTriggers, boolean finished) {

    /** Проверяет данные и делает защитные копии всех коллекций. */
    public GameSnapshot {
        Objects.requireNonNull(currentRoom, "currentRoom");
        inventory = List.copyOf(inventory);
        Map<String, List<String>> copy = new LinkedHashMap<>();
        roomItems.forEach((room, ids) -> copy.put(room, List.copyOf(ids)));
        roomItems = Collections.unmodifiableMap(copy);
        unlockedExits = List.copyOf(unlockedExits);
        firedTriggers = List.copyOf(firedTriggers);
    }

    /** Собирает снимок из текущего состояния игры. Доступно только движку. */
    static GameSnapshot of(Game game) {
        Map<String, List<String>> roomItems = new LinkedHashMap<>();
        List<String> unlocked = new ArrayList<>();
        for (Room room : game.world().rooms()) {
            roomItems.put(room.id(), room.items().stream().map(Item::id).toList());
            for (Map.Entry<Direction, Exit> entry : room.exits().entrySet()) {
                Exit exit = entry.getValue();
                if (exit.keyId() != null && !exit.isLocked()) {
                    unlocked.add(room.id() + ":" + entry.getKey().name());
                }
            }
        }
        List<String> fired = game.world().triggers().stream()
                .filter(Trigger::hasFired)
                .map(Trigger::id)
                .toList();
        List<String> inventory = game.player().inventory().stream().map(Item::id).toList();
        return new GameSnapshot(game.player().currentRoom().id(), inventory, roomItems,
                unlocked, fired, game.isFinished());
    }
}
