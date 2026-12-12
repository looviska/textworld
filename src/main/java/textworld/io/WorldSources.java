package textworld.io;

import java.nio.file.Path;
import java.util.Locale;
import textworld.game.World;

/**
 * Загружает мир по строке-источнику: «resource:/world.json» (внутри программы) или путь к файлу.
 * Формат выбирается по расширению: .json читает {@link JsonWorldLoader}, остальное (.txt) {@link WorldLoader}.
 */
public final class WorldSources {
    /** Префикс источника-ресурса. */
    public static final String RESOURCE_PREFIX = "resource:";

    private WorldSources() {
    }

    /**
     * Загружает мир.
     *
     * @param source «resource:/путь» или путь к файлу
     * @return готовый мир
     */
    public static World load(String source) {
        boolean json = source.toLowerCase(Locale.ROOT).endsWith(".json");
        if (source.startsWith(RESOURCE_PREFIX)) {
            String resource = source.substring(RESOURCE_PREFIX.length());
            return json ? JsonWorldLoader.loadResource(resource) : WorldLoader.loadResource(resource);
        }
        Path file = Path.of(source);
        return json ? JsonWorldLoader.load(file) : WorldLoader.load(file);
    }
}
