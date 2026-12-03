package textworld.command;

import java.util.List;
import textworld.exception.ItemNotFoundException;
import textworld.exception.ItemNotPortableException;
import textworld.game.Game;
import textworld.game.GameEvent;
import textworld.model.Item;
import textworld.model.Room;

/** Взять предмет из комнаты. */
public final class TakeCommand extends AbstractCommand {
    private final String query;
    private Room room;
    private Item taken;

    /**
     * @param query название или идентификатор предмета
     */
    public TakeCommand(String query) {
        super("взять " + query);
        this.query = query;
    }

    @Override
    public List<GameEvent> execute(Game game) {
        Room here = game.player().currentRoom();
        Item item = here.findItem(query).orElseThrow(() -> new ItemNotFoundException(query));
        if (!item.isPortable()) {
            throw new ItemNotPortableException(item.name());
        }
        here.removeItem(item);
        game.player().addItem(item);
        room = here;
        taken = item;
        return List.of(new GameEvent.ItemTaken(item.name()));
    }

    @Override
    public void undo(Game game) {
        game.player().removeItem(taken);
        room.addItem(taken);
    }
}
