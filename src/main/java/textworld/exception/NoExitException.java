package textworld.exception;

import textworld.model.Direction;

/** В выбранном направлении нет выхода. */
public class NoExitException extends GameException {
    /**
     * @param direction направление, в котором выхода нет
     */
    public NoExitException(Direction direction) {
        super("Туда нельзя пройти: нет выхода «" + direction.russianName() + "».");
    }
}
