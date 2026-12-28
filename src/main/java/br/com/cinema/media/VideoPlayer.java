package br.com.cinema.media;

import br.com.cinema.config.CinemaConfig;
import java.awt.image.BufferedImage;
import java.io.File;
import org.jcodec.api.FrameGrab;
import org.jcodec.common.io.NIOUtils;
import org.jcodec.common.io.SeekableByteChannel;
import org.jcodec.common.model.Picture;
import org.jcodec.scale.AWTUtil;

public class VideoPlayer {
    private volatile boolean running;
    private volatile boolean paused;
    private volatile BufferedImage frame;
    private volatile String error = "";
    private volatile long generation;
    private Thread worker;

    public synchronized void play(final File file) {
        stop();
        final long playGeneration = generation;
        frame = null;
        error = "";
        running = true;
        paused = false;
        worker = new Thread(new Runnable() {
            @Override
            public void run() {
                decode(file, playGeneration);
            }
        }, "Cinema-MP4-Decoder");
        worker.setDaemon(true);
        worker.start();
    }

    private void decode(File file, long playGeneration) {
        SeekableByteChannel channel = null;
        try {
            channel = NIOUtils.readableChannel(file);
            FrameGrab grab = FrameGrab.createFrameGrab(channel);
            long frameDelay = Math.max(1L, 1000L / Math.max(1, CinemaConfig.videoFps));

            while (running && generation == playGeneration) {
                while (paused && running && generation == playGeneration) {
                    Thread.sleep(50L);
                }
                if (!running || generation != playGeneration) {
                    break;
                }
                long started = System.currentTimeMillis();
                Picture picture = grab.getNativeFrame();
                if (picture == null) {
                    break;
                }
                if (picture.getWidth() > CinemaConfig.maxVideoWidth
                        || picture.getHeight() > CinemaConfig.maxVideoHeight) {
                    error = "Vídeo acima da resolução permitida: "
                            + picture.getWidth() + "x" + picture.getHeight();
                    break;
                }
                frame = AWTUtil.toBufferedImage(picture);
                long remaining = frameDelay - (System.currentTimeMillis() - started);
                if (remaining > 0L) {
                    Thread.sleep(remaining);
                }
            }
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        } catch (Throwable ex) {
            if (generation == playGeneration) {
                error = "Não foi possível decodificar este MP4: " + ex.getClass().getSimpleName();
            }
        } finally {
            NIOUtils.closeQuietly(channel);
            if (generation == playGeneration) {
                running = false;
            }
        }
    }

    public synchronized void togglePause() {
        paused = !paused;
    }

    public synchronized void stop() {
        generation++;
        running = false;
        paused = false;
        if (worker != null) {
            worker.interrupt();
            worker = null;
        }
        frame = null;
    }

    public BufferedImage getFrame() {
        return frame;
    }

    public boolean isRunning() {
        return running;
    }

    public String getError() {
        return error;
    }
}
