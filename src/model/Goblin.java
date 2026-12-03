package model;

public class Goblin extends Enemy {

    public Goblin() {
        super("Goblin", 60, 12, 3);
    }

    @Override
    public String getType() {
        return "GOBLIN";
    }
}
