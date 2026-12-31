package android.provider;

/** Nombres que usa la app al exportar en Android; en el PC se guarda con el diálogo de Windows. */
public final class MediaStore {
    public static final class MediaColumns { public static final String DISPLAY_NAME = "_display_name", MIME_TYPE = "mime_type"; }
    public static final class Images { public static final class Media { public static final android.net.Uri EXTERNAL_CONTENT_URI = android.net.Uri.parse("content://media/external/images/media"); } }
}
