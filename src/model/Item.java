package model;

import exception.InvalidActionException;

import java.util.Objects;

public abstract class Item {
    private final String id;
    private final String name;
    private final String description;
    private final int value;

    protected Item(String id, String name, String description, int value){
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Item id cannot be empty.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Item name cannot be empty.");
        }
        if (value < 0) {
            throw new IllegalArgumentException("Item value cannot be negative.");
        }

        this.id = id;
        this.name = name;
        this.description = description == null ? "" : description;
        this.value = value;
    }

    public abstract String getType();

    public abstract void use(Hero hero) throws InvalidActionException;

    public abstract boolean isConsumable();

    public abstract String toSaveLine();

    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public int getValue() { return value; }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (!(object instanceof Item)) return false;
        Item item = (Item) object;
        return id.equals(item.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return getType() + ": " + name + " (value: " + value + ")";
    }
}

