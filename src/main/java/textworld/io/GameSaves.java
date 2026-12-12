package textworld.io;

import java.nio.file.Path;
import textworld.exception.SaveException;
import textworld.game.Game;
import textworld.game.World;

/**
 * Сохранение и загрузка партии. Партия восстанавливается повтором журнала в заново загруженном мире,
 * после чего снимок состояния сравнивается с записанным: если они расходятся, файл повреждён или не подходит к миру.
 */
public final class GameSaves {
    private GameSaves() {
    }

    /**
     * Сохраняет партию в JSON-файл.
     *
     * @param game        партия
     * @param worldSource источник мира, из которого партия создана
     * @param file        путь к файлу сохранения
     */
    public static void save(Game game, String worldSource, Path file) {
        SaveGameJson.write(SaveGame.of(game, worldSource), file);
    }

    /**
     * Загружает партию из файла сохранения.
     *
     * @param file путь к файлу
     * @return восстановленная партия
     */
    public static Game load(Path file) {
        return restore(SaveGameJson.read(file));
    }

    /**
     * Восстанавливает партию из сохранения.
     *
     * @param save сохранение
     * @return партия в том же состоянии, с той же историей для отмены
     * @throws SaveException если состояние после повтора журнала не совпадает со снимком
     */
    public static Game restore(SaveGame save) {
        World world = WorldSources.load(save.worldSource());
        Game game = Replay.run(world, save.journal());
        if (!game.snapshot().equals(save.snapshot())) {
            throw new SaveException(
                    "Сохранение повреждено: состояние после повтора журнала не совпадает с записанным.");
        }
        return game;
    }
}
