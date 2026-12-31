package android.view;

import android.content.Context;

/** Cursor del mouse. */
public final class PointerIcon {
    public static final int TYPE_ARROW = 1000, TYPE_HAND = 1002, TYPE_CROSSHAIR = 1007, TYPE_GRAB = 1020;
    final java.awt.Cursor cursor;
    private PointerIcon(java.awt.Cursor c) { cursor = c; }
    public static PointerIcon getSystemIcon(Context c, int type) {
        return new PointerIcon(java.awt.Cursor.getPredefinedCursor(type == TYPE_CROSSHAIR ? java.awt.Cursor.CROSSHAIR_CURSOR
                : type == TYPE_HAND ? java.awt.Cursor.HAND_CURSOR : type == TYPE_GRAB ? java.awt.Cursor.MOVE_CURSOR : java.awt.Cursor.DEFAULT_CURSOR));
    }
}
