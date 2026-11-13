package textworld.command;

import java.util.List;
import textworld.game.Game;
import textworld.game.GameEvent;

/**
 * Команда игрока как объект (паттерн «Команда»).
 * Умеет выполнить себя и, если нужно, отменить.
 */
public interface Command {

    /**
     * Выполняет команду. Сначала проверяет всё, что может пойти не так, и только потом меняет состояние.
     *
     * @param game игра
     * @return события
     */
    List<GameEvent> execute(Game game);

    /**
     * Отменяет ранее выполненную команду.
     *
     * @param game игра
     */
    void undo(Game game);

    /**
     * Можно ли отменить команду (попадает ли она в историю).
     *
     * @return true, если команду можно отменить
     */
    boolean isUndoable();

    /**
     * Короткое описание команды для журнала.
     *
     * @return текст вроде «идти север»
     */
    String description();
}
