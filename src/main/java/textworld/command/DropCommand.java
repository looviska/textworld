package textworld.command;

import java.util.List;
import textworld.exception.ItemNotFoundException;
import textworld.game.Game;
import textworld.game.GameEvent;
import textworld.model.Item;
import textworld.model.Room;

/** Бросить предмет из инвентаря в текущей комнате. */
public final class DropCommand extends AbstractCommand {
    private final String query;
    private Room room;
    private Item dropped;

    /**
     * @param query название или идентификатор предмета
     */
    public DropCommand(String query) {
        super("бросить " + query);
        this.query = query;
    }

    @Override
    public List<GameEvent> execute(Game game) {
        Item item = game.player().findItem(query).orElseThrow(() -> new ItemNotFoundException(query));
        game.player().removeItem(item);
        room = game.player().currentRoom();
        room.addItem(item);
        dropped = item;
        return List.of(new GameEvent.ItemDropped(item.name()));
    }

    @Override
    public void undo(Game game) {
        room.removeItem(dropped);
        game.player().addItem(dropped);
    }
}
