package android.os;

import java.io.File;

public class Environment {
    public static final String DIRECTORY_PICTURES = "Pictures", DIRECTORY_DOWNLOADS = "Downloads";
    public static File getExternalStoragePublicDirectory(String t) { return new File(System.getProperty("user.home"), t); }
}
