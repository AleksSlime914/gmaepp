package app.omni.hub.games;

import android.content.Context;
import android.view.View;
import app.omni.hub.core.Module;

public final class PongModule implements Module {
    private PongView game;
    public String id() { return "pong"; }
    public String title() { return "Pong"; }
    public String description() { return "A fast arcade duel against the computer."; }
    public Category category() { return Category.GAMES; }
    public View createScreen(Context context) { game = new PongView(context); return game; }
    public void onPause() { if (game != null) game.suspend(); }
    public void onClose() { if (game != null) game.suspend(); game = null; }
}
