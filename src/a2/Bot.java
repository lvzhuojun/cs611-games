package a2;

public interface Bot {
    /** Choose a legal move for the current player on the given grid. Never returns null. */
    DBMove chooseMove(DBGrid grid, Rules rules);
    Level level();
}
