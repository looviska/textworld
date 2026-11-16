package textworld.command;

import java.util.List;
import java.util.Objects;
import textworld.exception.InvalidActionException;
import textworld.exception.MissingKeyException;
import textworld.exception.NoExitException;
import textworld.game.Game;
import textworld.game.GameEvent;
import textworld.model.Direction;
import textworld.model.Exit;
import textworld.model.Item;

/** Отпереть выход ключом из инвентаря. */
public final class UnlockCommand extends AbstractCommand {
    private final Direction direction;
    private Exit unlocked;

    /**
     * @param direction направление запертого выхода
     */
    public UnlockCommand(Direction direction) {
        super("открыть " + Objects.requireNonNull(direction, "direction").russianName());
        this.direction = direction;
    }

    @Override
    public List<GameEvent> execute(Game game) {
        Exit exit = game.player().currentRoom().exit(direction)
                .orElseThrow(() -> new NoExitException(direction));
        if (!exit.isLocked()) {
            throw new InvalidActionException("Выход «" + direction.russianName() + "» не заперт.");
        }
        Item key = game.player().findItem(exit.keyId())
                .orElseThrow(() -> new MissingKeyException(direction));
        exit.unlock();
        unlocked = exit;
        return List.of(new GameEvent.ExitUnlocked(direction, key.name()));
    }

    @Override
    public void undo(Game game) {
        unlocked.lock();
    }
}
