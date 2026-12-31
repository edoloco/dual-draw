package android.view;

/** Toque sintetizado desde el mouse (o dos "dedos" para zoom y desplazamiento). */
public final class MotionEvent {
    public static final int ACTION_DOWN = 0, ACTION_UP = 1, ACTION_MOVE = 2, ACTION_CANCEL = 3, ACTION_OUTSIDE = 4,
            ACTION_POINTER_DOWN = 5, ACTION_POINTER_UP = 6, ACTION_HOVER_MOVE = 7, ACTION_SCROLL = 8, ACTION_HOVER_ENTER = 9, ACTION_HOVER_EXIT = 10, ACTION_MASK = 0xFF;
    public static final int TOOL_TYPE_UNKNOWN = 0, TOOL_TYPE_FINGER = 1, TOOL_TYPE_STYLUS = 2, TOOL_TYPE_MOUSE = 3, TOOL_TYPE_ERASER = 4, BUTTON_STYLUS_PRIMARY = 32;

    private final int action;
    private float[] xs, ys, rx, ry;
    private final long downTime;
    private long eventTime;
    private final int tool;
    private float pressure;
    /** Puntos anteriores al actual: {x, y, presión, hora}. */
    private final java.util.ArrayList<double[]> old = new java.util.ArrayList<>();

    public static final class PointerProperties { public int id, toolType; }
    public static final class PointerCoords { public float x, y, pressure, size; }
    /** Un toque de un dedo (o lápiz) con varios puntos: addBatch agrega los siguientes. */
    public static MotionEvent obtain(long down, long time, int action, int n, PointerProperties[] pp, PointerCoords[] pc, int meta, int buttons,
                                     float xp, float yp, int dev, int edge, int source, int flags) {
        return new MotionEvent(action, new float[]{pc[0].x}, new float[]{pc[0].y}, new float[]{pc[0].x}, new float[]{pc[0].y}, down, time, pp[0].toolType, pc[0].pressure);
    }
    public void addBatch(long time, PointerCoords[] pc, int meta) {
        old.add(new double[]{xs[0], ys[0], pressure, eventTime});
        xs = rx = new float[]{pc[0].x}; ys = ry = new float[]{pc[0].y};
        pressure = pc[0].pressure; eventTime = time;
    }
    void raw(float x, float y) { rx = new float[]{x}; ry = new float[]{y}; }
    public float getHistoricalX(int p, int i) { return (float) old.get(i)[0]; }
    public float getHistoricalY(int p, int i) { return (float) old.get(i)[1]; }
    public float getHistoricalPressure(int p, int i) { return (float) old.get(i)[2]; }
    public long getHistoricalEventTime(int i) { return (long) old.get(i)[3]; }
    public int findPointerIndex(int id) { return id < xs.length ? id : -1; }
    public int getSource() { return tool == TOOL_TYPE_STYLUS || tool == TOOL_TYPE_ERASER ? InputDevice.SOURCE_STYLUS : InputDevice.SOURCE_MOUSE; }

    public MotionEvent(int action, float[] xs, float[] ys, float[] rx, float[] ry, long downTime, long eventTime, int tool) {
        this(action, xs, ys, rx, ry, downTime, eventTime, tool, 1);
    }

    public MotionEvent(int action, float[] xs, float[] ys, float[] rx, float[] ry, long downTime, long eventTime, int tool, float pressure) {
        this.action = action; this.xs = xs; this.ys = ys; this.rx = rx; this.ry = ry;
        this.downTime = downTime; this.eventTime = eventTime; this.tool = tool; this.pressure = pressure;
    }
    public static MotionEvent obtain(long downTime, long eventTime, int action, float x, float y, int meta) {
        return new MotionEvent(action, new float[]{x}, new float[]{y}, new float[]{x}, new float[]{y}, downTime, eventTime, TOOL_TYPE_MOUSE);
    }

    public int getAction() { return action; }
    public int getActionMasked() { return action & ACTION_MASK; }
    public int getActionIndex() { return 0; }
    public int getPointerCount() { return xs.length; }
    public int getPointerId(int i) { return i; }
    public float getX() { return xs[0]; }
    public float getY() { return ys[0]; }
    public float getX(int i) { return xs[i]; }
    public float getY(int i) { return ys[i]; }
    public float getRawX() { return rx[0]; }
    public float getRawY() { return ry[0]; }
    public long getDownTime() { return downTime; }
    public long getEventTime() { return eventTime; }
    public int getToolType(int i) { return tool; }
    public float getTouchMajor() { return 1; }
    public float getTouchMajor(int i) { return 1; }
    public float getPressure() { return pressure; }
    public float getPressure(int i) { return i == 0 ? pressure : 1; }
    public float getSize() { return 0; }
    public int getButtonState() { return 1; }
    public int getHistorySize() { return old.size(); }
    public void recycle() { }
}
