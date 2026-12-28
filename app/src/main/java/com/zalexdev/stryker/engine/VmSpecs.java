package com.zalexdev.stryker.engine;

import android.content.Context;
import android.os.StatFs;

import com.zalexdev.stryker.utils.Core;

import java.io.File;

public final class VmSpecs {

    private VmSpecs() {}

    public static final String K_CPUS = "rootless_cpus";
    public static final long GB = 1024L * 1024L * 1024L;
    public static final long DISK_RESERVE_BYTES = 2L * GB;

    public static final int DEFAULT_CPUS = 4;
    public static final int MIN_DISK_GB = 8;
    public static final int MAX_DISK_GB = 1024;

    public static int deviceCores() {
        return Math.max(1, Runtime.getRuntime().availableProcessors());
    }

    public static long internalFreeBytes(Context context) {
        try {
            return new StatFs(context.getFilesDir().getAbsolutePath()).getAvailableBytes();
        } catch (Throwable ignored) {
            return 0;
        }
    }

    public static long currentDiskBytes(Context context) {
        File image = RootlessPaths.rootfs(context);
        return image.exists() ? image.length() : 0;
    }

    public static long diskAllocatedBytes(Context context) {
        File image = RootlessPaths.rootfs(context);
        if (!image.exists()) return 0;
        try {
            return android.system.Os.stat(image.getAbsolutePath()).st_blocks * 512L;
        } catch (Throwable ignored) {
            return image.length();
        }
    }

    public static long fittingDiskBytes(Context context) {
        long allocated = diskAllocatedBytes(context);
        long free = internalFreeBytes(context);
        long headroom = Math.max(0L, free - DISK_RESERVE_BYTES);
        long fitting = ((allocated + headroom) / GB) * GB;
        return Math.min((long) MAX_DISK_GB * GB,
                Math.max((long) MIN_DISK_GB * GB, fitting));
    }

    public static long autoDiskTargetBytes(Context context) {
        return Math.min((long) MAX_DISK_GB * GB,
                Math.max(currentDiskBytes(context), fittingDiskBytes(context)));
    }

    public static int recommendedCpus() {
        return Math.min(DEFAULT_CPUS, deviceCores());
    }

    public static int effectiveCpus(Context context, Core core) {
        int value = core.getInt(K_CPUS, 0);
        return clamp(value <= 0 ? recommendedCpus() : value, 1, deviceCores());
    }

    public static String humanBytes(long bytes) {
        if (bytes >= GB) return String.format(java.util.Locale.US, "%.1f GB", bytes / (double) GB);
        if (bytes >= 1024L * 1024L) return String.format(java.util.Locale.US, "%.0f MB",
                bytes / (1024d * 1024d));
        return bytes + " B";
    }

    public static int clamp(int value, int lower, int upper) {
        return value < lower ? lower : Math.min(value, upper);
    }
}
