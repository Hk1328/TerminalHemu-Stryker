package com.zalexdev.stryker.ota;

import android.content.Context;

public final class UmlDownloader {

    private UmlDownloader() {}

    public static RemoteManifest.Asset resolve(Context context) {
        RemoteManifest manifest = ManifestService.fetch(context);
        if (manifest != null && manifest.rootless != null
                && manifest.rootless.rootfs != null
                && manifest.rootless.rootfs.isUsable()) {
            return manifest.rootless.rootfs;
        }
        return new RemoteManifest.Asset(StrykerEndpoints.FALLBACK_UML_ROOTFS, "", 0);
    }
}
