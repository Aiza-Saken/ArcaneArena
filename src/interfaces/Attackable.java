package interfaces;

public interface Attackable {
    int attack();
    void takeDamage(int rawDamage);
    boolean isAlive();
}
