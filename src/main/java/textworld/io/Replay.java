package textworld.io;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import textworld.command.CommandParser;
import textworld.exception.GameException;
import textworld.exception.SaveException;
import textworld.game.Game;
import textworld.game.World;

/**
 * Повтор партии по журналу: записанные команды заново выполняются в новой игре.
 * Так как механика детерминирована, получается та же позиция. Журнал можно хранить в текстовом файле
 * (по команде в строке; пустые строки и строки с # игнорируются) и использовать как автотест мира.
 */
public final class Replay {
    private Replay() {
    }

    /**
     * Выполняет журнал в новой игре.
     *
     * @param world   мир (новый, нетронутый)
     * @param journal команды в порядке выполнения; запись «отмена» отменяет последнее действие
     * @return игра в состоянии после повтора журнала
     * @throws SaveException если какая-то запись не выполняется (с номером шага)
     */
    public static Game run(World world, List<String> journal) {
        Game game = new Game(world);
        CommandParser parser = new CommandParser();
        int step = 0;
        for (String line : journal) {
            step++;
            try {
                if (line.equals(Game.UNDO_ENTRY)) {
                    game.undo();
                } else {
                    game.perform(parser.parse(line));
                }
            } catch (GameException e) {
                throw new SaveException("Журнал, шаг " + step + " «" + line + "»: " + e.getMessage());
            }
        }
        return game;
    }

    /**
     * Убирает из строк пустые и закомментированные (#) записи.
     *
     * @param lines строки файла
     * @return записи журнала
     */
    public static List<String> parseTranscript(List<String> lines) {
        List<String> result = new ArrayList<>();
        for (String line : lines) {
            String text = line.trim();
            if (!text.isEmpty() && !text.startsWith("#")) {
                result.add(text);
            }
        }
        return result;
    }

    /**
     * Читает журнал из текстового файла (UTF-8).
     *
     * @param file путь к файлу
     * @return записи журнала
     */
    public static List<String> readTranscript(Path file) {
        try {
            return parseTranscript(Files.readAllLines(file, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new SaveException("Не удалось прочитать журнал: " + file);
        }
    }

    /**
     * Записывает журнал в текстовый файл (UTF-8), по записи в строке.
     *
     * @param journal записи журнала
     * @param file    путь к файлу
     */
    public static void writeTranscript(List<String> journal, Path file) {
        try {
            Files.write(file, journal, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new SaveException("Не удалось записать журнал: " + file);
        }
    }
}
