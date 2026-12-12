package textworld;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Временные файлы для тестов. */
final class TestFiles {
    private TestFiles() {
    }

    /** Создаёт временный файл, который удалится при завершении JVM. */
    static Path temp(String suffix) {
        try {
            Path path = Files.createTempFile("textworld-test-", suffix);
            path.toFile().deleteOnExit();
            return path;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Создаёт временный файл с заданным текстом. */
    static Path tempWith(String suffix, String content) {
        Path path = temp(suffix);
        try {
            Files.writeString(path, content);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return path;
    }
}
