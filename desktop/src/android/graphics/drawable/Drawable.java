package android.graphics.drawable;

import android.graphics.Canvas;
import android.graphics.Rect;

public abstract class Drawable {
    protected final Rect bounds = new Rect();
    protected int alpha = 255;
    public void setBounds(int l, int t, int r, int b) { bounds.set(l, t, r, b); }
    public void setBounds(Rect r) { bounds.set(r.left, r.top, r.right, r.bottom); }
    public Rect getBounds() { return bounds; }
    public void setAlpha(int a) { alpha = a; }
    public int getAlpha() { return alpha; }
    public int getIntrinsicWidth() { return -1; }
    public int getIntrinsicHeight() { return -1; }
    public Drawable mutate() { return this; }
    public void setTint(int c) { }
    public void setColorFilter(android.graphics.ColorFilter f) { }
    public Object getCallback() { return null; }
    public void getOutline(android.graphics.Outline o) { }
    public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
    public void invalidateSelf() { }
    public abstract void draw(Canvas c);
}
