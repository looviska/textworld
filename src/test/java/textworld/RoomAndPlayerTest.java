package textworld;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import textworld.model.Direction;
import textworld.model.Exit;
import textworld.model.Item;
import textworld.model.ItemTrait;
import textworld.model.Player;
import textworld.model.Room;

class RoomAndPlayerTest {
    @Test
    void duplicateExitDirectionIsRejected() {
        Room a = new Room("a", "A", "d");
        Room b = new Room("b", "B", "d");
        a.addExit(Direction.NORTH, new Exit(b));
        assertThrows(IllegalArgumentException.class, () -> a.addExit(Direction.NORTH, new Exit(b)));
    }

    @Test
    void roomItemsListIsReadOnly() {
        Room a = new Room("a", "A", "d");
        assertThrows(UnsupportedOperationException.class, () -> a.items().add(Item.of("x", "X", "d")));
    }

    @Test
    void exitWithKeyStartsLockedAndCanBeRelocked() {
        Exit exit = new Exit(new Room("b", "B", "d"), "key");
        assertTrue(exit.isLocked());
        exit.unlock();
        assertFalse(exit.isLocked());
        exit.lock();
        assertTrue(exit.isLocked());
    }

    @Test
    void exitWithoutKeyCannotBeLocked() {
        Exit exit = new Exit(new Room("b", "B", "d"));
        assertFalse(exit.isLocked());
        assertThrows(IllegalStateException.class, exit::lock);
    }

    @Test
    void playerHasOverloadsByIdAndByTrait() {
        Player p = new Player(new Room("a", "A", "d"));
        p.addItem(Item.of("key", "Ключ", "d", ItemTrait.KEY, ItemTrait.PORTABLE));
        assertTrue(p.has("key"));
        assertTrue(p.has(ItemTrait.KEY));
        assertFalse(p.has("sword"));
        assertFalse(p.has(ItemTrait.TREASURE));
        assertEquals(1, p.inventory().size());
    }
}
