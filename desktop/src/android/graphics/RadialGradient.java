package android.graphics;

import java.awt.MultipleGradientPaint;
import java.awt.RadialGradientPaint;

public class RadialGradient extends Shader {
    private final java.awt.Paint p;
    public RadialGradient(float x, float y, float r, int c0, int c1, TileMode t) { this(x, y, r, new int[]{c0, c1}, null, t); }
    public RadialGradient(float x, float y, float r, int[] colors, float[] pos, TileMode t) {
        int n = colors.length;
        float[] f = new float[n];
        java.awt.Color[] c = new java.awt.Color[n];
        for (int i = 0; i < n; i++) {
            f[i] = pos != null ? pos[i] : i / (float) (n - 1);
            c[i] = new java.awt.Color(colors[i], true);
        }
        p = new RadialGradientPaint(x, y, Math.max(0.001f, r), f, c, t == TileMode.REPEAT ? MultipleGradientPaint.CycleMethod.REPEAT
                : t == TileMode.MIRROR ? MultipleGradientPaint.CycleMethod.REFLECT : MultipleGradientPaint.CycleMethod.NO_CYCLE);
    }
    @Override java.awt.Paint awt() { return p; }
}
