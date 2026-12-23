package Logic;

import java.util.prefs.Preferences;

public class HighscoreManager {

    private static final String PREF_KEY = "cyberslicer_highscore";
    private  final Preferences prefs;
    private int highscore;
    private boolean lastRunWasNewHighscore;

    public HighscoreManager() {
        Preferences loadedPrefs = null;
        int loadedScore = 0;
        try {
            loadedPrefs = Preferences.userNodeForPackage(HighscoreManager.class);
            loadedScore = loadedPrefs.getInt(PREF_KEY, 0);
        } catch (SecurityException ignored){

        }
        this.prefs = loadedPrefs;
        this.highscore = Math.max(0, loadedScore);

    }

    public int getHighscore(){
        return highscore;
    }

    public boolean updateHighscore(int currScore){
        if (currScore > highscore){
            highscore = currScore;
            lastRunWasNewHighscore = true;
            if (prefs != null){
                try {
                    prefs.putInt(PREF_KEY, highscore);
                } catch (Exception ignored){

                }
            }
            return true;
        }
        lastRunWasNewHighscore = false;
        return false;
    }

    public boolean isNewHighscore(){
        return lastRunWasNewHighscore;
    }

    
}
