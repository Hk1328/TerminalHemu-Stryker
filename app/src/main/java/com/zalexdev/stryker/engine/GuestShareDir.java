package com.zalexdev.stryker.engine;

import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Environment;

import java.io.File;

final class GuestShareDir {

    private GuestShareDir() {}

    static File resolve(Context context) {
        if (hasStorageAccess(context)) {
            File shared = new File(Environment.getExternalStorageDirectory(), "Stryker");
            if ((shared.isDirectory() || shared.mkdirs()) && shared.canWrite()) {
                return withSubdirs(shared);
            }
        }
        File external = context.getExternalFilesDir(null);
        if (external == null) return null;
        File shared = new File(external, "Stryker");
        return (shared.isDirectory() || shared.mkdirs()) ? withSubdirs(shared) : null;
    }

    private static boolean hasStorageAccess(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            try {
                return Environment.isExternalStorageManager();
            } catch (Throwable ignored) {
                return false;
            }
        }
        try {
            return context.checkSelfPermission(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    == PackageManager.PERMISSION_GRANTED;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static File withSubdirs(File base) {
        new File(base, "hs").mkdirs();
        new File(base, "captured").mkdirs();
        new File(base, "reports").mkdirs();
        return base;
    }
}
