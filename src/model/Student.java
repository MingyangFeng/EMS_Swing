package model;

public class Student {
    private final long id;
    private final String firstName;
    private final String lastName;

    public Student(long id, String first, String last) {
        this.id = id; this.firstName = first; this.lastName = last;
    }
    public long getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }

    @Override public String toString() { return id + " · " + firstName + " " + lastName; }
}
