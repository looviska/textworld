package textworld.exception;

/** Ошибка при сохранении или загрузке партии, чтении или записи журнала, повторе журнала. */
public class SaveException extends GameException {
    /**
     * Создаёт исключение с сообщением для игрока.
     *
     * @param message описание проблемы
     */
    public SaveException(String message) {
        super(message);
    }
}
