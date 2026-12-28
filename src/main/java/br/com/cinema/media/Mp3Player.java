package br.com.cinema.media;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.IntBuffer;
import java.nio.ShortBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;
import javazoom.jl.decoder.Bitstream;
import javazoom.jl.decoder.Decoder;
import javazoom.jl.decoder.Header;
import javazoom.jl.decoder.SampleBuffer;
import org.lwjgl.BufferUtils;
import org.lwjgl.openal.AL10;

public class Mp3Player {
    private static final class PcmChunk {
        final short[] samples;
        final int sampleRate;
        final int channels;

        PcmChunk(short[] samples, int sampleRate, int channels) {
            this.samples = samples;
            this.sampleRate = sampleRate;
            this.channels = channels;
        }
    }

    private final BlockingQueue<PcmChunk> ready = new ArrayBlockingQueue<PcmChunk>(8);
    private final List<Integer> buffers = new ArrayList<Integer>();
    private volatile boolean stopping;
    private volatile boolean paused;
    private volatile boolean decoding;
    private volatile String error = "";
    private volatile long generation;
    private Thread decoderThread;
    private int source;

    public synchronized void play(final File file) {
        stop();
        ready.clear();
        error = "";
        stopping = false;
        paused = false;
        decoding = true;
        final long playGeneration = ++generation;
        decoderThread = new Thread(new Runnable() {
            @Override
            public void run() {
                decode(file, playGeneration);
            }
        }, "Cinema-MP3-Decoder");
        decoderThread.setDaemon(true);
        decoderThread.start();
    }

    private void decode(File file, long playGeneration) {
        Bitstream bitstream = null;
        short[] chunk = null;
        int position = 0;
        int rate = 0;
        int channels = 0;
        try {
            InputStream input = new BufferedInputStream(new FileInputStream(file));
            bitstream = new Bitstream(input);
            Decoder decoder = new Decoder();
            Header header;
            while (!stopping && generation == playGeneration
                    && (header = bitstream.readFrame()) != null) {
                SampleBuffer sampleBuffer = (SampleBuffer) decoder.decodeFrame(header, bitstream);
                short[] samples = sampleBuffer.getBuffer();
                int sampleCount = sampleBuffer.getBufferLength();
                int sampleRate = sampleBuffer.getSampleFrequency();
                int sampleChannels = sampleBuffer.getChannelCount();
                if (chunk == null || sampleRate != rate || sampleChannels != channels) {
                    if (position > 0) {
                        offer(new PcmChunk(copyOf(chunk, position), rate, channels), playGeneration);
                    }
                    rate = sampleRate;
                    channels = sampleChannels;
                    chunk = new short[Math.max(4096, rate * channels / 2)];
                    position = 0;
                }
                int offset = 0;
                while (offset < sampleCount && !stopping && generation == playGeneration) {
                    int amount = Math.min(sampleCount - offset, chunk.length - position);
                    System.arraycopy(samples, offset, chunk, position, amount);
                    offset += amount;
                    position += amount;
                    if (position == chunk.length) {
                        offer(new PcmChunk(chunk, rate, channels), playGeneration);
                        chunk = new short[Math.max(4096, rate * channels / 2)];
                        position = 0;
                    }
                }
                bitstream.closeFrame();
            }
            if (position > 0 && !stopping && generation == playGeneration) {
                offer(new PcmChunk(copyOf(chunk, position), rate, channels), playGeneration);
            }
        } catch (Throwable ex) {
            if (!stopping && generation == playGeneration) {
                error = "Falha ao decodificar MP3: " + ex.getClass().getSimpleName();
            }
        } finally {
            if (generation == playGeneration) {
                decoding = false;
            }
            if (bitstream != null) {
                try {
                    bitstream.close();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private short[] copyOf(short[] source, int length) {
        short[] copy = new short[length];
        System.arraycopy(source, 0, copy, 0, length);
        return copy;
    }

    private void offer(PcmChunk chunk, long playGeneration) throws InterruptedException {
        while (!stopping && generation == playGeneration
                && !ready.offer(chunk, 200L, TimeUnit.MILLISECONDS)) {
            // Back-pressure keeps decoded audio memory bounded.
        }
    }

    public synchronized void update() {
        try {
            if (source == 0) {
                source = AL10.alGenSources();
            }

            int processed = AL10.alGetSourcei(source, AL10.AL_BUFFERS_PROCESSED);
            if (processed > 0) {
                IntBuffer old = BufferUtils.createIntBuffer(processed);
                AL10.alSourceUnqueueBuffers(source, old);
                for (int i = 0; i < old.limit(); i++) {
                    int id = old.get(i);
                    AL10.alDeleteBuffers(id);
                    buffers.remove(Integer.valueOf(id));
                }
            }

            while (buffers.size() < 4) {
                PcmChunk chunk = ready.poll();
                if (chunk == null) {
                    break;
                }
                int id = AL10.alGenBuffers();
                ShortBuffer data = BufferUtils.createShortBuffer(chunk.samples.length);
                data.put(chunk.samples);
                data.flip();
                int format = chunk.channels == 1 ? AL10.AL_FORMAT_MONO16 : AL10.AL_FORMAT_STEREO16;
                AL10.alBufferData(id, format, data, chunk.sampleRate);
                IntBuffer queue = BufferUtils.createIntBuffer(1);
                queue.put(0, id);
                queue.position(0).limit(1);
                AL10.alSourceQueueBuffers(source, queue);
                buffers.add(id);
            }

            int state = AL10.alGetSourcei(source, AL10.AL_SOURCE_STATE);
            if (!paused && !buffers.isEmpty() && state != AL10.AL_PLAYING) {
                AL10.alSourcePlay(source);
            }
        } catch (Throwable ex) {
            error = "Saída de áudio indisponível neste runtime.";
            stop();
        }
    }

    public synchronized void togglePause() {
        paused = !paused;
        if (source != 0) {
            try {
                if (paused) {
                    AL10.alSourcePause(source);
                } else if (!buffers.isEmpty()) {
                    AL10.alSourcePlay(source);
                }
            } catch (Throwable ignored) {
            }
        }
    }

    public synchronized void stop() {
        generation++;
        stopping = true;
        decoding = false;
        if (decoderThread != null) {
            decoderThread.interrupt();
            decoderThread = null;
        }
        ready.clear();
        if (source != 0) {
            try {
                AL10.alSourceStop(source);
                IntBuffer queued = BufferUtils.createIntBuffer(Math.max(1, buffers.size()));
                AL10.alSourceUnqueueBuffers(source, queued);
                AL10.alDeleteSources(source);
                for (Integer id : buffers) {
                    AL10.alDeleteBuffers(id.intValue());
                }
            } catch (Throwable ignored) {
            }
            source = 0;
        }
        buffers.clear();
    }

    public boolean isActive() {
        return decoding || !ready.isEmpty() || !buffers.isEmpty();
    }

    public String getError() {
        return error;
    }
}
