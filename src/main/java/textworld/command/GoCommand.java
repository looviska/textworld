package textworld.command;

import java.util.List;
import java.util.Objects;
import textworld.exception.DoorLockedException;
import textworld.exception.NoExitException;
import textworld.game.Game;
import textworld.game.GameEvent;
import textworld.model.Direction;
import textworld.model.Exit;
import textworld.model.Player;
import textworld.model.Room;

/** Перейти в соседнюю комнату. */
public final class GoCommand extends AbstractCommand {
    private final Direction direction;
    private Room previousRoom;

    /**
     * @param direction направление движения
     */
    public GoCommand(Direction direction) {
        super("идти " + Objects.requireNonNull(direction, "direction").russianName());
        this.direction = direction;
    }

    @Override
    public List<GameEvent> execute(Game game) {
        Player player = game.player();
        Exit exit = player.currentRoom().exit(direction)
                .orElseThrow(() -> new NoExitException(direction));
        if (exit.isLocked()) {
            throw new DoorLockedException(direction);
        }
        previousRoom = player.currentRoom();
        player.moveTo(exit.target());
        return List.of(new GameEvent.Moved(previousRoom.id(), exit.target().id(), direction),
                GameEvent.RoomDescribed.of(exit.target()));
    }

    @Override
    public void undo(Game game) {
        game.player().moveTo(previousRoom);
    }
}
