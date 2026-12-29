package planner5d.api.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ProjectResponse(List<Project> items) {

    public Project project() {
        if (items == null || items.isEmpty()) {
            throw new IllegalStateException("Response contains no project");
        }
        return items.get(0);
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Project(String hash, Data data) {
        public List<String> furnitureIds() {
            return data.items().stream()
                    .flatMap(floor -> floor.items().stream())
                    .filter(Item::isFurniture)
                    .map(Item::id)
                    .toList();
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Data(List<Floor> items) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Floor(String name, List<Item> items) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Item(String className, String id) {
        private static final String FURNITURE = "Ns";

        public boolean isFurniture() {
            return FURNITURE.equals(className);
        }
    }
}
