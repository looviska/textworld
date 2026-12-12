package textworld;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import textworld.exception.WorldFormatException;
import textworld.game.World;
import textworld.io.JsonWorldLoader;
import textworld.io.WorldLoader;
import textworld.model.Direction;
import textworld.model.Exit;
import textworld.model.Room;

class JsonWorldLoaderTest {
    private static final String MINI = """
            {
              "start": "a",
              "rooms": [ { "id": "a", "name": "A", "description": "d" }, { "id": "b", "name": "B" } ],
              "items": [ { "id": "key", "name": "Ключ", "traits": ["PORTABLE", "KEY"], "room": "a" } ],
              "exits": [
                { "from": "a", "direction": "NORTH", "to": "b", "twoWay": true },
                { "from": "b", "direction": "EAST",  "to": "a", "key": "key" }
              ],
              "triggers": [
                { "id": "t1",  "type": "onEnter", "room": "b", "text": "hi" },
                { "id": "win", "type": "win", "room": "a", "item": "key", "text": "won" }
              ]
            }
            """;

    private static World load(String json) {
        return JsonWorldLoader.load(new StringReader(json));
    }

    private static WorldFormatException fails(String json) {
        return assertThrows(WorldFormatException.class, () -> load(json));
    }

    /** Заменяет часть валидного документа, чтобы получить документ с одной ошибкой. */
    private static String broken(String from, String to) {
        assertTrue(MINI.contains(from), "в MINI нет фрагмента: " + from);
        return MINI.replace(from, to);
    }

    /** Текстовое описание структуры мира для сравнения двух миров. */
    private static String describe(World w) {
        List<String> lines = new ArrayList<>();
        lines.add("start=" + w.startRoom().id());
        for (Room r : w.rooms()) {
            lines.add(r.id() + "|" + r.name() + "|" + r.description());
            r.items().forEach(i -> lines.add("  item " + i.id() + "|" + i.name() + "|" + i.description()
                    + "|" + i.isPortable() + "|" + i.traits().size()));
            for (var e : r.exits().entrySet()) {
                Exit x = e.getValue();
                lines.add("  exit " + e.getKey() + "->" + x.target().id() + " key=" + x.keyId()
                        + " locked=" + x.isLocked());
            }
        }
        w.triggers().forEach(t -> lines.add("trigger " + t.id()));
        return String.join("\n", lines);
    }

    @Test
    void miniWorldLoadsAllParts() {
        World w = load(MINI);
        assertEquals(2, w.rooms().size());
        assertEquals("a", w.startRoom().id());
        assertEquals(2, w.triggers().size());
        assertTrue(w.room("a").orElseThrow().findItem("key").isPresent());
        assertTrue(w.room("b").orElseThrow().exit(Direction.SOUTH).isPresent());
        assertTrue(w.room("b").orElseThrow().exit(Direction.EAST).orElseThrow().isLocked());
    }

    @Test
    void optionalFieldsGetDefaults() {
        World w = load(MINI);
        assertEquals("", w.room("b").orElseThrow().description());
    }

    @Test
    void bundledJsonWorldEqualsTextWorld() {
        assertEquals(describe(WorldLoader.loadResource("/world.txt")),
                describe(JsonWorldLoader.loadResource("/world.json")));
    }

    @Test
    void invalidJsonSyntaxIsReported() {
        assertTrue(fails("{ \"rooms\": [ ").getMessage().contains("JSON"));
    }

    @Test
    void rootMustBeObject() {
        fails("[]");
        fails("");
    }

    @Test
    void missingRoomsFieldIsReported() {
        assertTrue(fails("{ \"start\": \"a\" }").getMessage().contains("rooms"));
    }

    @Test
    void missingFieldReportsPath() {
        String message = fails(broken("{ \"id\": \"b\", \"name\": \"B\" }", "{ \"id\": \"b\" }")).getMessage();
        assertTrue(message.contains("rooms[1]"));
        assertTrue(message.contains("name"));
    }

    @Test
    void wrongTypeReportsPath() {
        String message = fails(broken("{ \"id\": \"b\", \"name\": \"B\" }", "{ \"id\": 5, \"name\": \"B\" }"))
                .getMessage();
        assertTrue(message.contains("rooms[1].id"));
    }

    @Test
    void exitToUnknownRoomReportsPath() {
        String message = fails(broken("\"to\": \"b\", \"twoWay\"", "\"to\": \"nowhere\", \"twoWay\"")).getMessage();
        assertTrue(message.contains("exits[0].to"));
        assertTrue(message.contains("nowhere"));
    }

    @Test
    void unknownDirectionIsReported() {
        String message = fails(broken("\"direction\": \"NORTH\"", "\"direction\": \"SIDEWAYS\"")).getMessage();
        assertTrue(message.contains("exits[0].direction"));
        assertTrue(message.contains("SIDEWAYS"));
    }

    @Test
    void unknownTraitIsReported() {
        assertTrue(fails(broken("\"KEY\"", "\"FLYING\"")).getMessage().contains("FLYING"));
    }

    @Test
    void lockWithUnknownKeyIsReported() {
        String message = fails(broken("\"key\": \"key\"", "\"key\": \"ghost\"")).getMessage();
        assertTrue(message.contains("exits[1].key"));
    }

    @Test
    void lockOnTwoWayExitIsReported() {
        fails(broken("\"to\": \"b\", \"twoWay\": true", "\"to\": \"b\", \"twoWay\": true, \"key\": \"key\""));
    }

    @Test
    void duplicateRoomIsReported() {
        assertTrue(fails(broken("{ \"id\": \"b\", \"name\": \"B\" }", "{ \"id\": \"a\", \"name\": \"B\" }"))
                .getMessage().contains("уже объявлена"));
    }

    @Test
    void conflictingExitsAreReported() {
        String message = fails(broken("\"direction\": \"EAST\",  \"to\": \"a\"",
                "\"direction\": \"SOUTH\", \"to\": \"a\"")).getMessage();
        assertTrue(message.contains("exits[1]"));
    }

    @Test
    void itemInUnknownRoomIsReported() {
        assertTrue(fails(broken("\"room\": \"a\" } ],\n  \"exits\"", "\"room\": \"zzz\" } ],\n  \"exits\""))
                .getMessage().contains("items[0].room"));
    }

    @Test
    void unknownTriggerTypeIsReported() {
        assertTrue(fails(broken("\"onEnter\"", "\"teleport\"")).getMessage().contains("teleport"));
    }

    @Test
    void winTriggerWithUnknownItemIsReported() {
        assertTrue(fails(broken("\"item\": \"key\"", "\"item\": \"ghost\"")).getMessage()
                .contains("triggers[1].item"));
    }

    @Test
    void startMustBeKnownRoom() {
        assertTrue(fails(broken("\"start\": \"a\"", "\"start\": \"x\"")).getMessage().contains("start"));
    }
}
