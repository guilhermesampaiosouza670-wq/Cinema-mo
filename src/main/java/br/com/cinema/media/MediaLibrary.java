package br.com.cinema.media;

import br.com.cinema.config.CinemaConfig;
import java.io.File;
import java.io.FilenameFilter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.Minecraft;

public final class MediaLibrary {
    private static File root;
    private static File videos;
    private static File music;

    private MediaLibrary() {
    }

    public static synchronized void ensureFolders() {
        if (root == null) {
            root = new File(Minecraft.getMinecraft().gameDir, "Cinema");
            videos = new File(root, "videos");
            music = new File(root, "music");
        }
        if (!videos.exists()) {
            videos.mkdirs();
        }
        if (!music.exists()) {
            music.mkdirs();
        }
    }

    public static File getRoot() {
        ensureFolders();
        return root;
    }

    public static List<File> getVideos() {
        return scan(videos, ".mp4", CinemaConfig.maxVideoMB, CinemaConfig.maxVideos);
    }

    public static List<File> getMusic() {
        return scan(music, ".mp3", CinemaConfig.maxAudioMB, CinemaConfig.maxAudioTracks);
    }

    private static List<File> scan(File folder, final String extension, int sizeLimitMB, int countLimit) {
        ensureFolders();
        File[] found = folder.listFiles(new FilenameFilter() {
            @Override
            public boolean accept(File dir, String name) {
                return name.toLowerCase(java.util.Locale.ROOT).endsWith(extension);
            }
        });
        if (found == null || found.length == 0) {
            return Collections.emptyList();
        }
        Arrays.sort(found, (a, b) -> a.getName().compareToIgnoreCase(b.getName()));

        List<File> result = new ArrayList<File>();
        long totalLimit = CinemaConfig.maxLibraryMB * 1024L * 1024L;
        long total = 0L;
        for (File f : allMediaFiles()) {
            if (f.isFile()) {
                total += Math.max(0L, f.length());
            }
        }
        if (total > totalLimit) {
            return result;
        }

        long perFileLimit = sizeLimitMB * 1024L * 1024L;
        for (File f : found) {
            try {
                String canonical = f.getCanonicalPath();
                String base = folder.getCanonicalPath() + File.separator;
                if (!canonical.startsWith(base) || !f.isFile() || !f.canRead()) {
                    continue;
                }
                if (f.length() <= 0 || f.length() > perFileLimit) {
                    continue;
                }
                result.add(f);
                if (result.size() >= countLimit) {
                    break;
                }
            } catch (Exception ignored) {
            }
        }
        return result;
    }

    private static List<File> allMediaFiles() {
        List<File> all = new ArrayList<File>();
        File[] a = videos.listFiles();
        File[] b = music.listFiles();
        if (a != null) {
            all.addAll(Arrays.asList(a));
        }
        if (b != null) {
            all.addAll(Arrays.asList(b));
        }
        return all;
    }

    public static long getTotalBytes() {
        ensureFolders();
        long total = 0L;
        for (File f : allMediaFiles()) {
            if (f.isFile()) {
                total += f.length();
            }
        }
        return total;
    }
}
