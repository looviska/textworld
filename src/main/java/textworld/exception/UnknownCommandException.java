package textworld.exception;

/** Введённая строка не распознана как команда. */
public class UnknownCommandException extends GameException {
    /**
     * @param message пояснение для игрока
     */
    public UnknownCommandException(String message) {
        super(message);
    }
}
