package android.graphics;

/** Imagen repetida como relleno. */
public class BitmapShader extends Shader {
    private final java.awt.Paint p;
    public BitmapShader(Bitmap b, TileMode x, TileMode y) { p = new java.awt.TexturePaint(b.img, new java.awt.Rectangle(0, 0, b.getWidth(), b.getHeight())); }
    @Override java.awt.Paint awt() { return p; }
}
