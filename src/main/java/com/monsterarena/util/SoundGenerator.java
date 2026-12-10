package com.monsterarena.util;

import com.monsterarena.model.Element;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Programmatic 8-bit chiptune sound effect and background music generator using
 * {@code javax.sound.sampled}. All audio calls are wrapped with safe fallbacks so
 * systems without audio devices remain unaffected.
 */
public final class SoundGenerator {

    private static final float SAMPLE_RATE = 22050f;
    private static final ExecutorService SFX_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "MonsterArena-SFX");
        t.setDaemon(true);
        return t;
    });

    private static volatile boolean muted = false;
    private static Clip bgmClip;

    private SoundGenerator() {
        // Utility class
    }

    /**
     * Returns whether audio playback is currently muted.
     *
     * @return {@code true} if muted
     */
    public static boolean isMuted() {
        return muted;
    }

    /**
     * Enables or disables all sound effects and background music.
     *
     * @param mute {@code true} to mute, {@code false} to unmute
     */
    public static void setMuted(boolean mute) {
        muted = mute;
        if (mute) {
            stopBgm();
        } else {
            startBgm();
        }
    }

    /**
     * Toggles the mute flag and returns the new muted state.
     *
     * @return new muted state
     */
    public static boolean toggleMute() {
        setMuted(!muted);
        return muted;
    }

    /**
     * Starts looping retro 8-bit background chiptune music if not muted.
     */
    public static synchronized void startBgm() {
        if (muted) {
            return;
        }
        try {
            if (bgmClip != null && bgmClip.isRunning()) {
                return;
            }
            if (bgmClip == null) {
                byte[] loopBytes = synthesizeBgmLoop();
                AudioFormat format = new AudioFormat(SAMPLE_RATE, 8, 1, true, false);
                bgmClip = AudioSystem.getClip();
                bgmClip.open(format, loopBytes, 0, loopBytes.length);
                applyVolume(bgmClip, -16.0f);
            }
            bgmClip.setFramePosition(0);
            bgmClip.loop(Clip.LOOP_CONTINUOUSLY);
        } catch (Exception ignored) {
            // Safe fallback when audio hardware is unavailable.
        }
    }

    /**
     * Stops the looping background music cleanly.
     */
    public static synchronized void stopBgm() {
        try {
            if (bgmClip != null && bgmClip.isRunning()) {
                bgmClip.stop();
            }
        } catch (Exception ignored) {
            // Safe fallback
        }
    }

    /** Plays a short UI button click blip. */
    public static void playClick() {
        playNotesAsync(new double[]{660}, new int[]{45}, 0.25, true);
    }

    /** Plays a basic attack strike sound effect. */
    public static void playAttack() {
        playNotesAsync(new double[]{260, 180, 110}, new int[]{40, 45, 55}, 0.35, true);
    }

    /** Plays a high-impact critical strike sound effect. */
    public static void playCrit() {
        playNotesAsync(new double[]{440, 660, 880, 520}, new int[]{40, 40, 55, 70}, 0.40, true);
    }

    /** Plays an elemental skill cast sound effect tuned to the skill's {@link Element}. */
    public static void playSkill(Element element) {
        if (element == Element.FIRE) {
            playNotesAsync(new double[]{330, 440, 587, 392}, new int[]{50, 50, 60, 80}, 0.36, true);
        } else if (element == Element.WATER) {
            playNotesAsync(new double[]{523, 659, 784, 1046}, new int[]{55, 55, 65, 90}, 0.30, false);
        } else if (element == Element.GRASS) {
            playNotesAsync(new double[]{392, 494, 587, 784}, new int[]{55, 55, 65, 85}, 0.32, false);
        } else {
            playNotesAsync(new double[]{294, 440, 659, 880}, new int[]{50, 50, 65, 90}, 0.35, true);
        }
    }

    /** Plays an ascending heal chime. */
    public static void playHeal() {
        playNotesAsync(new double[]{523.25, 659.25, 783.99, 1046.50}, new int[]{65, 65, 75, 110}, 0.30, false);
    }

    /** Plays a power-up buff synth. */
    public static void playBuff() {
        playNotesAsync(new double[]{349.23, 440.0, 523.25, 698.46}, new int[]{55, 55, 60, 100}, 0.32, true);
    }

    /** Plays a shield defend clank. */
    public static void playDefend() {
        playNotesAsync(new double[]{320, 480, 420}, new int[]{45, 55, 80}, 0.32, true);
    }

    /** Plays a triumphant 8-bit victory fanfare. */
    public static void playVictory() {
        playNotesAsync(
                new double[]{523.25, 659.25, 783.99, 1046.50, 783.99, 1046.50},
                new int[]{90, 90, 90, 150, 80, 240},
                0.34,
                true
        );
    }

    /** Plays a descending defeat jingle. */
    public static void playDefeat() {
        playNotesAsync(
                new double[]{392.0, 349.23, 311.13, 261.63},
                new int[]{140, 140, 140, 280},
                0.34,
                true
        );
    }

    private static void playNotesAsync(double[] freqs, int[] durationsMs, double volume, boolean squareWave) {
        if (muted) {
            return;
        }
        SFX_EXECUTOR.submit(() -> {
            try {
                byte[] pcm = synthesizeSequence(freqs, durationsMs, volume, squareWave);
                AudioFormat format = new AudioFormat(SAMPLE_RATE, 8, 1, true, false);
                Clip clip = AudioSystem.getClip();
                clip.open(format, pcm, 0, pcm.length);
                clip.addLineListener(event -> {
                    if (event.getType() == javax.sound.sampled.LineEvent.Type.STOP) {
                        clip.close();
                    }
                });
                clip.start();
            } catch (Exception ignored) {
                // Safe no-op fallback if audio hardware is unavailable.
            }
        });
    }

    private static byte[] synthesizeSequence(double[] freqs, int[] durationsMs, double volume, boolean squareWave) {
        int totalSamples = 0;
        for (int ms : durationsMs) {
            totalSamples += (int) ((ms / 1000.0) * SAMPLE_RATE);
        }
        byte[] buffer = new byte[totalSamples];
        int offset = 0;
        for (int i = 0; i < freqs.length; i++) {
            int count = (int) ((durationsMs[i] / 1000.0) * SAMPLE_RATE);
            double freq = freqs[i];
            for (int s = 0; s < count; s++) {
                double env = 1.0 - (s / (double) count) * 0.65;
                double phase = (s * freq) / SAMPLE_RATE;
                double wave = squareWave
                        ? (Math.sin(2.0 * Math.PI * phase) >= 0 ? 1.0 : -1.0)
                        : (2.0 * Math.abs(2.0 * (phase - Math.floor(phase + 0.5))) - 1.0); // triangle wave
                int val = (int) (wave * env * volume * 127.0);
                buffer[offset++] = (byte) Math.max(-127, Math.min(127, val));
            }
        }
        return buffer;
    }

    private static byte[] synthesizeBgmLoop() {
        // 16-beat retro adventure bass + lead chiptune loop (~3.2 seconds)
        double[] melody = {
                329.63, 392.00, 493.88, 392.00,
                349.23, 440.00, 523.25, 440.00,
                293.66, 349.23, 440.00, 349.23,
                329.63, 392.00, 493.88, 587.33
        };
        int noteMs = 200;
        int samplesPerNote = (int) ((noteMs / 1000.0) * SAMPLE_RATE);
        byte[] buffer = new byte[melody.length * samplesPerNote];
        int idx = 0;
        for (int i = 0; i < melody.length; i++) {
            double leadFreq = melody[i];
            double bassFreq = leadFreq * 0.5;
            for (int s = 0; s < samplesPerNote; s++) {
                double env = Math.min(1.0, s / 220.0) * (1.0 - (s / (double) samplesPerNote) * 0.45);
                double leadPhase = (s * leadFreq) / SAMPLE_RATE;
                double bassPhase = (s * bassFreq) / SAMPLE_RATE;
                double lead = (Math.sin(2.0 * Math.PI * leadPhase) >= 0 ? 0.55 : -0.55);
                double bass = 2.0 * Math.abs(2.0 * (bassPhase - Math.floor(bassPhase + 0.5))) - 1.0;
                int val = (int) ((lead * 0.45 + bass * 0.40) * env * 65.0);
                buffer[idx++] = (byte) Math.max(-127, Math.min(127, val));
            }
        }
        return buffer;
    }

    private static void applyVolume(Clip clip, float decibels) {
        try {
            if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
                float clamped = Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), decibels));
                gain.setValue(clamped);
            }
        } catch (Exception ignored) {
            // Optional control
        }
    }
}
