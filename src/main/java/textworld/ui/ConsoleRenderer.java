package textworld.ui;

import java.util.List;
import java.util.stream.Collectors;
import textworld.game.GameEvent;
import textworld.model.Direction;

/**
 * Слой вывода: превращает события игры в текст.
 * Здесь вся «печать»; механика о консоли ничего не знает.
 */
public final class ConsoleRenderer {

    /**
     * Превращает одно событие в текст.
     *
     * @param event событие
     * @return текст для игрока
     */
    public String render(GameEvent event) {
        return switch (event) {
            case GameEvent.Moved m -> "Вы идёте: " + m.direction().russianName() + ".";
            case GameEvent.RoomDescribed r -> describeRoom(r);
            case GameEvent.ItemTaken t -> "Вы взяли: " + t.itemName() + ".";
            case GameEvent.ItemDropped d -> "Вы бросили: " + d.itemName() + ".";
            case GameEvent.ExitUnlocked u ->
                    "Вы отперли выход «" + u.direction().russianName() + "» предметом «" + u.keyName() + "».";
            case GameEvent.InventoryListed i -> i.itemNames().isEmpty()
                    ? "Инвентарь пуст."
                    : "В инвентаре: " + String.join(", ", i.itemNames()) + ".";
            case GameEvent.Message m -> m.text();
            case GameEvent.Undone u -> "Отменено: " + u.commandDescription() + ".";
            case GameEvent.GameWon w -> w.text();
        };
    }

    /**
     * Превращает список событий в список строк.
     *
     * @param events события
     * @return строки для вывода
     */
    public List<String> renderAll(List<GameEvent> events) {
        return events.stream().map(this::render).toList();
    }

    private String describeRoom(GameEvent.RoomDescribed r) {
        StringBuilder sb = new StringBuilder();
        sb.append("== ").append(r.roomName()).append(" ==\n").append(r.description());
        if (!r.itemNames().isEmpty()) {
            sb.append("\nЗдесь лежит: ").append(String.join(", ", r.itemNames())).append('.');
        }
        String exits = r.exits().stream()
                .map(d -> label(d, r.lockedExits()))
                .collect(Collectors.joining(", "));
        sb.append("\nВыходы: ").append(exits.isEmpty() ? "нет" : exits).append('.');
        return sb.toString();
    }

    private static String label(Direction d, List<Direction> locked) {
        return locked.contains(d) ? d.russianName() + " (заперто)" : d.russianName();
    }
}
