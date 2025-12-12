package model;

// Lightweight row item (used for course, instructor, session lists)
public class Section {
    private final long id;
    private final String label;

    public Section(long id, String label) { this.id = id; this.label = label; }
    public long getId() { return id; }
    public String getLabel() { return label; }

    @Override public String toString() { return id + " · " + label; }
}
