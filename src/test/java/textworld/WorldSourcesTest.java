package textworld;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import textworld.exception.WorldFormatException;
import textworld.io.WorldSources;

class WorldSourcesTest {
    @Test
    void jsonResourceIsLoaded() {
        assertEquals("hall", WorldSources.load("resource:/world.json").startRoom().id());
    }

    @Test
    void textResourceIsLoaded() {
        assertEquals("hall", WorldSources.load("resource:/world.txt").startRoom().id());
    }

    @Test
    void jsonFileIsLoadedByExtension() {
        Path file = TestFiles.tempWith(".json", "{ \"start\": \"a\", \"rooms\": [ { \"id\": \"a\", \"name\": \"A\" } ] }");
        assertEquals("a", WorldSources.load(file.toString()).startRoom().id());
    }

    @Test
    void textFileIsLoadedByExtension() {
        Path file = TestFiles.tempWith(".txt", "start a\nroom a | A | d\n");
        assertEquals("a", WorldSources.load(file.toString()).startRoom().id());
    }

    @Test
    void missingFileIsReported() {
        assertThrows(WorldFormatException.class, () -> WorldSources.load("/no/such/world.json"));
        assertThrows(WorldFormatException.class, () -> WorldSources.load("resource:/no_such.json"));
    }
}
