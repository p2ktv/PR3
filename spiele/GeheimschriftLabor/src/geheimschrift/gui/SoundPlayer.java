package geheimschrift.gui;

import geheimschrift.logic.SoundType;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;

/**
 * Spielt die Töne des Spiels ab.
 * erzeuge die Töne selbst als einfache Sinus-Töne.
 * Wenn der Rechner keinen Ton ausgeben kann, läuft das Spiel einfach ohne Ton weiter.
 */
public class SoundPlayer {

    private static final float SAMPLE_RATE = 22050f;

    private boolean muted = false;
    private boolean broken = false;

    public void setMuted(boolean muted) {
        this.muted = muted;
    }

    public boolean isMuted() {
        return muted;
    }

    /**
     * Spielt einen Ton ab. Das passiert in einem eigenen Thread,
     * damit die Oberfläche dabei nicht hängt.
     */
    public void play(SoundType type) {
        if (muted || broken || type == null) {
            return;
        }
        int[][] notes = getNotes(type);
        Thread thread = new Thread(() -> playNotes(notes), "Sound");
        thread.setDaemon(true);
        thread.start();
    }

    /**
     * Jede Zeile ist ein Ton: {Frequenz in Hz, Dauer in Millisekunden}.
     * Frequenz 0 bedeutet eine kurze Pause.
     */
    private int[][] getNotes(SoundType type) {
        switch (type) {
            case ROTATE:
                return new int[][] {{900, 40}};
            case CORRECT:
                return new int[][] {{660, 120}, {880, 180}};
            case WRONG:
                return new int[][] {{300, 200}, {220, 300}};
            case LEVEL_DONE:
                return new int[][] {{523, 150}, {659, 150}, {784, 150}, {1047, 300}};
            case LEVEL_LOST:
                return new int[][] {{392, 200}, {330, 200}, {262, 400}};
            case SURPRISE:
                // Kleine Fanfare für die Geheimtür
                return new int[][] {{523, 120}, {523, 120}, {523, 120}, {659, 400}, {0, 80},
                    {587, 120}, {659, 120}, {784, 600}};
            default:
                return new int[][] {};
        }
    }

    private void playNotes(int[][] notes) {
        AudioFormat format = new AudioFormat(SAMPLE_RATE, 8, 1, true, false);
        try (SourceDataLine line = AudioSystem.getSourceDataLine(format)) {
            line.open(format);
            line.start();
            for (int[] note : notes) {
                byte[] data = createTone(note[0], note[1]);
                line.write(data, 0, data.length);
            }
            line.drain();
        } catch (Exception e) {
            // Kein Soundgerät oder ein anderer Fehler: Spiel läuft ohne Ton weiter.
            broken = true;
            System.err.println("Ton konnte nicht abgespielt werden: " + e.getMessage());
        }
    }

    /**
     * Erzeugt die Samples für einen Sinus-Ton.
     * Am Anfang und Ende blende wirds es ein und aus geblendet, damit es nicht knackt.
     */
    private byte[] createTone(int frequency, int millis) {
        int length = (int) (SAMPLE_RATE * millis / 1000);
        byte[] data = new byte[length];
        int fade = Math.min(200, length / 4);
        for (int i = 0; i < length; i++) {
            if (frequency <= 0) {
                data[i] = 0;
                continue;
            }
            double angle = 2.0 * Math.PI * i * frequency / SAMPLE_RATE;
            double volume = 0.5;
            if (i < fade) {
                volume = volume * i / fade;
            } else if (i > length - fade) {
                volume = volume * (length - i) / fade;
            }
            data[i] = (byte) (Math.sin(angle) * 127 * volume);
        }
        return data;
    }
}
