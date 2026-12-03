package textworld.exception;

/** История команд пуста, отменять нечего. */
public class NothingToUndoException extends GameException {
    /** Создаёт исключение со стандартным сообщением. */
    public NothingToUndoException() {
        super("Нечего отменять.");
    }
}
