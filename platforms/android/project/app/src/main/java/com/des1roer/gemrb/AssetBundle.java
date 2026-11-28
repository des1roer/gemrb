package com.des1roer.gemrb;

import android.content.Context;
import android.content.pm.PackageManager;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** Everything packed into the APK's assets, unpacked once per installed build. */
final class AssetBundle {
    interface Progress {
        void onProgress(long done, long total, String path);
    }

    private static final class Entry {
        final long size;
        final String path;

        Entry(long size, String path) {
            this.size = size;
            this.path = path;
        }
    }

    private AssetBundle() {}

    /** Python and its native modules must live on internal storage: shared storage is mounted noexec. */
    static File pythonHome(Context context) {
        return new File(context.getFilesDir(), "python");
    }

    static File dataRoot(Context context) {
        return context.getExternalFilesDir(null);
    }

    static File gemrbDir(Context context) {
        return new File(dataRoot(context), "gemrb");
    }

    static File gameDir(Context context) {
        return new File(dataRoot(context), "game");
    }

    static File config(Context context) {
        return new File(dataRoot(context), "GemRB.cfg");
    }

    static String configValue(Context context, String key) {
        try (BufferedReader reader = new BufferedReader(new java.io.FileReader(config(context)))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.startsWith(key + "=")) {
                    String value = line.substring(key.length() + 1).trim();
                    return value.isEmpty() ? null : value;
                }
            }
        } catch (IOException ignored) {
        }
        return null;
    }

    private static File marker(Context context) {
        return new File(context.getFilesDir(), ".bundle_installed");
    }

    private static String buildStamp(Context context) {
        try {
            return String.valueOf(context.getPackageManager().getPackageInfo(context.getPackageName(), 0).lastUpdateTime);
        } catch (PackageManager.NameNotFoundException e) {
            return "0";
        }
    }

    static boolean isInstalled(Context context) {
        File marker = marker(context);
        if (!marker.isFile() || !config(context).isFile()) return false;
        try (InputStream in = new java.io.FileInputStream(marker)) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8).trim().equals(buildStamp(context));
        } catch (IOException e) {
            return false;
        }
    }

    private static File target(Context context, String path) {
        File root = path.startsWith("python/") ? context.getFilesDir() : dataRoot(context);
        return new File(root, path);
    }

    private static List<Entry> manifest(Context context) throws IOException {
        List<Entry> entries = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(context.getAssets().open("bundle.manifest"), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                int tab = line.indexOf('\t');
                if (tab > 0) entries.add(new Entry(Long.parseLong(line.substring(0, tab)), line.substring(tab + 1)));
            }
        }
        return entries;
    }

    // Engine files are always rewritten; game files only when missing or resized, so saves survive.
    static void install(Context context, Progress progress) throws IOException {
        List<Entry> entries = manifest(context);
        List<Entry> pending = new ArrayList<>();
        long total = 0;
        for (Entry entry : entries) {
            File file = target(context, entry.path);
            boolean gameFile = entry.path.startsWith("game/");
            if (!gameFile || !file.isFile() || file.length() != entry.size) {
                pending.add(entry);
                total += entry.size;
            }
        }

        long free = dataRoot(context).getUsableSpace();
        if (free < total + 256L * 1024 * 1024) {
            throw new IOException(String.format(java.util.Locale.ROOT,
                    "Недостаточно места: нужно %.1f ГБ, свободно %.1f ГБ", total / 1e9, free / 1e9));
        }

        byte[] buffer = new byte[1 << 20];
        long done = 0;
        for (Entry entry : pending) {
            File file = target(context, entry.path);
            File parent = file.getParentFile();
            if (parent != null && !parent.isDirectory() && !parent.mkdirs()) {
                throw new IOException("Cannot create " + parent);
            }
            File part = new File(file.getPath() + ".part");
            try (InputStream in = context.getAssets().open(entry.path);
                 OutputStream out = new FileOutputStream(part)) {
                int n;
                while ((n = in.read(buffer)) > 0) {
                    out.write(buffer, 0, n);
                    done += n;
                    progress.onProgress(done, total, entry.path);
                }
            }
            if (file.exists() && !file.delete() || !part.renameTo(file)) {
                throw new IOException("Cannot write " + file);
            }
        }

        new File(context.getCacheDir(), "gemrb").mkdirs();
        if (!config(context).isFile()) writeConfig(context);
        try (OutputStream out = new FileOutputStream(marker(context))) {
            out.write(buildStamp(context).getBytes(StandardCharsets.UTF_8));
        }
    }

    private static void writeConfig(Context context) throws IOException {
        String cfg = "# Generated on first run; edit freely, it is not overwritten by updates.\n"
                + "GameType=" + BuildConfig.GAME_TYPE + "\n"
                + "GamePath=" + gameDir(context).getAbsolutePath() + "/\n"
                + "GemRBPath=" + gemrbDir(context).getAbsolutePath() + "/\n"
                + "CachePath=" + new File(context.getCacheDir(), "gemrb").getAbsolutePath() + "/\n"
                + "Width=1024\n"
                + "Height=768\n"
                + "Fullscreen=1\n"
                + "AudioDriver=openal\n"
                + "TouchInput=1\n"
                + "MouseFeedback=1\n"
                // area tiles stay black with SDL's opengles2 renderer on Adreno
                + "SDLRenderDriver=software\n";
        try (OutputStream out = new FileOutputStream(config(context))) {
            out.write(cfg.getBytes(StandardCharsets.UTF_8));
        }
    }
}
