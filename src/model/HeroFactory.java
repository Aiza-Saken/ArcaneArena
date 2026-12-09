package model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Factory pattern: creates a hero by its class name.
 * Used by the menu (new game) and by GameRepository (loading a save).
 */
public final class HeroFactory {

    private static final Map<String, Function<String, Hero>> CREATORS = new LinkedHashMap<>();

    static {
        CREATORS.put("Warrior", Warrior::new);
        CREATORS.put("Mage", Mage::new);
        CREATORS.put("Archer", Archer::new);
    }

    private HeroFactory() {
        // utility class, no objects
    }

    public static Hero create(String heroClass, String name) {
        Function<String, Hero> creator = CREATORS.get(heroClass);
        if (creator == null) {
            throw new IllegalArgumentException("Unknown hero class: " + heroClass);
        }
        return creator.apply(name);
    }

    public static List<String> getAvailableClasses() {
        return new ArrayList<>(CREATORS.keySet());
    }
}
