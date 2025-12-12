package model;

public class Level {
    private final long id;
    private final String code;
    private final String name;

    public Level(long id, String code, String name) {
        this.id = id;
        this.code = code;
        this.name = name;
    }
    public long getId() { return id; }
    public String getCode() { return code; }
    public String getName() { return name; }

    @Override public String toString() {
        // shown in combo box
        return code + " — " + name;
    }
}
