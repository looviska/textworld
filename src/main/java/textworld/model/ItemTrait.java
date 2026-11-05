package textworld.model;

/** Признак предмета. Предмет может иметь несколько признаков сразу. */
public enum ItemTrait {
    /** Предмет можно взять в инвентарь. */
    PORTABLE("переносимый"),
    /** Предмет может служить ключом. */
    KEY("ключ"),
    /** Ценный предмет. */
    TREASURE("сокровище");

    private final String label;

    ItemTrait(String label) {
        this.label = label;
    }

    /**
     * Возвращает человекочитаемое название признака.
     *
     * @return русское название
     */
    public String label() {
        return label;
    }
}
