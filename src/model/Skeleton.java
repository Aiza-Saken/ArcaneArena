package model;

public class Skeleton extends Enemy {

    public Skeleton() {
        super("Skeleton", 80, 0, 15, 5);
    }

    @Override
    public String getType() {
        return "SKELETON";
    }
}
