package com.hirusha.solemate.utils;

import android.content.Context;
import android.util.AtomicFile;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/** Stores a seller's unfinished product form in app-private internal storage. */
public final class ProductDraftStore {

    private final AtomicFile file;

    public ProductDraftStore(Context context, String userId) {
        File draftFile = new File(context.getFilesDir(), "product_draft_" + safeId(userId) + ".json");
        file = new AtomicFile(draftFile);
    }

    public JSONObject load() {
        try (FileInputStream input = file.openRead()) {
            byte[] bytes = new byte[input.available()];
            int offset = 0;
            while (offset < bytes.length) {
                int count = input.read(bytes, offset, bytes.length - offset);
                if (count < 0) break;
                offset += count;
            }
            return new JSONObject(new String(bytes, 0, offset, StandardCharsets.UTF_8));
        } catch (IOException | JSONException e) {
            return new JSONObject();
        }
    }

    public void save(JSONObject draft) throws IOException {
        FileOutputStream output = null;
        try {
            output = file.startWrite();
            output.write(draft.toString().getBytes(StandardCharsets.UTF_8));
            file.finishWrite(output);
        } catch (IOException e) {
            if (output != null) file.failWrite(output);
            throw e;
        }
    }

    public void clear() {
        file.delete();
    }

    private static String safeId(String userId) {
        String value = userId == null ? "" : userId;
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(digest.length * 2);
            for (byte b : digest) hex.append(String.format("%02x", b));
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            return Integer.toHexString(value.hashCode());
        }
    }
}
