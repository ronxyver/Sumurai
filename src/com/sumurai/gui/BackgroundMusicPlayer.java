package com.sumurai.gui;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import javax.swing.SwingUtilities;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

final class BackgroundMusicPlayer implements AutoCloseable {
    private enum Track {
        SYSTEM("Mysterious Kyoto (edited).mp3"),
        BATTLE("Shamisen Samurai Rock (edited).mp3");

        private final Path path;

        Track(String fileName) {
            this.path = Paths.get("assets", "audio", fileName);
        }
    }

    private final Object lock = new Object();
    private final ExecutorService audioExecutor = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "sumurai-background-music");
        thread.setDaemon(true);
        return thread;
    });
    private final Consumer<String> errorHandler;

    private Track requestedTrack;
    private Clip activeClip;
    private long requestVersion;
    private boolean closed;

    BackgroundMusicPlayer(Consumer<String> errorHandler) {
        this.errorHandler = Objects.requireNonNull(errorHandler, "errorHandler");
    }

    void playSystemMusic() {
        switchTo(Track.SYSTEM);
    }

    void playBattleMusic() {
        switchTo(Track.BATTLE);
    }

    private void switchTo(Track track) {
        synchronized (lock) {
            if (closed || requestedTrack == track) {
                return;
            }
            requestedTrack = track;
            long version = ++requestVersion;
            stopActiveClip();
            audioExecutor.execute(() -> loadAndPlay(track, version));
        }
    }

    private void loadAndPlay(Track track, long version) {
        Clip clip;
        try {
            clip = openClip(track.path);
        } catch (IOException | LineUnavailableException
                 | UnsupportedAudioFileException | IllegalArgumentException exception) {
            reportFailure(track, version, exception);
            return;
        }

        synchronized (lock) {
            if (closed || version != requestVersion || requestedTrack != track) {
                clip.close();
                return;
            }
            activeClip = clip;
            clip.loop(Clip.LOOP_CONTINUOUSLY);
        }
    }

    private void reportFailure(Track track, long version, Exception exception) {
        synchronized (lock) {
            if (closed || version != requestVersion || requestedTrack != track) {
                return;
            }
            requestedTrack = null;
        }
        String detail = exception.getMessage();
        String message = "Unable to play " + track.path + ". Check that the MP3 file "
                + "exists and the decoder libraries are available."
                + (detail == null || detail.trim().isEmpty() ? "" : "\n" + detail);
        SwingUtilities.invokeLater(() -> errorHandler.accept(message));
    }

    private static Clip openClip(Path path)
            throws IOException, LineUnavailableException, UnsupportedAudioFileException {
        try (AudioInputStream sourceStream =
                     AudioSystem.getAudioInputStream(path.toFile())) {
            AudioFormat sourceFormat = sourceStream.getFormat();
            float sampleRate = sourceFormat.getSampleRate();
            int channels = sourceFormat.getChannels();
            if (sampleRate <= 0 || channels <= 0) {
                throw new UnsupportedAudioFileException(
                        "The MP3 file has an invalid sample rate or channel count.");
            }

            AudioFormat decodedFormat = new AudioFormat(
                    AudioFormat.Encoding.PCM_SIGNED,
                    sampleRate,
                    16,
                    channels,
                    channels * 2,
                    sampleRate,
                    false
            );
            if (!AudioSystem.isConversionSupported(decodedFormat, sourceFormat)) {
                throw new UnsupportedAudioFileException(
                        "The MP3 decoder cannot convert this file to PCM audio.");
            }

            try (AudioInputStream decodedStream =
                         AudioSystem.getAudioInputStream(decodedFormat, sourceStream)) {
                Clip clip = AudioSystem.getClip();
                try {
                    clip.open(decodedStream);
                    return clip;
                } catch (IOException | LineUnavailableException exception) {
                    clip.close();
                    throw exception;
                }
            }
        }
    }

    private void stopActiveClip() {
        if (activeClip != null) {
            activeClip.stop();
            activeClip.close();
            activeClip = null;
        }
    }

    @Override
    public void close() {
        synchronized (lock) {
            if (closed) {
                return;
            }
            closed = true;
            requestVersion++;
            requestedTrack = null;
            stopActiveClip();
            audioExecutor.shutdownNow();
        }
    }
}
