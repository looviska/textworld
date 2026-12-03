package textworld.exception;

/** Ошибка в файле описания мира; по возможности содержит номер строки. */
public class WorldFormatException extends GameException {
    private final int line;

    /**
     * Ошибка без привязки к строке.
     *
     * @param message описание проблемы
     */
    public WorldFormatException(String message) {
        super(message);
        this.line = -1;
    }

    /**
     * Ошибка в конкретной строке файла.
     *
     * @param line    номер строки (с единицы)
     * @param message описание проблемы
     */
    public WorldFormatException(int line, String message) {
        super("Строка " + line + ": " + message);
        this.line = line;
    }

    /**
     * Возвращает номер строки с ошибкой.
     *
     * @return номер строки или -1, если ошибка не привязана к строке
     */
    public int line() {
        return line;
    }
}
