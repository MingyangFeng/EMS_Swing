package model;
public class InstructorRow {
    public long id; public String name;
    public InstructorRow(long id, String name){ this.id=id; this.name=name; }
    @Override public String toString(){ return id + " · " + name; }
}
