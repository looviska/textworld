package textworld.exception;

import textworld.model.Direction;

/** Выход существует, но заперт. */
public class DoorLockedException extends GameException {
    /**
     * @param direction направление запертого выхода
     */
    public DoorLockedException(Direction direction) {
        super("Выход «" + direction.russianName() + "» заперт.");
    }
}
