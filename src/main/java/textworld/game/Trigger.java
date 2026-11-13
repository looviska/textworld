package textworld.game;

import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Триггер: условие и действие. После каждой команды движок проверяет условие;
 * если оно выполнено, срабатывает действие (один раз за игру).
 * Условие и действие — лямбды (функциональные интерфейсы Predicate и Function).
 */
public final class Trigger {
    private final String id;
    private final Predicate<Game> condition;
    private final Function<Game, List<GameEvent>> action;
    private boolean fired;

    /**
     * Создаёт триггер.
     *
     * @param id        идентификатор
     * @param condition условие срабатывания
     * @param action    действие, возвращающее события
     */
    public Trigger(String id, Predicate<Game> condition, Function<Game, List<GameEvent>> action) {
        this.id = id;
        this.condition = condition;
        this.action = action;
    }

    /**
     * Идентификатор триггера.
     *
     * @return id
     */
    public String id() {
        return id;
    }

    /**
     * Срабатывал ли триггер.
     *
     * @return true, если уже сработал
     */
    public boolean hasFired() {
        return fired;
    }

    /** Проверяет условие и при необходимости выполняет действие. Доступен только движку. */
    List<GameEvent> fire(Game game) {
        if (fired || !condition.test(game)) {
            return List.of();
        }
        fired = true;
        return action.apply(game);
    }

    /**
     * Триггер-сообщение: срабатывает, когда игрок оказался в комнате.
     *
     * @param id     идентификатор
     * @param roomId комната
     * @param text   текст сообщения
     * @return новый триггер
     */
    public static Trigger messageOnEnter(String id, String roomId, String text) {
        return new Trigger(id,
                g -> g.player().currentRoom().id().equals(roomId),
                g -> List.of(new GameEvent.Message(text)));
    }

    /**
     * Триггер победы: игрок в нужной комнате и (если задано) с нужным предметом.
     *
     * @param id             идентификатор
     * @param roomId         комната победы
     * @param requiredItemId обязательный предмет или null
     * @param text           финальный текст
     * @return новый триггер
     */
    public static Trigger winInRoom(String id, String roomId, String requiredItemId, String text) {
        return new Trigger(id,
                g -> g.player().currentRoom().id().equals(roomId)
                        && (requiredItemId == null || g.player().has(requiredItemId)),
                g -> {
                    g.markFinished();
                    return List.of(new GameEvent.GameWon(text));
                });
    }
}
