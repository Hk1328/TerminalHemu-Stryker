package com.zalexdev.stryker.engine;

import android.content.Context;

import com.zalexdev.stryker.utils.Core;

import java.io.File;
import java.util.ArrayList;
import com.stryker.terminal.bridge.StrykerLog;

public final class GuestCore {

    public static final String ASSET = GuestCorePackage.ASSET;
    public static final String MARKER = "/CORE/PixieWps/pixie.py";
    public static final String VERSION_FILE = "/CORE/.version";
    public static final String VERSION = "7";

    private static final String TAG = "GuestCore";
    private static final String STAGED_NAME = "stryker-core.tar";

    private GuestCore() {
    }

    public static boolean ensure(Core core) {
        if (core == null) return false;
        if (core.isRootless()) return ensureGuest(core);
        return ensureChroot(core);
    }

    public static boolean deploy(Core core) {
        if (core == null) return false;
        if (core.isRootless()) return deployGuest(core);
        return deployChroot(core);
    }

    private static boolean ensureGuest(Core core) {
        GuestEngine engine = core.guest();
        if (!engine.isReady() && !engine.startBlocking(null)) return false;
        for (String line : GuestExec.run("[ -f " + MARKER + " ] && cat " + VERSION_FILE
                + " 2>/dev/null || echo __NO__")) {
            if (line != null && VERSION.equals(line.trim())) return true;
        }
        return deployGuest(core);
    }

    private static boolean deployGuest(Core core) {
        try {
            GuestEngine engine = core.guest();
            if (!engine.isReady() && !engine.startBlocking(null)) return false;
            File share = engine.shareDir();
            if (share == null) return false;
            File staged = new File(share, ".stryker-guest-core.tar");
            GuestCorePackage.extractTo(core.context, staged);
            String path = engine.guestSharePath() + "/.stryker-guest-core.tar";
            ArrayList<String> result = GuestExec.run("tar xf " + path + " -C / 2>&1; "
                    + "chmod 0755 /usr/local/sbin/stryker-ptyd "
                    + "/usr/local/sbin/stryker-agentd 2>/dev/null; "
                    + "if [ -s /usr/local/sbin/stryker-agentd ] && [ -x "
                    + "/usr/local/sbin/stryker-agentd ] && [ -f " + MARKER
                    + " ]; then echo __DEPLOYED__; else echo __FAIL__; fi");
            staged.delete();
            boolean deployed = false;
            for (String line : result) {
                if (line != null && line.trim().equals("__DEPLOYED__")) deployed = true;
            }
            if (deployed) {
                GuestExec.run("(systemctl restart stryker-agent.service >/dev/null 2>&1 "
                        + "|| (pkill -f stryker-agentd >/dev/null 2>&1; "
                        + "setsid /usr/local/sbin/stryker-agentd >/dev/null 2>&1 &)) &");
            }
            return deployed;
        } catch (Exception e) {
            StrykerLog.w(TAG, "guest core deployment failed: " + e.getMessage());
            return false;
        }
    }

    private static boolean ensureChroot(Core core) {
        if (core.checkFile(Core.CHROOT_ROOT + MARKER)
                && VERSION.equals(readVersion(core))) {
            return true;
        }
        return deployChroot(core);
    }

    private static String readVersion(Core core) {
        for (String l : core.customCommand("cat " + Core.CHROOT_ROOT + VERSION_FILE
                + " 2>/dev/null", true)) {
            if (l != null && !l.trim().isEmpty()) return l.trim();
        }
        return "";
    }

    private static boolean deployChroot(Core core) {
        Context ctx = core.context;
        if (ctx == null) return false;
        File staged = new File(ctx.getFilesDir(), STAGED_NAME);
        try {
            GuestCorePackage.extractTo(ctx, staged);
        } catch (Exception e) {
            StrykerLog.w(TAG, "staging failed: " + e.getMessage());
            staged.delete();
            return false;
        }
        core.customCommand("mkdir -p " + Core.CHROOT_ROOT);
        core.customCommand(Core.BUSYBOX + "tar xf " + staged.getAbsolutePath()
                + " -C " + Core.CHROOT_ROOT);
        core.customCommand("chmod -R 0755 " + Core.CHROOT_ROOT + "/CORE "
                + Core.CHROOT_ROOT + "/exploits");
        staged.delete();
        return core.checkFile(Core.CHROOT_ROOT + MARKER);
    }
}
