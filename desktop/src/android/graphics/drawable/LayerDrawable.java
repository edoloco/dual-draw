package android.graphics.drawable;

import android.graphics.Canvas;

public class LayerDrawable extends Drawable {
    private final Drawable[] l;
    public LayerDrawable(Drawable[] l) { this.l = l; }
    @Override public void draw(Canvas c) { for (Drawable d : l) { d.setBounds(bounds); d.draw(c); } }
}
