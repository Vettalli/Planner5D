package planner5d.api.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record User(int auth) {
    public boolean isAuthorized() {
        return auth != 0;
    }
}
