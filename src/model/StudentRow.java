package model;
public class StudentRow {
    public long id; public String first,last;
    public StudentRow(long id, String first, String last){ this.id=id; this.first=first; this.last=last; }
    @Override public String toString(){ return id + " · " + first + " " + last; }
}
