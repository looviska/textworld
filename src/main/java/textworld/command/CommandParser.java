package textworld.command;

import java.util.Locale;
import textworld.exception.UnknownCommandException;
import textworld.model.Direction;

/** Превращает введённую строку в объект команды. */
public final class CommandParser {

    /**
     * Разбирает строку ввода.
     *
     * @param line строка игрока, например «взять ржавый ключ» или «север»
     * @return готовая команда
     * @throws UnknownCommandException если строка не распознана
     */
    public Command parse(String line) {
        if (line == null || line.isBlank()) {
            throw new UnknownCommandException("Пустая команда.");
        }
        String text = line.trim().toLowerCase(Locale.ROOT);
        int space = text.indexOf(' ');
        String verb = space < 0 ? text : text.substring(0, space);
        String arg = space < 0 ? "" : text.substring(space + 1).trim();

        return switch (verb) {
            case "идти", "иди", "go", "walk" -> new GoCommand(direction(arg));
            case "взять", "возьми", "take", "get" -> new TakeCommand(required(verb, arg));
            case "бросить", "брось", "положить", "drop" -> new DropCommand(required(verb, arg));
            case "открыть", "открой", "unlock", "open" -> new UnlockCommand(direction(arg));
            case "осмотреть", "осмотреться", "смотреть", "look", "l" -> new LookCommand();
            case "инвентарь", "inventory", "inv", "i" -> new InventoryCommand();
            default -> Direction.parse(text).<Command>map(GoCommand::new)
                    .orElseThrow(() -> new UnknownCommandException("Неизвестная команда: «" + line.trim() + "»."));
        };
    }

    private static String required(String verb, String arg) {
        if (arg.isEmpty()) {
            throw new UnknownCommandException("После «" + verb + "» нужно указать предмет.");
        }
        return arg;
    }

    private static Direction direction(String arg) {
        if (arg.isEmpty()) {
            throw new UnknownCommandException("Укажите направление.");
        }
        return Direction.parse(arg)
                .orElseThrow(() -> new UnknownCommandException("Неизвестное направление: «" + arg + "»."));
    }
}
