package Logic;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.BooleanControl;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;


public class Audio {

    private Clip sliceClip;
    private Clip errorClip;
    private Clip backgroundClip;

    private float volume = 0.8f;
    private boolean musicRequested = false;

    public Audio() {
        this.sliceClip = loadClip("/sounds/slice_1.wav");
        this.errorClip = loadClip("/sounds/error_1.wav");
        this.backgroundClip = loadClip("/sounds/background_2.wav");
        setVolume(this.volume);
    }

    private Clip loadClip(String resourcePath){
        try (InputStream rawStream = Audio.class.getResourceAsStream(resourcePath)) {
            if (rawStream == null){
                return null;
            }
            try (BufferedInputStream bufferd = new BufferedInputStream(rawStream);
                AudioInputStream audioStream = AudioSystem.getAudioInputStream(bufferd)){
                    Clip clip = AudioSystem.getClip();
                    clip.open(audioStream);
                    return clip;
            }
        } catch(UnsupportedAudioFileException | IOException | LineUnavailableException | IllegalArgumentException e){
            System.err.println("Konnte Sound nicht abspielen " + resourcePath + " (" + e.getMessage() + " )");
            return null;
        }
    }
    
    public void setVolume(float volume){
        this.volume = Math.max(0.0f, Math.min(1.0f, volume));
        applyVolume(sliceClip, this.volume);
        applyVolume(errorClip, this.volume);
        applyVolume(backgroundClip, this.volume);

        if (backgroundClip != null) {
            if (this.volume <= 0.0001f && backgroundClip.isRunning()) {
                backgroundClip.stop();
            } else if (musicRequested && this.volume > 0.0001f && !backgroundClip.isRunning()) {
                backgroundClip.loop(Clip.LOOP_CONTINUOUSLY);
            }
        }
    }

    public float getVolume(){
        return volume;
    }
    
    public void playSliceSound(){
        playOnce(sliceClip);
    }

    public void playErrorSound(){
        playOnce(errorClip);
    }

    private void playOnce(Clip clip){
        if (clip == null || volume <= 0.0001f) {
            return;
        }
        applyVolume(clip,volume);
        if (clip.isRunning()) {
            clip.stop();
        }
        clip.setFramePosition(0);
        clip.start();
    }

    public void playBackgroundMusic(){
        musicRequested = true;
        if (backgroundClip == null || volume <= 0.0001f){
            return;
        }
        applyVolume(backgroundClip, volume);
        if (!backgroundClip.isRunning()){
            backgroundClip.setFramePosition(0);
            backgroundClip.loop(Clip.LOOP_CONTINUOUSLY);
        }
        
    }

    public void stopBackgroundMusic() {
        musicRequested = false;
        if (backgroundClip != null && backgroundClip.isRunning()) {
            backgroundClip.stop();
        }
    }

   

    private void applyVolume(Clip clip, float vol) {
        if (clip == null) {
            return;
        }
        if (clip.isControlSupported(BooleanControl.Type.MUTE)) {
            BooleanControl mute = (BooleanControl) clip.getControl(BooleanControl.Type.MUTE);
            mute.setValue(vol <= 0.0001f);
        }
        if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            if (vol <= 0.0001f) {
                gain.setValue(gain.getMinimum());
            } else {
                float dB = (float) (20.0 * Math.log10(vol));
                dB = Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), dB));
                gain.setValue(dB);
            }
        }
    }
}
