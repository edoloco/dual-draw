package android.graphics.drawable;

import android.graphics.Path;

/** Los trazos "M10 5H3a2 2 0 0 1…" de los íconos (la misma escritura que SVG). */
final class PathData {
    private final String s;
    private int i;
    private PathData(String s) { this.s = s; }

    static Path parse(String d) { return new PathData(d).run(); }

    private void skip() { while (i < s.length() && (Character.isWhitespace(s.charAt(i)) || s.charAt(i) == ',')) i++; }
    private boolean number() { skip(); if (i >= s.length()) return false; char c = s.charAt(i); return Character.isDigit(c) || c == '-' || c == '+' || c == '.'; }
    private float num() {
        skip();
        int a = i;
        if (s.charAt(i) == '-' || s.charAt(i) == '+') i++;
        boolean dot = false;
        while (i < s.length()) {
            char c = s.charAt(i);
            if (c == '.' && !dot) dot = true;
            else if ((c == 'e' || c == 'E') && i + 1 < s.length()) { i++; if (s.charAt(i) == '-' || s.charAt(i) == '+') i++; dot = true; continue; }
            else if (!Character.isDigit(c)) break;
            i++;
        }
        return Float.parseFloat(s.substring(a, i));
    }
    /** Las banderas de los arcos pueden venir pegadas ("0 01.5"). */
    private boolean flag() { skip(); return s.charAt(i++) == '1'; }

    private Path run() {
        Path p = new Path();
        float x = 0, y = 0, sx = 0, sy = 0, cx = 0, cy = 0;
        char cmd = 'M', prev = ' ';
        while (true) {
            skip();
            if (i >= s.length()) break;
            if (Character.isLetter(s.charAt(i))) cmd = s.charAt(i++);
            char u = Character.toUpperCase(cmd);
            float ox = u != cmd ? x : 0, oy = u != cmd ? y : 0;
            switch (u) {
                case 'Z': p.close(); x = sx; y = sy; prev = 'Z'; if (number()) throw new IllegalArgumentException(s); continue;
                case 'M': x = ox + num(); y = oy + num(); p.moveTo(x, y); sx = x; sy = y; cmd = cmd == 'm' ? 'l' : 'L'; break;   // lo que siga son líneas
                case 'L': x = ox + num(); y = oy + num(); p.lineTo(x, y); break;
                case 'H': x = ox + num(); p.lineTo(x, y); break;
                case 'V': y = oy + num(); p.lineTo(x, y); break;
                case 'C': case 'S': {
                    float x1, y1;
                    if (u == 'C') { x1 = ox + num(); y1 = oy + num(); }
                    else { boolean had = prev == 'C' || prev == 'S'; x1 = had ? 2 * x - cx : x; y1 = had ? 2 * y - cy : y; }
                    cx = ox + num(); cy = oy + num(); x = ox + num(); y = oy + num();
                    p.cubicTo(x1, y1, cx, cy, x, y);
                    break;
                }
                case 'Q': case 'T': {
                    if (u == 'Q') { cx = ox + num(); cy = oy + num(); }
                    else { boolean had = prev == 'Q' || prev == 'T'; cx = had ? 2 * x - cx : x; cy = had ? 2 * y - cy : y; }
                    x = ox + num(); y = oy + num();
                    p.quadTo(cx, cy, x, y);
                    break;
                }
                case 'A': {
                    float rx = Math.abs(num()), ry = Math.abs(num()), rot = num();
                    boolean large = flag(), sweep = flag();
                    float ex = ox + num(), ey = oy + num();
                    arc(p, x, y, rx, ry, rot, large, sweep, ex, ey);
                    x = ex; y = ey;
                    break;
                }
                default: throw new IllegalArgumentException("Trazo desconocido: " + cmd);
            }
            prev = u;
        }
        return p;
    }

    /** Arco de SVG (dos puntos y radios) como curvas Bézier. */
    private static void arc(Path p, double x0, double y0, double rx, double ry, double deg, boolean large, boolean sweep, double x, double y) {
        if (rx == 0 || ry == 0 || (x0 == x && y0 == y)) { p.lineTo((float) x, (float) y); return; }
        double f = Math.toRadians(deg), cos = Math.cos(f), sin = Math.sin(f), dx = (x0 - x) / 2, dy = (y0 - y) / 2;
        double a = cos * dx + sin * dy, b = -sin * dx + cos * dy, k = a * a / (rx * rx) + b * b / (ry * ry);
        if (k > 1) { rx *= Math.sqrt(k); ry *= Math.sqrt(k); }
        double q = Math.max(0, (rx * rx * ry * ry - rx * rx * b * b - ry * ry * a * a) / (rx * rx * b * b + ry * ry * a * a));
        double m = (large == sweep ? -1 : 1) * Math.sqrt(q), ca = m * rx * b / ry, cb = -m * ry * a / rx;
        double cx = cos * ca - sin * cb + (x0 + x) / 2, cy = sin * ca + cos * cb + (y0 + y) / 2;
        double t0 = Math.atan2((b - cb) / ry, (a - ca) / rx), t1 = Math.atan2((-b - cb) / ry, (-a - ca) / rx), d = t1 - t0;
        if (sweep && d < 0) d += Math.PI * 2; else if (!sweep && d > 0) d -= Math.PI * 2;
        int n = (int) Math.ceil(Math.abs(d) / (Math.PI / 2) - 1e-9);
        double st = d / n, h = 4.0 / 3 * Math.tan(st / 4);
        for (int i = 0; i < n; i++) {
            double u = t0 + i * st, v = u + st;
            double ax = Math.cos(u) - h * Math.sin(u), ay = Math.sin(u) + h * Math.cos(u), bx = Math.cos(v) + h * Math.sin(v), by = Math.sin(v) - h * Math.cos(v), ex = Math.cos(v), ey = Math.sin(v);
            p.cubicTo((float) (cx + cos * rx * ax - sin * ry * ay), (float) (cy + sin * rx * ax + cos * ry * ay),
                    (float) (cx + cos * rx * bx - sin * ry * by), (float) (cy + sin * rx * bx + cos * ry * by),
                    (float) (cx + cos * rx * ex - sin * ry * ey), (float) (cy + sin * rx * ex + cos * ry * ey));
        }
    }
}
