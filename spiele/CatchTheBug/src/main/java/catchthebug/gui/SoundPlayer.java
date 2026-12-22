package catchthebug.gui;

import java.io.BufferedInputStream;
import java.io.InputStream;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;

public class SoundPlayer {
    private boolean tonAn = true;

    public void spielen(String datei) {
        if (!tonAn) {
            return;
        }
        InputStream quelle = getClass().getResourceAsStream("/catchthebug/sounds/" + datei);
        if (quelle == null) {
            return;
        }
        try {
            AudioInputStream stream = AudioSystem.getAudioInputStream(new BufferedInputStream(quelle));
            Clip clip = AudioSystem.getClip();
            clip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    clip.close();
                }
            });
            clip.open(stream);
            clip.start();
        } catch (Exception e) {
            System.err.println("Sound konnte nicht abgespielt werden: " + datei);
        }
    }

    public void setTonAn(boolean an) {
        tonAn = an;
    }

    public boolean istTonAn() {
        return tonAn;
    }
}
