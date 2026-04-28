package com.example.pianocontrols;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.TargetDataLine;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Continuously records microphone samples and estimates the dominant pitch.
 */
public class PianoInputEngine {
    private static final float SAMPLE_RATE = 44_100f;
    private static final int BUFFER_SIZE = 2_048;

    private final AtomicReference<PianoCommand> command = new AtomicReference<>(PianoCommand.IDLE);
    private volatile boolean running;

    public void start() {
        if (running) {
            return;
        }
        running = true;

        Thread worker = new Thread(this::captureLoop, "piano-controls-mic");
        worker.setDaemon(true);
        worker.start();
    }

    public PianoCommand getCurrentCommand() {
        return command.get();
    }

    private void captureLoop() {
        AudioFormat format = new AudioFormat(SAMPLE_RATE, 16, 1, true, false);
        DataLine.Info info = new DataLine.Info(TargetDataLine.class, format);

        if (!AudioSystem.isLineSupported(info)) {
            running = false;
            return;
        }

        try (TargetDataLine line = (TargetDataLine) AudioSystem.getLine(info)) {
            line.open(format, BUFFER_SIZE * 2);
            line.start();

            byte[] bytes = new byte[BUFFER_SIZE * 2];
            float[] samples = new float[BUFFER_SIZE];

            while (running) {
                int read = line.read(bytes, 0, bytes.length);
                if (read <= 0) {
                    command.set(PianoCommand.IDLE);
                    continue;
                }

                int sampleCount = read / 2;
                for (int i = 0; i < sampleCount; i++) {
                    int lo = bytes[i * 2] & 0xFF;
                    int hi = bytes[i * 2 + 1];
                    short sample = (short) ((hi << 8) | lo);
                    samples[i] = sample / 32768.0f;
                }

                double frequency = detectFrequency(samples, sampleCount);
                command.set(PianoCommand.fromFrequency(frequency));
            }
        } catch (Exception ignored) {
            running = false;
            command.set(PianoCommand.IDLE);
        }
    }

    /**
     * Very lightweight autocorrelation pitch detection.
     */
    private double detectFrequency(float[] samples, int count) {
        if (count < 256) {
            return -1;
        }

        double rms = 0.0;
        for (int i = 0; i < count; i++) {
            rms += samples[i] * samples[i];
        }
        rms = Math.sqrt(rms / count);
        if (rms < 0.01) {
            return -1;
        }

        int minLag = (int) (SAMPLE_RATE / 1_000); // cap at 1kHz
        int maxLag = (int) (SAMPLE_RATE / 65);    // floor near C2

        maxLag = Math.min(maxLag, count - 1);
        if (minLag >= maxLag) {
            return -1;
        }

        double bestCorrelation = Double.NEGATIVE_INFINITY;
        int bestLag = -1;

        for (int lag = minLag; lag <= maxLag; lag++) {
            double corr = 0;
            for (int i = 0; i < count - lag; i++) {
                corr += samples[i] * samples[i + lag];
            }
            if (corr > bestCorrelation) {
                bestCorrelation = corr;
                bestLag = lag;
            }
        }

        if (bestLag <= 0) {
            return -1;
        }
        return SAMPLE_RATE / bestLag;
    }
}
