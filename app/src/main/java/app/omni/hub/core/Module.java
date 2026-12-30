package app.omni.hub.core;

import android.content.Context;
import android.view.View;

public interface Module {
    String id();
    String title();
    String description();
    Category category();
    View createScreen(Context context);
    default void onPause() {}
    default void onResume() {}
    default void onClose() {}

    enum Category {
        GAMES("Games"), TOOLS("Tools"), AI("AI");
        public final String label;
        Category(String label) { this.label = label; }
    }
}
