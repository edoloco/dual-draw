package android.graphics.drawable;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;

import java.io.InputStream;
import java.util.ArrayList;

/** Ícono vectorial de res/drawable (trazos y rellenos): lee el mismo XML que usa Android. */
public class VectorDrawable extends Drawable {
    private static final class Part { Path path; int stroke, fill; float width; Paint.Cap cap = Paint.Cap.BUTT; Paint.Join join = Paint.Join.MITER; }
    private final ArrayList<Part> parts;
    private final float vw, vh;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private boolean tinted;
    private int tint;

    private VectorDrawable(ArrayList<Part> parts, float vw, float vh) { this.parts = parts; this.vw = vw; this.vh = vh; }

    public static VectorDrawable parse(InputStream in) throws Exception {
        org.w3c.dom.Element v = javax.xml.parsers.DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(in).getDocumentElement();
        org.w3c.dom.NodeList l = v.getElementsByTagName("path");
        ArrayList<Part> ps = new ArrayList<>();
        for (int i = 0; i < l.getLength(); i++) {
            org.w3c.dom.Element e = (org.w3c.dom.Element) l.item(i);
            Part q = new Part();
            q.path = PathData.parse(e.getAttribute("android:pathData"));
            q.stroke = color(e.getAttribute("android:strokeColor"));
            q.fill = color(e.getAttribute("android:fillColor"));
            String w = e.getAttribute("android:strokeWidth");
            q.width = w.isEmpty() ? 0 : Float.parseFloat(w);
            if ("round".equals(e.getAttribute("android:strokeLineCap"))) q.cap = Paint.Cap.ROUND;
            if ("round".equals(e.getAttribute("android:strokeLineJoin"))) q.join = Paint.Join.ROUND;
            ps.add(q);
        }
        return new VectorDrawable(ps, Float.parseFloat(v.getAttribute("android:viewportWidth")), Float.parseFloat(v.getAttribute("android:viewportHeight")));
    }
    private static int color(String s) { return s.isEmpty() ? 0 : Color.parseColor(s); }

    /** Cada uso lleva su propio tinte y tamaño; los trazos se comparten. */
    public VectorDrawable copy() { return new VectorDrawable(parts, vw, vh); }
    @Override public void setTint(int c) { tinted = true; tint = c; }
    @Override public int getIntrinsicWidth() { return Math.round(vw); }
    @Override public int getIntrinsicHeight() { return Math.round(vh); }

    @Override public void draw(Canvas c) {
        if (bounds.isEmpty()) return;
        c.save();
        c.translate(bounds.left, bounds.top);
        c.scale(bounds.width() / vw, bounds.height() / vh);
        for (Part q : parts) {
            if (q.fill >>> 24 != 0) { p.setStyle(Paint.Style.FILL); p.setColor(tinted ? tint : q.fill); c.drawPath(q.path, p); }
            if (q.stroke >>> 24 != 0 && q.width > 0) {
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(q.width);
                p.setStrokeCap(q.cap);
                p.setStrokeJoin(q.join);
                p.setColor(tinted ? tint : q.stroke);
                c.drawPath(q.path, p);
            }
        }
        c.restore();
    }
}
