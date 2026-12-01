package textworld;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.StringReader;
import org.junit.jupiter.api.Test;
import textworld.exception.WorldFormatException;
import textworld.game.World;
import textworld.io.WorldLoader;
import textworld.model.Direction;

class WorldLoaderTest {
    private static WorldFormatException fails(String text) {
        return assertThrows(WorldFormatException.class, () -> WorldLoader.load(new StringReader(text)));
    }

    @Test
    void smallWorldLoadsWithAllParts() {
        World w = TestWorlds.small();
        assertEquals(3, w.rooms().size());
        assertEquals("a", w.startRoom().id());
        assertEquals(2, w.triggers().size());
        assertTrue(w.room("b").orElseThrow().exit(Direction.SOUTH).isPresent());
    }

    @Test
    void lockedExitIsOneWayAndLocked() {
        World w = TestWorlds.small();
        assertTrue(w.room("b").orElseThrow().exit(Direction.EAST).orElseThrow().isLocked());
        assertTrue(!w.room("c").orElseThrow().exit(Direction.WEST).orElseThrow().isLocked());
    }

    @Test
    void bundledWorldFileLoads() {
        World w = WorldLoader.loadResource("/world.txt");
        assertEquals("hall", w.startRoom().id());
        assertEquals(5, w.rooms().size());
    }

    @Test
    void exitToUnknownRoomReportsLineNumber() {
        WorldFormatException e = fails("""
                start a
                room a | A | d
                exit a NORTH nowhere
                """);
        assertEquals(3, e.line());
        assertTrue(e.getMessage().contains("nowhere"));
    }

    @Test
    void missingStartRoomIsReported() {
        assertTrue(fails("room a | A | d").getMessage().contains("start"));
    }

    @Test
    void duplicateRoomIsReported() {
        assertEquals(2, fails("room a | A | d\nroom a | B | d\nstart a").line());
    }

    @Test
    void unknownDirectionIsReported() {
        assertTrue(fails("start a\nroom a | A | d\nroom b | B | d\nexit a SIDEWAYS b").getMessage()
                .contains("SIDEWAYS"));
    }

    @Test
    void unknownTraitIsReported() {
        assertTrue(fails("start a\nroom a | A | d\nitem x | X | d | FLYING | a").getMessage()
                .contains("FLYING"));
    }

    @Test
    void lockedExitWithUnknownKeyIsReported() {
        assertTrue(fails("start a\nroom a | A | d\nroom b | B | d\nlocked a NORTH b ghost_key")
                .getMessage().contains("ghost_key"));
    }

    @Test
    void conflictingExitsAreReported() {
        fails("start a\nroom a | A | d\nroom b | B | d\nroom c | C | d\n"
                + "exit a NORTH b\nexit a NORTH c");
    }

    @Test
    void wrongFieldCountIsReported() {
        assertTrue(fails("start a\nroom a | только два поля").getMessage().contains("полей"));
    }

    @Test
    void unknownDirectiveIsReported() {
        assertTrue(fails("start a\nroom a | A | d\nfly away").getMessage().contains("fly"));
    }
}
