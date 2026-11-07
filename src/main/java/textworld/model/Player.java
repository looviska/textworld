package textworld.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/** Игрок: текущая комната и инвентарь. */
public final class Player {
    private Room currentRoom;
    private final List<Item> inventory = new ArrayList<>();

    /**
     * Создаёт игрока в стартовой комнате.
     *
     * @param start стартовая комната
     */
    public Player(Room start) {
        this.currentRoom = start;
    }

    /**
     * Текущая комната.
     *
     * @return комната, где стоит игрок
     */
    public Room currentRoom() {
        return currentRoom;
    }

    /**
     * Перемещает игрока в комнату.
     *
     * @param room новая комната
     */
    public void moveTo(Room room) {
        this.currentRoom = room;
    }

    /**
     * Инвентарь (только для чтения).
     *
     * @return неизменяемый список предметов
     */
    public List<Item> inventory() {
        return Collections.unmodifiableList(inventory);
    }

    /**
     * Кладёт предмет в инвентарь.
     *
     * @param item предмет
     */
    public void addItem(Item item) {
        inventory.add(item);
    }

    /**
     * Убирает предмет из инвентаря.
     *
     * @param item предмет
     * @return true, если предмет был в инвентаре
     */
    public boolean removeItem(Item item) {
        return inventory.remove(item);
    }

    /**
     * Ищет предмет в инвентаре по названию или идентификатору.
     *
     * @param query запрос
     * @return предмет или пустой Optional
     */
    public Optional<Item> findItem(String query) {
        return inventory.stream().filter(i -> i.matches(query)).findFirst();
    }

    /**
     * Перегрузка 1: есть ли в инвентаре предмет с таким идентификатором.
     *
     * @param itemId идентификатор предмета
     * @return true, если есть
     */
    public boolean has(String itemId) {
        return inventory.stream().anyMatch(i -> i.id().equalsIgnoreCase(itemId));
    }

    /**
     * Перегрузка 2: есть ли в инвентаре хотя бы один предмет с таким признаком.
     *
     * @param trait признак
     * @return true, если есть
     */
    public boolean has(ItemTrait trait) {
        return inventory.stream().anyMatch(i -> i.hasTrait(trait));
    }
}
