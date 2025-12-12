package model;
public class ClassRow {
    public long id; public String title;
    public ClassRow(long id, String title){ this.id=id; this.title=title; }
    @Override public String toString(){ return id + " · " + title; }
}
