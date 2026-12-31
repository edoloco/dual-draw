import java.awt.Dimension;
import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import javax.imageio.ImageIO;

/**
 * Prueba del programa de verdad (la corre GitHub Actions en Windows): lo abre, dibuja con el mouse, exporta un PNG con
 * la ventana de Windows, lo cierra y lo abre otra vez para ver que el dibujo siga ahí. Deja fotos en desktop/build/fotos.
 * Uso: java -Dsun.java2d.uiScale=1 Prueba.java comando del programa…   (APPDATA = carpeta vacía)
 */
public class Prueba {
    static Robot r;
    static final File FOTOS = new File("desktop/build/fotos").getAbsoluteFile();

    public static void main(String[] a) throws Exception {
        r = new Robot();
        FOTOS.mkdirs();
        File data = new File(System.getenv("APPDATA"), "DUAL Draw"), log = new File(FOTOS, "programa.txt");
        Process p = open(a, log);
        foto("1-abre");
        key(KeyEvent.VK_ESCAPE);                 // "Tamaño del dibujo": queda el de siempre
        Thread.sleep(700);
        Dimension s = Toolkit.getDefaultToolkit().getScreenSize();
        // el lienzo queda entre las herramientas (izquierda) y las perillas (derecha)
        int x0 = 200, x1 = s.width - 380, y = s.height / 2;
        for (int k = 0; k < 14; k++) key(KeyEvent.VK_PERIOD);
        r.mouseMove(x0, y);
        r.mousePress(InputEvent.BUTTON1_DOWN_MASK);
        for (int i = 0; i <= 60; i++) { r.mouseMove(x0 + (x1 - x0) * i / 60, y + (int) (60 * Math.sin(i / 6.0))); r.delay(8); }
        r.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);
        Thread.sleep(700);
        BufferedImage img = foto("2-trazo");
        check(dark(img, x0, x1, y) > 40, "el trazo se ve en el lienzo");
        ctrl(KeyEvent.VK_Z);
        Thread.sleep(500);
        check(dark(foto("3-deshacer"), x0, x1, y) < 5, "Ctrl+Z deshace");
        ctrl(KeyEvent.VK_Y);
        Thread.sleep(500);
        check(dark(foto("4-rehacer"), x0, x1, y) > 40, "Ctrl+Y rehace");
        if (System.getProperty("os.name").startsWith("Windows")) {
            File png = new File(FOTOS, "exportado.png");
            ctrl(KeyEvent.VK_E);
            Thread.sleep(2500);
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new java.awt.datatransfer.StringSelection(png.getPath()), null);
            ctrl(KeyEvent.VK_A);
            ctrl(KeyEvent.VK_V);
            Thread.sleep(400);
            foto("5-guardar");
            key(KeyEvent.VK_ENTER);
            for (int i = 0; i < 20 && png.length() == 0; i++) Thread.sleep(500);
            Thread.sleep(700);
            check(png.length() > 0 && ImageIO.read(png) != null, "exporta el PNG donde se eligió");
        }
        r.mouseMove(204, 51 + 12);               // ☰
        r.mousePress(InputEvent.BUTTON1_DOWN_MASK);
        r.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);
        Thread.sleep(900);
        foto("6-menu");
        key(KeyEvent.VK_ESCAPE);
        Thread.sleep(500);
        close(p);
        check(new File(data, "files/dualdraw.json").length() > 0, "el dibujo queda guardado al cerrar");
        p = open(a, log);
        check(dark(foto("7-vuelve"), x0, x1, y) > 40, "al volver a abrir, el dibujo sigue ahí");
        close(p);
        File err = new File(data, "files/error.txt");
        if (err.exists()) System.out.println(java.nio.file.Files.readString(err.toPath()));
        check(!err.exists(), "sin errores");
        System.out.println("Todo bien");
    }

    static Process open(String[] cmd, File log) throws Exception {
        List<String> l = new ArrayList<>(List.of(cmd));
        Process p = new ProcessBuilder(l).redirectErrorStream(true).redirectOutput(ProcessBuilder.Redirect.appendTo(log)).start();
        Thread.sleep(9000);
        check(p.isAlive(), "el programa abre");
        return p;
    }
    static void close(Process p) throws Exception {
        r.keyPress(KeyEvent.VK_ALT); key(KeyEvent.VK_F4); r.keyRelease(KeyEvent.VK_ALT);
        boolean ok = p.waitFor(15, TimeUnit.SECONDS);
        if (!ok) p.destroyForcibly();
        check(ok, "Alt+F4 lo cierra");
    }
    static void key(int k) { r.keyPress(k); r.delay(40); r.keyRelease(k); r.delay(40); }
    static void ctrl(int k) { r.keyPress(KeyEvent.VK_CONTROL); key(k); r.keyRelease(KeyEvent.VK_CONTROL); r.delay(80); }
    static BufferedImage foto(String n) throws Exception {
        BufferedImage b = r.createScreenCapture(new Rectangle(Toolkit.getDefaultToolkit().getScreenSize()));
        ImageIO.write(b, "png", new File(FOTOS, n + ".png"));
        return b;
    }
    /** Columnas con tinta oscura en la franja donde se dibujó. */
    static int dark(BufferedImage b, int x0, int x1, int y) {
        int n = 0;
        for (int x = x0; x < x1; x += 4) for (int yy = y - 70; yy < y + 70; yy += 2) if ((b.getRGB(x, yy) >> 8 & 0xFF) < 60) { n++; break; }
        return n;
    }
    static void check(boolean ok, String what) throws Exception {
        System.out.println((ok ? "✓ " : "✗ ") + what);
        if (!ok) { foto("falla"); System.exit(1); }
    }
}
