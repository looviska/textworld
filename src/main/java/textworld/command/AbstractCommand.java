package textworld.command;

/** Общая часть всех команд: хранит описание и по умолчанию считает команду отменяемой. */
public abstract class AbstractCommand implements Command {
    private final String description;

    /**
     * Запоминает описание команды.
     *
     * @param description описание
     */
    protected AbstractCommand(String description) {
        this.description = description;
    }

    @Override
    public String description() {
        return description;
    }

    @Override
    public boolean isUndoable() {
        return true;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "[" + description + "]";
    }
}
