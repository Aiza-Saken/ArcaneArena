package model;

public class Boss extends Enemy {

    public Boss() {
        super("Dark Lord", 200, 25, 10);
    }

    @Override
    public String getType() {
        return "BOSS";
    }
}
