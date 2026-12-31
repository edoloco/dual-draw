package android.graphics;

import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.HashMap;

/** Letra: familia de Android traducida a una de Windows. */
public class Typeface {
    public static final int NORMAL = 0, BOLD = 1, ITALIC = 2, BOLD_ITALIC = 3;
    public static final Typeface DEFAULT = new Typeface("sans-serif", NORMAL), DEFAULT_BOLD = new Typeface("sans-serif", BOLD),
            SANS_SERIF = DEFAULT, SERIF = new Typeface("serif", NORMAL), MONOSPACE = new Typeface("monospace", NORMAL);

    final String family;
    final int style;
    private static final HashMap<String, String> fonts = new HashMap<>();

    /** Letra que viene adentro del programa (null = una del sistema). */
    private Font own;

    public static Typeface createFromAsset(android.content.Context.Assets a, String path) {
        try (java.io.InputStream in = Typeface.class.getResourceAsStream("/" + path)) {
            Typeface t = new Typeface(path, NORMAL);
            t.own = Font.createFont(Font.TRUETYPE_FONT, in).deriveFont(12f);
            return t;
        } catch (Exception e) { return DEFAULT; }
    }

    private Typeface(String family, int style) { this.family = family == null ? "sans-serif" : family; this.style = style; }

    public static Typeface create(String family, int style) { return new Typeface(family, style); }
    public static Typeface create(Typeface t, int style) { return new Typeface(t == null ? "sans-serif" : t.family, style); }
    public static Typeface defaultFromStyle(int style) { return new Typeface("sans-serif", style); }
    public int getStyle() { return style; }
    public boolean isBold() { return (style & BOLD) != 0; }
    public boolean isItalic() { return (style & ITALIC) != 0; }

    /** Nombre de la letra de escritorio (la primera que esté instalada). */
    static String awtName(String family) {
        synchronized (fonts) {
            String n = fonts.get(family);
            if (n != null) return n;
            String[] want;
            switch (family) {
                case "serif": want = new String[]{"Georgia", "Times New Roman", Font.SERIF}; break;
                case "monospace": want = new String[]{"Consolas", "Courier New", Font.MONOSPACED}; break;
                case "casual": want = new String[]{"Comic Sans MS", "Segoe Print", Font.SANS_SERIF}; break;
                case "cursive": want = new String[]{"Segoe Script", "Ink Free", "Lucida Handwriting", "Comic Sans MS", Font.SERIF}; break;
                case "sans-serif-light": want = new String[]{"Segoe UI Light", "Segoe UI", Font.SANS_SERIF}; break;
                case "sans-serif-medium": want = new String[]{"Segoe UI Semibold", "Segoe UI", Font.SANS_SERIF}; break;
                case "sans-serif-black": want = new String[]{"Segoe UI Black", "Arial Black", Font.SANS_SERIF}; break;
                case "sans-serif-smallcaps": want = new String[]{"Copperplate Gothic Light", "Segoe UI", Font.SANS_SERIF}; break;
                case "sans-serif-condensed": want = new String[]{"Arial Narrow", "Segoe UI", Font.SANS_SERIF}; break;
                default: want = new String[]{"Segoe UI", "Roboto", "Arial", Font.SANS_SERIF};
            }
            java.util.HashSet<String> have = new java.util.HashSet<>();
            try { for (String f : GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()) have.add(f); }
            catch (Throwable ignored) { }
            n = want[want.length - 1];
            for (String w : want) if (have.contains(w)) { n = w; break; }
            fonts.put(family, n);
            return n;
        }
    }

    private static final HashMap<String, Font> cache = new HashMap<>();
    Font font(float size, boolean fakeBold) {
        if (own != null) return own.deriveFont(size);
        int st = (style & BOLD) != 0 ? Font.BOLD : 0;
        if ((style & ITALIC) != 0) st |= Font.ITALIC;
        String key = family + "|" + st;
        Font base;
        synchronized (cache) {
            base = cache.get(key);
            if (base == null) { base = new Font(awtName(family), st, 12); cache.put(key, base); }
        }
        return base.deriveFont(size);
    }
}
