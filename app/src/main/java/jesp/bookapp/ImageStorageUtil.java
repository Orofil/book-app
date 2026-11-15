package jesp.bookapp;

import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Environment;
import android.provider.MediaStore;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Utility class for storing book cover images.
 */
public class ImageStorageUtil {

    /** The name of the folder for this app inside the device's pictures folder. */
    private static final String APP_FOLDER = "MyBooks";

    /** Required empty constructor. */
    private ImageStorageUtil() {}

    /** Image location with a write URI and a display URI. */
    public static class Destination {
        /** URI for a camera intent or output stream. */
        public final Uri writeUri;
        /** URI for the displayed image, saved to the database. */
        public final String displayUriString;

        Destination(Uri writeUri, String displayUriString) {
            this.writeUri = writeUri;
            this.displayUriString = displayUriString;
        }
    }

    /** Returns the name for a new image using the current timestamp. */
    public static String newFileName() {
        return "IMG_" + System.currentTimeMillis() + ".jpg";
    }

    /** Creates an empty destination file for an image in the device's pictures folder. */
    public static Destination createImageDestination(Context context, String fileName) {
        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.DISPLAY_NAME, fileName);
        values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
        values.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + File.separator + APP_FOLDER);
        Uri uri = context.getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
        return new Destination(uri, uri == null ? null : uri.toString());
    }

    /**
     * Copies the given image (from {@code sourceUri}) into the app's own pictures folder.
     * @return Resulting display URI.
     */
    public static String copyToPictures(Context context, Uri sourceUri, String fileName) {
        Destination destination = createImageDestination(context, fileName);
        if (destination.writeUri == null) {
            return null;
        }
        try (InputStream in = context.getContentResolver().openInputStream(sourceUri);
             OutputStream out = context.getContentResolver().openOutputStream(destination.writeUri)) {
            if (in == null || out == null) {
                return null;
            }
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
        } catch (IOException e) {
            return null;
        }
        return destination.displayUriString;
    }
}
