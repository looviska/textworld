package textworld.command;

import java.util.List;
import textworld.game.Game;
import textworld.game.GameEvent;

/** Показать инвентарь. */
public final class InventoryCommand extends QueryCommand {
    /** Создаёт команду. */
    public InventoryCommand() {
        super("инвентарь");
    }

    @Override
    public List<GameEvent> execute(Game game) {
        return List.of(new GameEvent.InventoryListed(
                game.player().inventory().stream().map(i -> i.name()).toList()));
    }
}
