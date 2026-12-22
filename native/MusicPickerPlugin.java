package com.clipforge.studio;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import androidx.activity.result.ActivityResult;
import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.ActivityCallback;
import com.getcapacitor.annotation.CapacitorPlugin;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

@CapacitorPlugin(name = "MusicPicker")
public class MusicPickerPlugin extends Plugin {

    @PluginMethod
    public void pick(PluginCall call) {
        Intent music = new Intent(Intent.ACTION_PICK, MediaStore.Audio.Media.EXTERNAL_CONTENT_URI);
        music.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        try {
            startActivityForResult(call, music, "picked");
        } catch (ActivityNotFoundException e) {
            // No music app can pick songs: fall back to the system audio chooser
            Intent any = new Intent(Intent.ACTION_GET_CONTENT);
            any.setType("audio/*");
            any.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
            startActivityForResult(call, Intent.createChooser(any, "Choose music"), "picked");
        }
    }

    @ActivityCallback
    private void picked(PluginCall call, ActivityResult result) {
        if (call == null) return;
        Intent data = result.getData();
        List<Uri> uris = new ArrayList<>();
        if (result.getResultCode() == Activity.RESULT_OK && data != null) {
            ClipData clip = data.getClipData();
            if (clip != null) {
                for (int i = 0; i < clip.getItemCount(); i++) uris.add(clip.getItemAt(i).getUri());
            } else if (data.getData() != null) {
                uris.add(data.getData());
            }
        }
        JSArray files = new JSArray();
        try {
            for (int n = 0; n < uris.size(); n++) {
                Uri uri = uris.get(n);
                String name = "song" + (n + 1);
                try (Cursor c = getContext().getContentResolver().query(uri, new String[] { OpenableColumns.DISPLAY_NAME }, null, null, null)) {
                    if (c != null && c.moveToFirst() && c.getString(0) != null) name = c.getString(0);
                }
                File out = new File(getContext().getCacheDir(), "pick_" + System.currentTimeMillis() + "_" + n);
                try (InputStream in = getContext().getContentResolver().openInputStream(uri); OutputStream os = new FileOutputStream(out)) {
                    byte[] buffer = new byte[65536];
                    int read;
                    while ((read = in.read(buffer)) > 0) os.write(buffer, 0, read);
                }
                String type = getContext().getContentResolver().getType(uri);
                JSObject file = new JSObject();
                file.put("path", out.getAbsolutePath());
                file.put("name", name);
                file.put("mimeType", type != null && type.startsWith("audio/") ? type : "audio/mpeg");
                files.put(file);
            }
        } catch (Exception e) {
            call.reject("Could not read the song: " + e.getMessage());
            return;
        }
        JSObject response = new JSObject();
        response.put("files", files);
        call.resolve(response);
    }
}
