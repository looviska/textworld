package textworld;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import textworld.command.Command;
import textworld.command.CommandParser;
import textworld.command.DropCommand;
import textworld.command.GoCommand;
import textworld.command.InventoryCommand;
import textworld.command.LookCommand;
import textworld.command.TakeCommand;
import textworld.command.UnlockCommand;
import textworld.exception.UnknownCommandException;

class CommandParserTest {
    private final CommandParser parser = new CommandParser();

    @Test
    void goWithVerb() {
        assertInstanceOf(GoCommand.class, parser.parse("идти север"));
        assertInstanceOf(GoCommand.class, parser.parse("go north"));
    }

    @Test
    void bareDirectionMeansGo() {
        assertInstanceOf(GoCommand.class, parser.parse("вниз"));
        assertInstanceOf(GoCommand.class, parser.parse("N"));
    }

    @Test
    void takeKeepsMultiWordItemName() {
        Command c = parser.parse("Взять Ржавый Ключ");
        assertInstanceOf(TakeCommand.class, c);
        assertEquals("взять ржавый ключ", c.description());
    }

    @Test
    void otherVerbsMapToTheirCommands() {
        assertInstanceOf(DropCommand.class, parser.parse("бросить лампа"));
        assertInstanceOf(UnlockCommand.class, parser.parse("открыть вниз"));
        assertInstanceOf(LookCommand.class, parser.parse("осмотреться"));
        assertInstanceOf(InventoryCommand.class, parser.parse("i"));
    }

    @Test
    void queryCommandsAreNotUndoableButChangingOnesAre() {
        assertFalse(parser.parse("осмотреться").isUndoable());
        assertFalse(parser.parse("инвентарь").isUndoable());
        assertTrue(parser.parse("север").isUndoable());
    }

    @Test
    void unknownVerbThrows() {
        assertThrows(UnknownCommandException.class, () -> parser.parse("танцевать"));
    }

    @Test
    void missingArgumentThrows() {
        assertThrows(UnknownCommandException.class, () -> parser.parse("взять"));
        assertThrows(UnknownCommandException.class, () -> parser.parse("идти"));
    }

    @Test
    void badDirectionAndEmptyInputThrow() {
        assertThrows(UnknownCommandException.class, () -> parser.parse("идти налево-направо"));
        assertThrows(UnknownCommandException.class, () -> parser.parse("   "));
        assertThrows(UnknownCommandException.class, () -> parser.parse(null));
    }
}
