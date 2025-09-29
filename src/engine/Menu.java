package engine;

import a1.SlidingPuzzleGame;
import a2.DotsAndBoxesGame;
import gui.GUIMenu; // ← 新增导入

/** Top-level menu to select Terminal A1/A2 or GUI. */
public class Menu {
    private final TextUI ui = new TextUI();

    public void start() {
        ui.println(ui.bold("-- CS611 Terminal Games --"));
        while (true) {
            ui.println("Choose: [1] A1-Terminal  [2] A2-Terminal  [3] Toggle Color  [4] GUI  [q] Quit");
            ui.print("> ");
            String s = ui.nextLine();
            if (s.equalsIgnoreCase("q")) { ui.println("Goodbye!"); return; }
            switch (s) {
                case "1": new SlidingPuzzleGame(ui).start(); break;
                case "2": new DotsAndBoxesGame(ui).start(); break;
                case "3": ui.setColor(!ui.isColor()); ui.println("Color: " + (ui.isColor()?"ON":"OFF")); break;
                case "4": GUIMenu.launch(); break; // ← 打开 GUI 菜单
                default: ui.println(ui.colorRed("Invalid choice."));
            }
        }
    }
}
