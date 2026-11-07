package textworld.model;

import java.util.Objects;

/** Выход из комнаты в другую комнату. Может быть заперт и открываться ключом. */
public final class Exit {
    private final Room target;
    private final String keyId;
    private boolean locked;

    /**
     * Создаёт свободный (открытый) выход.
     *
     * @param target комната, куда ведёт выход
     */
    public Exit(Room target) {
        this(target, null);
    }

    /**
     * Создаёт запертый выход (если ключ указан).
     *
     * @param target комната, куда ведёт выход
     * @param keyId  идентификатор предмета-ключа или null, если выход свободен
     */
    public Exit(Room target, String keyId) {
        this.target = Objects.requireNonNull(target, "target");
        this.keyId = keyId;
        this.locked = keyId != null;
    }

    /**
     * Куда ведёт выход.
     *
     * @return целевая комната
     */
    public Room target() {
        return target;
    }

    /**
     * Идентификатор подходящего ключа.
     *
     * @return id ключа или null
     */
    public String keyId() {
        return keyId;
    }

    /**
     * Заперт ли выход.
     *
     * @return true, если заперт
     */
    public boolean isLocked() {
        return locked;
    }

    /** Отпирает выход. */
    public void unlock() {
        locked = false;
    }

    /**
     * Запирает выход обратно (нужно для отмены команды).
     *
     * @throws IllegalStateException если у выхода нет ключа
     */
    public void lock() {
        if (keyId == null) {
            throw new IllegalStateException("У этого выхода нет замка");
        }
        locked = true;
    }
}
