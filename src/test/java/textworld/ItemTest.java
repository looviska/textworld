package textworld;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import textworld.model.Item;
import textworld.model.ItemTrait;

class ItemTest {
    @Test
    void recordsWithSameDataAreEqual() {
        assertEquals(Item.of("k", "Ключ", "d", ItemTrait.KEY), Item.of("k", "Ключ", "d", ItemTrait.KEY));
    }

    @Test
    void blankIdIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> Item.of(" ", "Имя", "d"));
    }

    @Test
    void traitsAreDefensivelyCopiedAndImmutable() {
        Set<ItemTrait> mutable = EnumSet.of(ItemTrait.PORTABLE);
        Item item = new Item("a", "A", "d", mutable);
        mutable.add(ItemTrait.KEY);
        assertFalse(item.hasTrait(ItemTrait.KEY));
        assertThrows(UnsupportedOperationException.class, () -> item.traits().add(ItemTrait.KEY));
    }

    @Test
    void portableFollowsTrait() {
        assertTrue(Item.of("a", "A", "d", ItemTrait.PORTABLE).isPortable());
        assertFalse(Item.of("b", "B", "d").isPortable());
    }

    @Test
    void matchesByIdOrNameIgnoringCase() {
        Item item = Item.of("rusty_key", "Ржавый ключ", "d");
        assertTrue(item.matches("RUSTY_KEY"));
        assertTrue(item.matches(" ржавый ключ "));
        assertFalse(item.matches("ключ"));
        assertFalse(item.matches(null));
    }
}
