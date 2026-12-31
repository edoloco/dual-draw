package android.view;

import java.awt.AWTEvent;
import java.awt.EventQueue;
import java.awt.Toolkit;
import java.awt.event.MouseEvent;
import java.util.ArrayList;

/**
 * Todos los puntos del mouse o del lápiz mientras se arrastra. Java junta los movimientos atrasados y entrega solo el
 * último, así que un trazo rápido saldría con esquinas: aquí se anotan antes de que los junte (con la presión de ese
 * instante) y la vista los recibe como el "historial" del toque de Android.
 */
public final class Trail {
    private Trail() { }
    private static final ArrayList<double[]> pts = new ArrayList<>();   // x e y en pantalla, hora, presión

    public static void install() {
        Toolkit.getDefaultToolkit().getSystemEventQueue().push(new EventQueue() {
            @Override public void postEvent(AWTEvent e) {
                if (e.getID() == MouseEvent.MOUSE_DRAGGED) {
                    MouseEvent m = (MouseEvent) e;
                    synchronized (pts) {
                        if (pts.size() > 5000) pts.clear();
                        pts.add(new double[]{m.getXOnScreen(), m.getYOnScreen(), m.getWhen(), Pen.pressure()});
                    }
                } else if (e.getID() == MouseEvent.MOUSE_PRESSED) synchronized (pts) { pts.clear(); }
                super.postEvent(e);
            }
        });
    }

    /** Lo anotado hasta el evento e (y se vacía). */
    static double[][] take(MouseEvent e) {
        synchronized (pts) {
            int n = 0;
            while (n < pts.size() && pts.get(n)[2] <= e.getWhen()) n++;
            double[][] r = pts.subList(0, n).toArray(new double[0][]);
            pts.subList(0, n).clear();
            return r;
        }
    }
}
