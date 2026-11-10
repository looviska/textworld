package textworld.exception;

/** Предмет с таким названием не найден там, где его ищут. */
public class ItemNotFoundException extends GameException {
    /**
     * @param query что искали (название или идентификатор)
     */
    public ItemNotFoundException(String query) {
        super("Предмет «" + query + "» не найден.");
    }
}
