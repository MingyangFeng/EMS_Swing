package model;
public class SessionRow {
    public long id; public String label;
    public SessionRow(long id, String label){ this.id=id; this.label=label; }
    @Override public String toString(){ return id + " · " + label; }
}
