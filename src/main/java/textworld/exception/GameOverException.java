package textworld.exception;

/** Попытка действовать после окончания игры. */
public class GameOverException extends GameException {
    /** Создаёт исключение со стандартным сообщением. */
    public GameOverException() {
        super("Игра уже окончена.");
    }
}
