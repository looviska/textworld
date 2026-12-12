package textworld.io;

import java.util.List;
import java.util.Objects;
import textworld.game.Game;
import textworld.game.GameSnapshot;

/**
 * Содержимое файла сохранения: версия формата, откуда загружать мир, журнал партии и снимок состояния.
 * Журнал нужен, чтобы восстановить партию вместе с историей для отмены, а снимок: чтобы проверить,
 * что восстановление прошло без потерь.
 *
 * @param version     версия формата сохранения
 * @param worldSource источник мира («resource:/world.json» или путь к файлу)
 * @param journal     журнал партии
 * @param snapshot    снимок состояния на момент сохранения
 */
public record SaveGame(int version, String worldSource, List<String> journal, GameSnapshot snapshot) {
    /** Текущая версия формата сохранения. */
    public static final int CURRENT_VERSION = 1;

    /** Проверяет данные и копирует журнал. */
    public SaveGame {
        Objects.requireNonNull(worldSource, "worldSource");
        Objects.requireNonNull(snapshot, "snapshot");
        journal = List.copyOf(journal);
    }

    /**
     * Создаёт сохранение текущей партии.
     *
     * @param game        партия
     * @param worldSource источник мира, из которого партия была создана
     * @return сохранение
     */
    public static SaveGame of(Game game, String worldSource) {
        return new SaveGame(CURRENT_VERSION, worldSource, game.journal(), game.snapshot());
    }
}
