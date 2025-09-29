package a1;

import engine.Game;
import engine.TextUI;
import common.Player;

/**
 * A1: Sliding Puzzle – Terminal game
 * Meets spec: welcome, player info, random solvable board, input validation,
 * variable size (rectangular allowed), graceful exit, ability to reset, stats (optional).
 */
public class SlidingPuzzleGame implements Game {
    private final TextUI ui;
    public SlidingPuzzleGame(TextUI ui) { this.ui = ui; }

    @Override public String getName() { return "Sliding Puzzle (A1)"; }

    @Override public void start() {
        ui.println(ui.bold("-- Sliding Puzzle (A1) --"));
        ui.println("Enter your player name (or press Enter for 'Player'):");
        ui.print("> ");
        Player player = new Player(ui.nextLine());

        while (true) {
            ui.println("Select difficulty: [1] 3x3  [2] 4x4  [3] 5x5  [4] Custom  [q] Back");
            ui.print("> ");
            String s = ui.nextLine();
            if (s.equalsIgnoreCase("q")) return;

            int rows = 3, cols = 3, shuffle = 60;
            if ("1".equals(s)) { rows = cols = 3; shuffle = 60; }
            else if ("2".equals(s)) { rows = cols = 4; shuffle = 120; }
            else if ("3".equals(s)) { rows = cols = 5; shuffle = 200; }
            else if ("4".equals(s)) {
                ui.print("rows (>=2): "); Integer r = ui.tryParseInt(ui.nextLine());
                ui.print("cols (>=2): "); Integer c = ui.tryParseInt(ui.nextLine());
                if (r == null || c == null || r < 2 || c < 2) { ui.println(ui.colorRed("Invalid size. Using 3x3.")); }
                else { rows = r; cols = c; }
                shuffle = Math.max(60, rows * cols * 10);
            } else {
                ui.println(ui.colorRed("Invalid choice."));
                continue;
            }

            playOneGame(player, rows, cols, shuffle);
        }
    }

    private void playOneGame(Player player, int rows, int cols, int shuffleSteps) {
        Board board = new Board(rows, cols);
        Randomizer rnd = new Randomizer();
        rnd.shuffle(board, shuffleSteps);

        long start = System.currentTimeMillis();
        int moves = 0;

        while (true) {
            printBoard(board, moves, elapsed(start));
            String s = ui.nextLine();

            if (s.equalsIgnoreCase("q")) { ui.println("Exit to menu..."); return; }
            if (s.equalsIgnoreCase("r")) { rnd.shuffle(board, shuffleSteps); moves = 0; start = System.currentTimeMillis(); continue; }
            if (s.equalsIgnoreCase("n")) {
                ui.print("rows: "); Integer r = ui.tryParseInt(ui.nextLine());
                ui.print("cols: "); Integer c = ui.tryParseInt(ui.nextLine());
                if (r != null && c != null && r >= 2 && c >= 2) {
                    board = new Board(r, c);
                    rnd.shuffle(board, Math.max(60, r * c * 10));
                    moves = 0; start = System.currentTimeMillis();
                } else { ui.println(ui.colorRed("Invalid size.")); }
                continue;
            }

            Integer tile = ui.tryParseInt(s);
            if (tile == null) { ui.println(ui.colorRed("Please enter a tile number or command (r/n/q).")); continue; }
            if (!board.canSlide(tile)) { ui.println(ui.colorRed("That tile cannot slide into the blank.")); continue; }

            board.slide(tile);
            moves++;

            if (board.isSolved()) {
                ui.println(ui.colorGreen("Solved! ") + "Player: " + player.getName() +
                        "  Moves: " + moves + "  Time: " + elapsed(start));
                ui.print("Play again with same size? (y/n): ");
                String again = ui.nextLine();
                if (again.equalsIgnoreCase("y")) {
                    board = new Board(rows, cols);
                    rnd.shuffle(board, shuffleSteps);
                    start = System.currentTimeMillis();
                    moves = 0;
                } else return;
            }
        }
    }

    private void printBoard(Board b, int moves, String elapsed) {
        int rows = b.rows(), cols = b.cols();
        String line = "+";
        for (int c = 0; c < cols; c++) line += "--+";
        ui.println("");
        for (int r = 0; r < rows; r++) {
            ui.println(line);
            String row = "|";
            for (int c = 0; c < cols; c++) {
                String v = b.get(r, c) == 0 ? " " : Integer.toString(b.get(r, c));
                if (!" ".equals(v)) v = ui.colorCyan(v);
                row += String.format(" %s|", v.length()==1 ? " "+v : v);
            }
            ui.println(row);
        }
        ui.println(line + "   (moves: " + moves + ", time: " + elapsed + ")");
        ui.println("Enter tile number, or commands: [r]eset  [n]ew size  [q]uit");
        ui.print("> ");
    }

    private String elapsed(long start) {
        long delta = System.currentTimeMillis() - start;
        long s = delta / 1000, m = s / 60; s %= 60;
        return String.format("%02d:%02d", m, s);
    }
}
