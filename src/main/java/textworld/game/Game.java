package textworld.game;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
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
    /** Запись об отмене в журнале партии. */
    public static final String UNDO_ENTRY = "отмена";

    private final World world;
    private final Player player;
    private final Deque<Command> history = new ArrayDeque<>();
    private final List<String> journal = new ArrayList<>();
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
            journal.add(command.description());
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
        journal.add(UNDO_ENTRY);
        return List.of(new GameEvent.Undone(command.description()),
                GameEvent.RoomDescribed.of(player.currentRoom()));
    }

    /**
     * Журнал партии: описания всех выполненных команд, менявших мир, и записи об отмене.
     * Повтор журнала в новой игре даёт ту же позицию.
     *
     * @return неизменяемый список записей в порядке выполнения
     */
    public List<String> journal() {
        return Collections.unmodifiableList(journal);
    }

    /**
     * Снимок текущего состояния партии (где игрок, что у него и в комнатах, какие выходы отперты).
     *
     * @return неизменяемый снимок
     */
    public GameSnapshot snapshot() {
        return GameSnapshot.of(this);
    }

    /** Помечает игру оконченной. Доступно только внутри пакета (триггерам). */
    void markFinished() {
        finished = true;
    }
}
