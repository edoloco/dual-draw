package android.graphics;

import java.awt.Rectangle;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.util.stream.IntStream;

/**
 * Pega una imagen sobre otra píxel a píxel, con las mezclas de Android (multiplicar, trama, superponer, sumar…), que
 * Java2D no trae, transparencia y tinte. Las dos imágenes son ARGB premultiplicado. Las zonas grandes se reparten entre
 * los núcleos del PC: es lo que hace fluido dibujar con varias capas.
 */
final class Raster {
    private Raster() { }

    static int[] data(BufferedImage b) { return ((DataBufferInt) b.getRaster().getDataBuffer()).getData(); }

    /** (v · a) / 255 redondeado, para v y a de 0 a 255. */
    static int mul(int v, int a) { int t = v * a + 128; return (t + (t >> 8)) >> 8; }

    /** Los 4 canales por a (0..255). */
    static int scale(int p, int a) {
        if (a >= 255) return p;
        if (a <= 0 || p == 0) return 0;
        int rb = (p & 0x00FF00FF) * a + 0x00800080, ag = ((p >>> 8) & 0x00FF00FF) * a + 0x00800080;
        rb = ((rb + ((rb >>> 8) & 0x00FF00FF)) >>> 8) & 0x00FF00FF;
        ag = (ag + ((ag >>> 8) & 0x00FF00FF)) & 0xFF00FF00;
        return rb | ag;
    }

    static int premul(int c) {
        int a = c >>> 24;
        return a == 255 ? c : a == 0 ? 0 : (a << 24) | (mul((c >> 16) & 255, a) << 16) | (mul((c >> 8) & 255, a) << 8) | mul(c & 255, a);
    }

