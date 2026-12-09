package model;

import java.util.*;
import java.util.stream.Collectors;

public class Inventory {
    private final List<Item> items = new ArrayList<>();
    private final Set<String> itemIds = new HashSet<>();
    private final Map<String, Integer> typeCounts = new HashMap<>();

    public boolean addItem(Item item){
        Objects.requireNonNull(item, "Item cannot be null");

        if(!itemIds.add(item.getId())) {
            return false;
        }
        items.add(item);
        typeCounts.merge(item.getType(), 1, Integer::sum);
        return true;
    }

    public boolean removeItem(String itemId){
        if (itemId == null || itemId.isBlank()) return false;

        Optional<Item> found = findById(itemId);

        if (found.isEmpty()) return false;

        Item item = found.get();
        items.remove(item);
        itemIds.remove(item.getId());
        typeCounts.computeIfPresent(item.getType(),
                (type, count) -> count <= 1 ? null : count - 1);
        return true;
    }

    public Optional<Item> findById(String itemId) {
        if (itemId == null) return Optional.empty();

        return items.stream()
                .filter(item -> item.getId().equals(itemId))
                .findFirst();
    }

    public List<Item> getItemsSortedByValue() {
        return items.stream()
                .sorted(Comparator.comparingInt(Item::getValue).reversed()
                        .thenComparing(Item::getName))
                .collect(Collectors.toList());
    }

    public List<Item> findItemsByName(String name) {
        if (name == null || name.isBlank()) return List.of();

        String search = name.toLowerCase(Locale.ROOT);
        return items.stream()
                .filter(item -> item.getName().toLowerCase(Locale.ROOT).contains(search))
                .collect(Collectors.toList());
    }

    public List<Item> getItemsByType(String type) {
        if (type == null) return List.of();

        return items.stream()
                .filter(item -> item.getType().equalsIgnoreCase(type))
                .collect(Collectors.toList());
    }

    public List<Item> getItems() {
        return Collections.unmodifiableList(new ArrayList<>(items));
    }

    public Map<String, Integer> getTypeCounts() {
        return Collections.unmodifiableMap(new HashMap<>(typeCounts));
    }

    public int getItemCount() {
        return items.size();
    }

    public int getTotalValue() {
        return items.stream().mapToInt(Item::getValue).sum();
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }
}
