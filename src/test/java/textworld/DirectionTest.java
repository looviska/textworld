package textworld;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import textworld.model.Direction;

class DirectionTest {
    @Test
    void parsesEnglishRussianAndShortNames() {
        assertEquals(Direction.NORTH, Direction.parse("north").orElseThrow());
        assertEquals(Direction.NORTH, Direction.parse("север").orElseThrow());
        assertEquals(Direction.NORTH, Direction.parse("n").orElseThrow());
        assertEquals(Direction.DOWN, Direction.parse("вниз").orElseThrow());
    }

    @Test
    void parseIgnoresCaseAndSpaces() {
        assertEquals(Direction.EAST, Direction.parse("  ВОСТОК ").orElseThrow());
    }

    @Test
    void parseReturnsEmptyForGarbageAndNull() {
        assertTrue(Direction.parse("куда-нибудь").isEmpty());
        assertTrue(Direction.parse(null).isEmpty());
    }

    @Test
    void oppositeIsSymmetricForEveryDirection() {
        for (Direction d : Direction.values()) {
            assertEquals(d, d.opposite().opposite());
        }
    }

    @Test
    void oppositePairs() {
        assertEquals(Direction.SOUTH, Direction.NORTH.opposite());
        assertEquals(Direction.UP, Direction.DOWN.opposite());
    }
}
