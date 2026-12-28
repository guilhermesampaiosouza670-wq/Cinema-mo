package br.com.cinema.config;

import java.io.File;
import net.minecraftforge.common.config.Configuration;

public final class CinemaConfig {
    public static int maxVideoMB = 100;
    public static int maxAudioMB = 20;
    public static int maxVideos = 20;
    public static int maxAudioTracks = 50;
    public static int maxLibraryMB = 500;
    public static int maxVideoWidth = 1280;
    public static int maxVideoHeight = 720;
    public static int videoFps = 15;

    private static Configuration config;

    private CinemaConfig() {
    }

    public static void load(File configDirectory) {
        File file = new File(configDirectory, "cinema.cfg");
        config = new Configuration(file);
        config.load();

        String category = "library";
        maxVideoMB = clamp(config.getInt("maxVideoMB", category, 100, 1, 2048,
                "Maximum MP4 file size in MiB."));
        maxAudioMB = clamp(config.getInt("maxAudioMB", category, 20, 1, 512,
                "Maximum MP3 file size in MiB."));
        maxVideos = clamp(config.getInt("maxVideos", category, 20, 1, 500,
                "Maximum number of videos shown in the library."));
        maxAudioTracks = clamp(config.getInt("maxAudioTracks", category, 50, 1, 1000,
                "Maximum number of audio tracks shown in the library."));
        maxLibraryMB = clamp(config.getInt("maxLibraryMB", category, 500, 10, 8192,
                "Combined size limit for the Cinema folder in MiB."));
        maxVideoWidth = clamp(config.getInt("maxVideoWidth", "video", 1280, 160, 3840,
                "Maximum recommended video width."));
        maxVideoHeight = clamp(config.getInt("maxVideoHeight", "video", 720, 120, 2160,
                "Maximum recommended video height."));
        videoFps = clamp(config.getInt("videoFps", "video", 15, 1, 30,
                "Target playback frame rate. Lower values help slower devices."));

        if (config.hasChanged()) {
            config.save();
        }
    }

    private static int clamp(int value) {
        return Math.max(1, value);
    }
}
