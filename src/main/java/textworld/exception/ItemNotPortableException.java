package textworld.exception;

/** Предмет нельзя взять (нет признака PORTABLE). */
public class ItemNotPortableException extends GameException {
    /**
     * @param itemName название предмета
     */
    public ItemNotPortableException(String itemName) {
        super("«" + itemName + "» не получится унести.");
    }
}
