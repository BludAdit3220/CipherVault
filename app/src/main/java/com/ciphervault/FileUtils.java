package com.ciphervault;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;

/**
 * FileUtils - Handles writing output files to the Downloads folder
 * Supports both Android Q+ (MediaStore API) and older versions.
 */
public class FileUtils {

    /**
     * Write bytes to the Downloads folder.
     * @param context  App context
     * @param data     Bytes to write
     * @param filename Output filename
     * @return Uri of created file, or null on failure
     */
    public static Uri writeToDownloads(Context context, byte[] data, String filename) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                return writeToDownloadsQ(context, data, filename);
            } else {
                return writeToDownloadsLegacy(data, filename);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private static Uri writeToDownloadsQ(Context context, byte[] data, String filename)
            throws Exception {
        ContentValues values = new ContentValues();
        values.put(MediaStore.Downloads.DISPLAY_NAME, filename);
        values.put(MediaStore.Downloads.MIME_TYPE, "application/octet-stream");
        values.put(MediaStore.Downloads.IS_PENDING, 1);

        ContentResolver resolver = context.getContentResolver();
        Uri collection = MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY);
        Uri itemUri = resolver.insert(collection, values);

        if (itemUri == null) throw new Exception("MediaStore insert returned null URI");

        try (OutputStream os = resolver.openOutputStream(itemUri)) {
            if (os == null) throw new Exception("Could not open output stream");
            os.write(data);
        }

        values.clear();
        values.put(MediaStore.Downloads.IS_PENDING, 0);
        resolver.update(itemUri, values, null, null);

        return itemUri;
    }

    private static Uri writeToDownloadsLegacy(byte[] data, String filename) throws Exception {
        File downloads = Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_DOWNLOADS);
        if (!downloads.exists()) downloads.mkdirs();

        File outFile = new File(downloads, filename);
        try (FileOutputStream fos = new FileOutputStream(outFile)) {
            fos.write(data);
        }
        return Uri.fromFile(outFile);
    }
}
