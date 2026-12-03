package textworld.game;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import textworld.command.Command;
import textworld.exception.GameOverException;
import textworld.exception.NothingToUndoException;
import textworld.model.Player;

/**
 * Движок игры. Выполняет команды, хранит историю для отмены и запускает триггеры.
 * Ничего не печатает: результат каждого действия — список событий.
 */
public final class Game {
    private final World world;
    private final Player player;
    private final Deque<Command> history = new ArrayDeque<>();
    private boolean finished;

    /**
     * Начинает игру в заданном мире.
     *
     * @param world мир
     */
    public Game(World world) {
        this.world = Objects.requireNonNull(world, "world");
        this.player = new Player(world.startRoom());
    }

    /**
     * Мир игры.
     *
     * @return мир
     */
    public World world() {
        return world;
    }

    /**
     * Игрок.
     *
     * @return игрок
     */
    public Player player() {
        return player;
    }

    /**
     * Закончена ли игра.
     *
     * @return true, если игра окончена
     */
    public boolean isFinished() {
        return finished;
    }

    /**
     * Сколько команд можно отменить.
     *
     * @return размер истории
     */
    public int historySize() {
        return history.size();
    }

    /**
     * Выполняет команду. Если команда меняет мир, она попадает в историю.
     * При ошибке команда бросает исключение, а состояние остаётся прежним.
     *
     * @param command команда
     * @return события, произошедшие при выполнении (включая сработавшие триггеры)
     * @throws GameOverException если игра уже окончена
     */
    public List<GameEvent> perform(Command command) {
        Objects.requireNonNull(command, "command");
        if (finished) {
            throw new GameOverException();
        }
        List<GameEvent> events = new ArrayList<>(command.execute(this));
        if (command.isUndoable()) {
            history.push(command);
        }
        for (Trigger trigger : world.triggers()) {
            events.addAll(trigger.fire(this));
        }
        return List.copyOf(events);
    }

    /**
     * Отменяет последнюю изменившую мир команду.
     *
     * @return события отмены
     * @throws NothingToUndoException если история пуста
     * @throws GameOverException      если игра уже окончена
     */
    public List<GameEvent> undo() {
        if (finished) {
            throw new GameOverException();
        }
        if (history.isEmpty()) {
            throw new NothingToUndoException();
        }
        Command command = history.pop();
        command.undo(this);
        return List.of(new GameEvent.Undone(command.description()),
                GameEvent.RoomDescribed.of(player.currentRoom()));
    }

    /** Помечает игру оконченной. Доступно только внутри пакета (триггерам). */
    void markFinished() {
        finished = true;
    }
}
