package textworld.command;

import java.util.List;
import textworld.game.Game;
import textworld.game.GameEvent;

/** Осмотреть текущую комнату. */
public final class LookCommand extends QueryCommand {
    /** Создаёт команду. */
    public LookCommand() {
        super("осмотреться");
    }

    @Override
    public List<GameEvent> execute(Game game) {
        return List.of(GameEvent.RoomDescribed.of(game.player().currentRoom()));
    }
}
