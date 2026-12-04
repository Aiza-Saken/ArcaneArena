package model;

public class Boss extends Enemy {

    public Boss() {
        super("Dark Lord", 200, 0, 25, 10);
    }

    @Override
    public String getType() {
        return "BOSS";
    }
}
