package Logic;

public class Settings {
    private float volume = 0.8f;
    private boolean skipTutorial = false;

    public float getVolume(){
        return volume;
    }

    public void setVolume(float volume){
        this.volume = Math.max(0.0f, Math.min(1.0f,volume));
    }
    public boolean isTutorialSkipped(){
        return skipTutorial;
    }
    
    public void setTutorialSkipped(boolean skip){
        this.skipTutorial = skip;
    }
}
