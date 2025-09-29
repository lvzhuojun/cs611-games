package engine;

/** Minimal interface so we can plug in A1 and A2. */
public interface Game {
    /** Human-readable name of the game. */
    String getName();
    /** Start terminal game loop. */
    void start();
}
