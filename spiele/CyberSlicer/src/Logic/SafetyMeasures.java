package Logic;

import java.awt.Color;
import java.awt.Image;

public class SafetyMeasures extends Icon {
    private static final Color NEON_GREEN = new Color(39, 174, 96);

    public SafetyMeasures(String title, String explanation, double xPos, double yPos, double velocity, double velocityX, Image iconImage){
        super(title,explanation,xPos,yPos,velocity,velocityX,iconImage);
    }

    @Override
    public void onSliced(GameLogic logic) {
        if(!isSliced){
            isSliced = true;
            if (logic != null){
                logic.looseLife();
            }
        }  
    }

    @Override
    public void onMissed(GameLogic logic) {
        // SafetyMeasures sollen runterfallen also passiert nichts bei OnMissed.
        
    }
    @Override
    protected Color getFallbackColor() {
        return NEON_GREEN;
    }
}
