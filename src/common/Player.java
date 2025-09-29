package common;

/** Minimal Player info to satisfy A1 checklist; extensible for stats later. */
public class Player {
    private final String name;
    public Player(String name) { this.name = (name == null || name.trim().isEmpty()) ? "Player" : name.trim(); }
    public String getName() { return name; }
}
