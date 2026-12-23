package Logic;

import java.util.HashSet;
import java.util.Set;

public class TutorialManager {

    private static final int TOTAL_STANDARD_ICONS = 6;

    private int currStep = 0;
    private boolean isActive = false;
    private final Set<String> explainedIcon = new HashSet<>();
    private Icon currentTutorialIcon;
    private boolean standaloneTutorial = false;

    public void showSingleIconTutorial(Icon icon, GameLogic logic) {
        if (icon == null || logic == null) {
            return;
        }
        explainedIcon.add(icon.getTitle());
        this.currentTutorialIcon = icon;
        this.standaloneTutorial = true;
        logic.pauseForTutorial();
    }

    public void startTutorial(){
        currStep = 0;
        isActive = true;
        standaloneTutorial = false;
        explainedIcon.clear();
        currentTutorialIcon = null;
    }

    public void checkAndPause(Icon icon, GameLogic logic){
        if (!isActive || icon == null || logic == null){
            return;
        }
        String key = icon.getTitle();
        if (!explainedIcon.contains(key)){
            explainedIcon.add(key);
            currentTutorialIcon = icon;
            currStep++;
            logic.pauseForTutorial();
        }
    }

    public void nextStep(GameLogic logic){
        if (standaloneTutorial) {
            standaloneTutorial = false;
            currentTutorialIcon = null;
            if (logic != null) {
                logic.resumeGame();
            }
            return;
        }
        currentTutorialIcon = null;
        if (currStep >= TOTAL_STANDARD_ICONS) {
            isActive = false;
        }
        if (logic != null){
            logic.resumeGame();
        }
    }

    public void skipTutorial(GameLogic logic){
        isActive = false;
        standaloneTutorial = false;
        currentTutorialIcon = null;
        if (logic != null && logic.getState() == GameState.TUT_PAUSED){
            logic.resumeGame();
        }
    }

    public String getCurrentExplanation(){
        if (currentTutorialIcon == null){
            return "";
        }
        return currentTutorialIcon.getTitle() + ": " + currentTutorialIcon.getExplanation();
    }

    public boolean isActive(){
        return isActive;
    }

    public int getCurrStep(){
        return currStep;
    }

    public Icon getCurrentTutorialIcon(){
        return currentTutorialIcon;
    }

    public boolean needsExplanation(Icon icon) {
        return isActive && icon != null && !explainedIcon.contains(icon.getTitle());
    }
}