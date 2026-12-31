package cl.dualdraw;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.CubicCurve2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;

/** Ícono del programa: el mismo de Android (DualDrawActivity.icon), dibujado con Java. */
final class Icon {
    private Icon() { }

    /** Escribe el ícono de Windows (.ico con imágenes PNG de 16 a 256 px). Uso: Icon archivo.ico */
    public static void main(String[] a) throws Exception {
        int[] sizes = {16, 24, 32, 48, 64, 128, 256};
        java.util.ArrayList<byte[]> pngs = new java.util.ArrayList<>();
        for (int s : sizes) {
            java.io.ByteArrayOutputStream bo = new java.io.ByteArrayOutputStream();
            javax.imageio.ImageIO.write(make(s), "png", bo);
            pngs.add(bo.toByteArray());
        }
        java.nio.ByteBuffer h = java.nio.ByteBuffer.allocate(6 + 16 * sizes.length).order(java.nio.ByteOrder.LITTLE_ENDIAN);
        h.putShort((short) 0).putShort((short) 1).putShort((short) sizes.length);
        int off = 6 + 16 * sizes.length;
        for (int i = 0; i < sizes.length; i++) {
            int s = sizes[i];
            h.put((byte) (s >= 256 ? 0 : s)).put((byte) (s >= 256 ? 0 : s)).put((byte) 0).put((byte) 0);
            h.putShort((short) 1).putShort((short) 32).putInt(pngs.get(i).length).putInt(off);
            off += pngs.get(i).length;
        }
        try (java.io.FileOutputStream o = new java.io.FileOutputStream(a[0])) {
            o.write(h.array());
            for (byte[] p : pngs) o.write(p);
        }
    }

    static BufferedImage make(int px) {
        BufferedImage b = new BufferedImage(px, px, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = b.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.scale(px / 100f, px / 100f);
        g.setPaint(new GradientPaint(0, 0, new Color(0x39414D), 0, 100, new Color(0x1D232C)));
        g.fill(new RoundRectangle2D.Float(0, 0, 100, 100, 44, 44));
        // las dos pantallas, cada una con un trazo
        screen(g, 13, new Color(0x4FD08F), new Color(0x2FA866));
        screen(g, 51, new Color(0xFFA14D), new Color(0xF57C1F));
        g.setColor(new Color(0xE6FFFFFF, true));
        g.setStroke(new BasicStroke(px < 40 ? 5 : 3.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new CubicCurve2D.Float(24, 38, 34, 18, 46, 44, 66, 22));
        g.draw(new CubicCurve2D.Float(24, 76, 32, 60, 42, 78, 54, 66));
        // el lápiz, con la punta sobre la pantalla de abajo
        g.rotate(Math.PI / 4, 58, 66);
        g.setColor(new Color(0xFFC93C)); g.fill(new Rectangle2D.Float(58, 61, 40, 10));
        g.setColor(new Color(0xE0A82A)); g.fill(new Rectangle2D.Float(58, 66, 40, 5));
        g.setColor(new Color(0xF2D3A2)); g.fill(tri(58, 61, 45, 66, 58, 71));
        g.setColor(new Color(0x2B2B2B)); g.fill(tri(49.5f, 64.3f, 45, 66, 49.5f, 67.7f));
        g.dispose();
        return b;
    }

    private static void screen(Graphics2D g, int y, Color a, Color b) {
        g.setColor(new Color(0x0E1116));
        g.fill(new RoundRectangle2D.Float(13, y - 3, 66, 39, 14, 14));
        g.setPaint(new GradientPaint(0, y, a, 0, y + 33, b));
        g.fill(new RoundRectangle2D.Float(16, y, 60, 33, 10, 10));
    }

    private static Path2D tri(float... p) {
        Path2D.Float t = new Path2D.Float();
        t.moveTo(p[0], p[1]); t.lineTo(p[2], p[3]); t.lineTo(p[4], p[5]); t.closePath();
        return t;
    }
}
