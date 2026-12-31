package android.content;

public class ContentValues {
    final java.util.HashMap<String, Object> m = new java.util.HashMap<>();
    public void put(String k, String v) { m.put(k, v); }
    public void put(String k, Integer v) { m.put(k, v); }
    public String getAsString(String k) { Object o = m.get(k); return o == null ? null : o.toString(); }
}
