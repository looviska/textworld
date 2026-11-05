package textworld.model;

import java.util.Locale;
import java.util.Optional;

/**
 * Направление выхода из комнаты.
 * Это перечисление (enum) с полями, конструктором и методами:
 * у каждого направления есть русское название и короткие псевдонимы.
 */
public enum Direction {
    NORTH("север", "n", "с"),
    SOUTH("юг", "s", "ю"),
    EAST("восток", "e", "в"),
    WEST("запад", "w", "з"),
    UP("вверх", "u"),
    DOWN("вниз", "d");

    private final String russianName;
    private final String[] aliases;

    Direction(String russianName, String... aliases) {
        this.russianName = russianName;
        this.aliases = aliases;
    }

    /**
     * Возвращает русское название направления.
     *
     * @return например, «север»
     */
    public String russianName() {
        return russianName;
    }

    /**
     * Возвращает противоположное направление (север ↔ юг и т. д.).
     *
     * @return противоположное направление
     */
    public Direction opposite() {
        return switch (this) {
            case NORTH -> SOUTH;
            case SOUTH -> NORTH;
            case EAST -> WEST;
            case WEST -> EAST;
            case UP -> DOWN;
            case DOWN -> UP;
        };
    }

    /**
     * Разбирает текст в направление. Понимает английские имена (north),
     * русские (север) и короткие псевдонимы (n, с).
     *
     * @param text введённый текст
     * @return направление или пустой Optional, если текст не распознан
     */
    public static Optional<Direction> parse(String text) {
        if (text == null) {
            return Optional.empty();
        }
        String t = text.trim().toLowerCase(Locale.ROOT);
        for (Direction d : values()) {
            if (d.name().toLowerCase(Locale.ROOT).equals(t) || d.russianName.equals(t)) {
                return Optional.of(d);
            }
            for (String alias : d.aliases) {
                if (alias.equals(t)) {
                    return Optional.of(d);
                }
            }
        }
        return Optional.empty();
    }
}
