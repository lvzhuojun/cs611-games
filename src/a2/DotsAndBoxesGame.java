package a2;

import engine.Game;
import engine.TextUI;

public class DotsAndBoxesGame implements Game {
    private final TextUI ui;
    public DotsAndBoxesGame(TextUI ui) { this.ui = ui; }

    @Override public String getName() { return "Dots & Boxes (A2)"; }

    @Override public void start() {
        ui.println(ui.bold("-- Dots & Boxes (A2) --"));

        // choose rules
        Rules rules = chooseRules();
        // choose mode: HH / HA / AA
        Mode mode = chooseMode();
        Bot bot1 = null, bot2 = null;
        if (mode == Mode.HA || mode == Mode.AA) bot2 = BotFactory.of(chooseLevel("P2 AI level"));
        if (mode == Mode.AA) bot1 = BotFactory.of(chooseLevel("P1 AI level"));

        DBGrid grid = new DBGrid(rules.rows, rules.cols);
        int cur = 1;

        while (true) {
            ui.println(grid.render());
            ui.println("Scores: P1=" + grid.score(1) + "  P2=" + grid.score(2));
            if (grid.isFull()) {
                int s1 = grid.score(1), s2 = grid.score(2);
                ui.println((s1==s2?"Tie!":(s1>s2?ui.colorGreen("P1 wins!"):ui.colorGreen("P2 wins!")))
                        + "  Final: " + s1 + "-" + s2);
                return;
            }

            boolean isAI = (cur==1 && bot1!=null) || (cur==2 && bot2!=null);
            DBMove move;
            if (isAI) {
                Bot b = (cur==1) ? bot1 : bot2;
                move = b.chooseMove(grid, rules);
                ui.println("P" + cur + " (" + b.level() + ") plays: " + move.dir + " " + move.r + " " + move.c);
            } else {
                ui.println("P" + cur + " turn. Enter: H r c  or  V r c  (q to quit)");
                ui.print("> ");
                String line = ui.nextLine();
                if (line.equalsIgnoreCase("q")) return;
                String[] tok = line.trim().split("\\s+");
                if (tok.length != 3) { ui.println(ui.colorRed("Format: H r c  or  V r c")); continue; }
                char dir = Character.toUpperCase(tok[0].charAt(0));
                Integer r = ui.tryParseInt(tok[1]), c = ui.tryParseInt(tok[2]);
                if (r==null||c==null||(dir!='H'&&dir!='V')) { ui.println(ui.colorRed("Invalid input.")); continue; }
                move = new DBMove(r, c, dir);
                if (!grid.isEdgeFree(move)) { ui.println(ui.colorRed("That edge is occupied / out of range.")); continue; }
            }

            boolean madeBox = grid.applyEdge(move, cur);
            if (!(madeBox && rules.extraTurnOnBox)) cur = 3 - cur;
        }
    }

    private Rules chooseRules() {
        while (true) {
            ui.println("Choose size: [1] 2x2  [2] 3x3  [3] 4x4  [4] Custom  [q] Back");
            ui.print("> "); String s = ui.nextLine();
            if (s.equalsIgnoreCase("q")) return Rules.standard(2,2);
            int r=2,c=2;
            if ("1".equals(s)) { r=c=2; }
            else if ("2".equals(s)) { r=c=3; }
            else if ("3".equals(s)) { r=c=4; }
            else if ("4".equals(s)) {
                ui.print("rows (>=1): "); Integer rr = ui.tryParseInt(ui.nextLine());
                ui.print("cols (>=1): "); Integer cc = ui.tryParseInt(ui.nextLine());
                if (rr==null||cc==null||rr<1||cc<1) { ui.println(ui.colorRed("Invalid; using 2x2.")); }
                else { r=rr; c=cc; }
            } else { ui.println(ui.colorRed("Invalid choice.")); continue; }
            return Rules.standard(r,c);
        }
    }

    private enum Mode { HH, HA, AA }

    private Mode chooseMode() {
        while (true) {
            ui.println("Choose mode: [1] Human vs Human (HH)  [2] Human vs AI (HA)  [3] AI vs AI (AA)");
            ui.print("> "); String s = ui.nextLine();
            if ("1".equals(s)) return Mode.HH;
            if ("2".equals(s)) return Mode.HA;
            if ("3".equals(s)) return Mode.AA;
            ui.println(ui.colorRed("Invalid choice."));
        }
    }

    private Level chooseLevel(String title) {
        while (true) {
            ui.println(title + " : [1] EASY  [2] MID  [3] HARD");
            ui.print("> "); String s = ui.nextLine();
            if ("1".equals(s)) return Level.EASY;
            if ("2".equals(s)) return Level.MID;
            if ("3".equals(s)) return Level.HARD;
            ui.println(ui.colorRed("Invalid choice."));
        }
    }
}
