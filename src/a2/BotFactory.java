package a2;

public final class BotFactory {
    private BotFactory() {}
    public static Bot of(Level lv) { return new HeuristicBot(lv); }
}
