package textworld.exception;

/**
 * Базовое исключение игры. Все ошибки правил наследуются от него,
 * поэтому интерфейс может поймать их одним {@code catch}.
 * Это непроверяемое исключение (наследует RuntimeException).
 */
public class GameException extends RuntimeException {
    /**
     * Создаёт исключение с сообщением для игрока.
     *
     * @param message текст ошибки
     */
    public GameException(String message) {
        super(message);
    }
}
