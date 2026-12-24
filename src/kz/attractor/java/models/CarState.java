package kz.attractor.java.models;

public enum CarState {
    ON_PARKING("на парковке"),
    IN_TRANSIT("в пути");

    private final String title;

    CarState(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }
}

