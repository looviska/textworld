package textworld.exception;

/** Команда понятна, но в текущей ситуации выполнить её нельзя. */
public class InvalidActionException extends GameException {
    /**
     * @param message пояснение для игрока
     */
    public InvalidActionException(String message) {
        super(message);
    }
}
