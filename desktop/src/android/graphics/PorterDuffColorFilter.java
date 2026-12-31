package android.graphics;

/** Tinte: todo de un color, con la transparencia de lo dibujado (solo SRC_IN, que es lo que usa la app). */
public class PorterDuffColorFilter extends ColorFilter {
    final int color;
    public PorterDuffColorFilter(int color, PorterDuff.Mode mode) { this.color = color; }
}