    static int unpremul(int p) {
        int a = p >>> 24;
        if (a == 255) return p;
        if (a == 0) return 0;
        int h = a >> 1;
        int r = Math.min(255, (((p >> 16) & 255) * 255 + h) / a), g = Math.min(255, (((p >> 8) & 255) * 255 + h) / a), b = Math.min(255, ((p & 255) * 255 + h) / a);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private static int sat(int x, int y) {
        int a = Math.min(255, (x >>> 24) + (y >>> 24)), r = Math.min(255, ((x >> 16) & 255) + ((y >> 16) & 255)),
                g = Math.min(255, ((x >> 8) & 255) + ((y >> 8) & 255)), b = Math.min(255, (x & 255) + (y & 255));
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    /** Un píxel s sobre d (premultiplicados), con la mezcla m. */
    static int blend(PorterDuff.Mode m, int s, int d) {
        int sa = s >>> 24, da = d >>> 24;
        switch (m) {
            case CLEAR: return 0;
            case SRC: return s;
            case DST: return d;
            case DST_OVER: return sat(d, scale(s, 255 - da));
            case SRC_IN: return scale(s, da);
            case DST_IN: return scale(d, sa);
            case SRC_OUT: return scale(s, 255 - da);
            case DST_OUT: return scale(d, 255 - sa);
            case SRC_ATOP: return sat(scale(s, da), scale(d, 255 - sa));
            case DST_ATOP: return sat(scale(d, sa), scale(s, 255 - da));
            case XOR: return sat(scale(s, 255 - da), scale(d, 255 - sa));
            case ADD: return sat(s, d);
            case MULTIPLY: case SCREEN: case OVERLAY: {
                // donde la capa está vacía queda lo de abajo tal cual
                int out = (sa + da - mul(sa, da)) << 24;
                for (int sh = 16; sh >= 0; sh -= 8) {
                    int sc = (s >> sh) & 255, dc = (d >> sh) & 255, v;
                    if (m == PorterDuff.Mode.SCREEN) v = sc + dc - mul(sc, dc);
                    else {
                        int rest = mul(sc, 255 - da) + mul(dc, 255 - sa);
                        if (m == PorterDuff.Mode.MULTIPLY) v = rest + mul(sc, dc);
                        else v = rest + (2 * dc <= da ? 2 * mul(sc, dc) : mul(sa, da) - 2 * mul(da - dc, sa - sc));
                    }
                    out |= Math.max(0, Math.min(255, v)) << sh;
                }
                return out;
            }
            default: return s == 0 ? d : sa == 255 ? s : sat(s, scale(d, 255 - sa));
        }
    }

    /** ¿Con un píxel vacío encima, lo de abajo queda igual? (así se saltan las zonas vacías de cada capa) */
    private static boolean keeps(PorterDuff.Mode m) {
        switch (m) { case CLEAR: case SRC: case SRC_IN: case DST_IN: case SRC_OUT: case DST_ATOP: return false; default: return true; }
    }

    private static int lerp(int a, int b, int f) {   // f: 0..256
        if (a == b) return a;
        int g = 256 - f;
        int rb = (((a & 0x00FF00FF) * g + (b & 0x00FF00FF) * f) >>> 8) & 0x00FF00FF;
        int ag = (((a >>> 8) & 0x00FF00FF) * g + ((b >>> 8) & 0x00FF00FF) * f) & 0xFF00FF00;
        return rb | ag;
    }

    /**
     * Pega src (su zona sx0..sx1, sy0..sy1) sobre dst.
     *  at: de la imagen src a píxeles de dst · clip: zona de dst que se puede tocar · alpha 0..255
     *  tinted: se pinta todo de color tint conservando la transparencia de src (SRC_IN)
     */
    static void draw(BufferedImage dst, Rectangle clip, BufferedImage src, AffineTransform at, boolean filter, int alpha,
                     PorterDuff.Mode mode, boolean tinted, int tint, int sx0, int sy0, int sx1, int sy1) {
        Job j = new Job();
        j.dw = dst.getWidth(); j.sw = src.getWidth();
        j.fx0 = Math.max(0, sx0); j.fy0 = Math.max(0, sy0); j.fx1 = Math.min(j.sw, sx1); j.fy1 = Math.min(src.getHeight(), sy1);
        if (j.fx0 >= j.fx1 || j.fy0 >= j.fy1) return;
        java.awt.geom.Rectangle2D area = at.createTransformedShape(new Rectangle(j.fx0, j.fy0, j.fx1 - j.fx0, j.fy1 - j.fy0)).getBounds2D();
        Rectangle r = new Rectangle((int) Math.floor(area.getMinX()) - 1, (int) Math.floor(area.getMinY()) - 1,
                (int) Math.ceil(area.getWidth()) + 3, (int) Math.ceil(area.getHeight()) + 3);
        r = r.intersection(clip).intersection(new Rectangle(0, 0, j.dw, dst.getHeight()));
        if (r.isEmpty()) return;
        AffineTransform inv;
        try { inv = at.createInverse(); } catch (Exception e) { return; }
        j.S = data(src); j.D = data(dst);
        j.x0 = r.x; j.y0 = r.y; j.w = r.width;
        j.a = inv.getScaleX(); j.b = inv.getShearX(); j.c = inv.getTranslateX();
        j.d = inv.getShearY(); j.e = inv.getScaleY(); j.f = inv.getTranslateY();
        j.straight = Math.abs(j.b) < 1e-9 && Math.abs(j.d) < 1e-9;
        // 1 a 1 y en píxeles enteros: sin interpolar
        boolean whole = j.straight && Math.abs(j.a - 1) < 1e-6 && Math.abs(j.e - 1) < 1e-6
                && Math.abs(j.c - Math.rint(j.c)) < 1e-3 && Math.abs(j.f - Math.rint(j.f)) < 1e-3;
        j.smooth = filter && !whole;
        j.alpha = alpha; j.mode = mode; j.tinted = tinted; j.tint = premul(tint);
        j.keep = keeps(mode); j.over = mode == PorterDuff.Mode.SRC_OVER;
        if (j.straight) j.columns();
        if ((long) r.width * r.height > 40_000) IntStream.range(0, r.height).parallel().forEach(j::row);
        else for (int y = 0; y < r.height; y++) j.row(y);
    }

    private static final class Job {
        int[] S, D, ix, fr;
        int dw, sw, fx0, fy0, fx1, fy1, x0, y0, w, alpha, tint;
        double a, b, c, d, e, f;
        boolean straight, smooth, tinted, keep, over;
        PorterDuff.Mode mode;

        /** Sin giro, qué columna de src le toca a cada columna de dst es igual en todas las filas. */
        void columns() {
            ix = new int[w];
            fr = new int[w];
            for (int i = 0; i < w; i++) {
                double u = (x0 + i + 0.5) * a + c;
                if (u < fx0 || u >= fx1) { ix[i] = -1; continue; }
                int k = (int) Math.floor(smooth ? u - 0.5 : u);
                if (smooth) {
                    fr[i] = (int) ((u - 0.5 - k) * 256);
                    if (k < fx0) { k = fx0; fr[i] = 0; } else if (k >= fx1 - 1) { k = fx1 - 1; fr[i] = 0; }
                }
                ix[i] = k;
            }
        }

        void row(int j) {
            if (straight) straightRow(j); else turnedRow(j);
        }

        private void straightRow(int j) {
            int o = (y0 + j) * dw + x0;
            double v = (y0 + j + 0.5) * e + f;
            if (v < fy0 || v >= fy1) return;
            int k = (int) Math.floor(smooth ? v - 0.5 : v), fy = 0;
            if (smooth) {
                fy = (int) ((v - 0.5 - k) * 256);
                if (k < fy0) { k = fy0; fy = 0; } else if (k >= fy1 - 1) { k = fy1 - 1; fy = 0; }
            }
            int l0 = k * sw, l1 = fy > 0 ? l0 + sw : l0;
            for (int i = 0; i < w; i++) {
                int p = ix[i];
                if (p < 0) continue;
                int s;
                if (smooth) {
                    int fx = fr[i], p2 = fx > 0 ? p + 1 : p;
                    int s00 = S[l0 + p], s10 = S[l0 + p2], s01 = S[l1 + p], s11 = S[l1 + p2];
                    s = s00 == s10 && s00 == s01 && s00 == s11 ? s00 : lerp(lerp(s00, s10, fx), lerp(s01, s11, fx), fy);
                } else s = S[l0 + p];
                put(o + i, s);
            }
        }

        private void turnedRow(int j) {
            int o = (y0 + j) * dw + x0;
            double py = y0 + j + 0.5;
            for (int i = 0; i < w; i++) {
                double px = x0 + i + 0.5, u = px * a + py * b + c, v = px * d + py * e + f;
                if (smooth) {   // el borde girado se suaviza: fuera de la imagen cuenta como vacío
                    if (u <= fx0 - 0.5 || v <= fy0 - 0.5 || u >= fx1 + 0.5 || v >= fy1 + 0.5) continue;
                    int kx = (int) Math.floor(u - 0.5), ky = (int) Math.floor(v - 0.5), fx = (int) ((u - 0.5 - kx) * 256), fy = (int) ((v - 0.5 - ky) * 256);
                    put(o + i, lerp(lerp(at(kx, ky), at(kx + 1, ky), fx), lerp(at(kx, ky + 1), at(kx + 1, ky + 1), fx), fy));
                } else if (u >= fx0 && v >= fy0 && u < fx1 && v < fy1) put(o + i, S[(int) Math.floor(v) * sw + (int) Math.floor(u)]);
            }
        }

        private int at(int x, int y) { return x < fx0 || y < fy0 || x >= fx1 || y >= fy1 ? 0 : S[y * sw + x]; }

        private void put(int o, int s) {
            if (s == 0 && keep) return;
            if (tinted) s = scale(tint, s >>> 24);
            if (alpha < 255) s = scale(s, alpha);
            if (over) {
                int sa = s >>> 24;
                if (sa == 255) D[o] = s;
                else if (sa > 0) { int q = D[o]; D[o] = q == 0 ? s : sat(s, scale(q, 255 - sa)); }
            } else D[o] = blend(mode, s, D[o]);
        }
    }
}
