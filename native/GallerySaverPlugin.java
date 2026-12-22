package com.clipforge.studio;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;
import android.util.Base64;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import java.io.OutputStream;

@CapacitorPlugin(name = "GallerySaver")
public class GallerySaverPlugin extends Plugin {
    private Uri uri;
    private OutputStream out;

    @PluginMethod
    public void start(PluginCall call) {
        if (Build.VERSION.SDK_INT < 29) { call.reject("Needs Android 10 or newer"); return; }
        try {
            ContentValues v = new ContentValues();
            v.put(MediaStore.Video.Media.DISPLAY_NAME, call.getString("name", "clipforge.mp4"));
            v.put(MediaStore.Video.Media.MIME_TYPE, call.getString("mime", "video/mp4"));
            v.put(MediaStore.Video.Media.RELATIVE_PATH, "Movies/ClipForge");
            v.put(MediaStore.Video.Media.IS_PENDING, 1);
            ContentResolver r = getContext().getContentResolver();
            uri = r.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, v);
            out = r.openOutputStream(uri);
            call.resolve();
        } catch (Exception e) { call.reject(e.getMessage()); }
    }

    @PluginMethod
    public void append(PluginCall call) {
        try { out.write(Base64.decode(call.getString("data"), Base64.DEFAULT)); call.resolve(); }
        catch (Exception e) { call.reject(e.getMessage()); }
    }

    @PluginMethod
    public void finish(PluginCall call) {
        try {
            out.close();
            ContentValues v = new ContentValues();
            v.put(MediaStore.Video.Media.IS_PENDING, 0);
            getContext().getContentResolver().update(uri, v, null, null);
            call.resolve();
        } catch (Exception e) { call.reject(e.getMessage()); }
    }
}
