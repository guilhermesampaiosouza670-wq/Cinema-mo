package br.com.cinema.media;

import java.awt.image.BufferedImage;
import java.io.File;

public final class CinemaPlayback {
    private static final VideoPlayer VIDEO = new VideoPlayer();
    private static final Mp3Player AUDIO = new Mp3Player();

    private CinemaPlayback() {
    }

    public static synchronized void playVideo(File file) {
        AUDIO.stop();
        VIDEO.play(file);
    }

    public static synchronized void playAudio(File file) {
        VIDEO.stop();
        AUDIO.play(file);
    }

    public static synchronized void stop() {
        VIDEO.stop();
        AUDIO.stop();
    }

    public static synchronized void togglePause() {
        if (VIDEO.isRunning()) {
            VIDEO.togglePause();
        } else {
            AUDIO.togglePause();
        }
    }

    public static synchronized void update() {
        AUDIO.update();
    }

    public static BufferedImage getVideoFrame() {
        return VIDEO.getFrame();
    }

    public static String getStatus() {
        if (!VIDEO.getError().isEmpty()) {
            return VIDEO.getError();
        }
        if (!AUDIO.getError().isEmpty()) {
            return AUDIO.getError();
        }
        if (VIDEO.isRunning()) {
            return "Reproduzindo vídeo";
        }
        if (AUDIO.isActive()) {
            return "Reproduzindo áudio";
        }
        return "Pronto para reproduzir";
    }
}
