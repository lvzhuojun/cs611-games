package gui.a2;

import a2.*;

import javax.swing.*;

class A2Controller {
    enum Mode { HH, HA, AA }

    private final A2View view;
    private DBGrid grid;
    private Rules rules;
    private int cur = 1;                      // 当前玩家：1 或 2

    private Mode mode = Mode.HA;
    private Bot bot1 = null, bot2 = BotFactory.of(Level.MID);

    /** 单个定时器统一驱动 AI：
     *  - HA：仅在 AI 的回合运行；切回人类时停止；
     *  - AA：两边都是 AI，因此会一直运行到终局。 */
    private Timer aiTimer;

    A2Controller(A2View view){ this.view = view; }

    void configureAI(Mode mode, int p1LevelIdx, int p2LevelIdx){
        this.mode = mode;
        this.bot1 = (mode == Mode.AA) ? BotFactory.of(toLevel(p1LevelIdx)) : null;
        this.bot2 = (mode != Mode.HH) ? BotFactory.of(toLevel(p2LevelIdx)) : null;
        ensureAiTimer(); // 配置变化后，按需启动/停止 AI
    }

    private Level toLevel(int idx) { return new Level[]{Level.EASY, Level.MID, Level.HARD}[idx]; }

    void startNew(int rows,int cols){
        stopAiTimer();
        rules = Rules.standard(rows, cols);
        grid = new DBGrid(rows, cols);
        cur = 1;
        refresh();
        ensureAiTimer();
    }

    /** 渲染绑定与点击回调（人类只能在自己回合操作） */
    private void refresh(){
        view.bind(
                grid.rows(), grid.cols(),
                idx -> grid.getOwner(idx/10000, idx%10000),
                (r,c) -> grid.hasHEdge(r,c),
                (r,c) -> grid.hasVEdge(r,c),
                move -> {
                    // AI vs AI 模式下忽略鼠标；或当前是 AI 回合也忽略
                    if (mode == Mode.AA) return;
                    if (isCurrentAI()) return;
                    if (!grid.isEdgeFree(move)) return;

                    boolean madeBox = grid.applyEdge(move, cur);
                    if (!(madeBox && rules.extraTurnOnBox)) cur = 3 - cur;
                    refresh();
                    checkEnd();
                    ensureAiTimer(); // 人类走完后，如果轮到 AI，就启动 AI 连续走
                }
        );
        view.repaint();
    }

    /** 是否当前轮到 AI */
    private boolean isCurrentAI() {
        if (mode == Mode.HH) return false;
        Bot b = (cur == 1) ? bot1 : bot2;
        return b != null;
    }

    /** 保证在“AI 的回合”时，AI 定时器在运行；否则停止。 */
    private void ensureAiTimer() {
        if (isCurrentAI() && !grid.isFull()) {
            startAiTimerIfNeeded();
        } else {
            stopAiTimer();
        }
    }

    /** 启动（或已存在则不重复启动）一个重复定时器：每 tick 执行 1 步 AI。
     * 若 AI 成方且保留回合，则下一 tick 继续由同一方 AI 落子；
     * 若回合切换给人类，或终局，则停止。 */
    private void startAiTimerIfNeeded() {
        if (aiTimer != null) return; // 已在运行
        aiTimer = new Timer(300, e -> {
            if (grid.isFull()) { stopAiTimer(); checkEnd(); return; }
            if (!isCurrentAI()) { stopAiTimer(); return; }

            Bot b = (cur == 1) ? bot1 : bot2;
            DBMove m = b.chooseMove(grid, rules);
            boolean madeBox = grid.applyEdge(m, cur);
            if (!(madeBox && rules.extraTurnOnBox)) cur = 3 - cur;

            refresh();
            if (grid.isFull()) { stopAiTimer(); checkEnd(); return; }
            if (!isCurrentAI()) { stopAiTimer(); } // 切回人类则停
            // 如果仍是 AI 回合，timer 会在下一 tick 继续自动走
        });
        aiTimer.start();
    }

    private void stopAiTimer(){
        if (aiTimer != null) { aiTimer.stop(); aiTimer = null; }
    }

    /** 终局对话框 */
    private void checkEnd(){
        if (grid.isFull()) {
            stopAiTimer();
            int s1 = grid.score(1), s2 = grid.score(2);
            String result = (s1==s2) ? "Tie!" : (s1>s2 ? "P1 wins!" : "P2 wins!");
            JOptionPane.showMessageDialog(
                    null,
                    String.format("%s  Final: %d-%d", result, s1, s2),
                    "Game Over",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }
}
