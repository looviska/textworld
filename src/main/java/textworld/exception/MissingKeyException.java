package textworld.exception;

import textworld.model.Direction;

/** У игрока нет ключа от запертого выхода. */
public class MissingKeyException extends GameException {
    /**
     * @param direction направление запертого выхода
     */
    public MissingKeyException(Direction direction) {
        super("У вас нет ключа от выхода «" + direction.russianName() + "».");
    }
}
