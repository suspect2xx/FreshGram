package app.exteraless.appearance;

import android.view.View;

public final class MaterialMotion {
    public static final int EMPHASIS = 300;

    private MaterialMotion() {}

    public static boolean enabled() {
        return true;
    }

    public static void changed(View view, int dpOffset) {
    }
}
