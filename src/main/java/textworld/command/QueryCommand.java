package textworld.command;

import textworld.game.Game;

/** Команда-запрос: ничего не меняет в мире, поэтому не отменяется и не попадает в историю. */
public abstract class QueryCommand extends AbstractCommand {

    /**
     * @param description описание команды
     */
    protected QueryCommand(String description) {
        super(description);
    }

    @Override
    public final boolean isUndoable() {
        return false;
    }

    @Override
    public final void undo(Game game) {
        throw new UnsupportedOperationException("Команда-запрос не отменяется");
    }
}
