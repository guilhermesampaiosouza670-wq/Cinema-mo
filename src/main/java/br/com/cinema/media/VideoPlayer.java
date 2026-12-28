package br.com.cinema.media;

import br.com.cinema.config.CinemaConfig;
import java.io.File;
import org.jcodec.api.FrameGrab;
import org.jcodec.common.io.NIOUtils;
import org.jcodec.common.io.SeekableByteChannel;
import org.jcodec.common.model.ColorSpace;
import org.jcodec.common.model.Picture;
import org.jcodec.scale.ColorUtil;
import org.jcodec.scale.Transform;

public class VideoPlayer {
    public static final class VideoFrame {
        public final int width;
        public final int height;
        public final int[] pixels;

        VideoFrame(int width, int height, int[] pixels) {
            this.width = width;
            this.height = height;
            this.pixels = pixels;
        }
    }

    private volatile boolean running;
    private volatile boolean paused;
    private volatile VideoFrame frame;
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
                frame = convertToFrame(picture);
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

    private VideoFrame convertToFrame(Picture source) {
        Picture cropped = source.cloneCropped();
        Transform transform = ColorUtil.getTransform(cropped.getColor(), ColorSpace.RGB);
        if (transform == null) {
            throw new IllegalArgumentException("Espaço de cores não suportado: " + cropped.getColor());
        }

        Picture rgb = Picture.create(cropped.getWidth(), cropped.getHeight(), ColorSpace.RGB);
        transform.transform(cropped, rgb);

        // JCodec RGB components are interleaved and shifted by -128.
        byte[] components = rgb.getPlaneData(0);
        int pixelCount = rgb.getWidth() * rgb.getHeight();
        if (components.length < pixelCount * 3) {
            throw new IllegalArgumentException("Quadro RGB incompleto");
        }

        int[] pixels = new int[pixelCount];
        for (int i = 0, offset = 0; i < pixelCount; i++, offset += 3) {
            int red = (components[offset] + 128) & 0xFF;
            int green = (components[offset + 1] + 128) & 0xFF;
            int blue = (components[offset + 2] + 128) & 0xFF;
            pixels[i] = 0xFF000000 | (red << 16) | (green << 8) | blue;
        }
        return new VideoFrame(rgb.getWidth(), rgb.getHeight(), pixels);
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

    public VideoFrame getFrame() {
        return frame;
    }

    public boolean isRunning() {
        return running;
    }

    public String getError() {
        return error;
    }
}
