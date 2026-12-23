package Logic;

import java.awt.Color;
import java.awt.Image;
import java.awt.geom.Line2D;

public class ZipBomb extends Malware {

    public static final String TITLE = "ZIP-Bomb";
    public static final String EXPLANATION =
            "Eine ZIP-Bomb sieht wie eine winzige Archivdatei aus, enthält aber riesige Datenmengen und legt beim Öffnen den PC lahm. "
            + "Sie kommt oft als seltsamer Anhang per Mail oder Chat. Zerschneidest du sie, zerplatzt sie in 10 kleine Kopien!";

    private final boolean canSplit;
    private int invulnerableFrames;

    public ZipBomb(double xPos, double yPos, double velocity, double velocityX,
                   Image iconImage, boolean canSplit) {
        super(TITLE, EXPLANATION, xPos, yPos, velocity, velocityX, canSplit ? 200 : 50, iconImage);
        this.canSplit = canSplit;
        // Große ZIP-Bomb normal (96), die 10 Split-Teile etwas kleiner (64)
        this.size = canSplit ? 96 : 64;
        this.invulnerableFrames = canSplit ? 0 : 25; // ~400 ms Schutzzeit für die 10 Split-Teile
    }

    public boolean canSplit() {
        return canSplit;
    }

    @Override
    public void updatePosition() {
        super.updatePosition();
        if (invulnerableFrames > 0) {
            invulnerableFrames--;
        }
    }

    @Override
    public boolean checkCollision(Line2D line) {
        if (invulnerableFrames > 0) {
            return false;
        }
        return super.checkCollision(line);
    }

    @Override
    public void onSliced(GameLogic logic) {
        if (isSliced) {
            return;
        }
        super.onSliced(logic);

        if (canSplit && logic != null) {
            logic.spawnZipBombSplit(xPos, yPos);
        }
    }

    @Override
    public void onMissed(GameLogic logic) {
        // Wichtig: Nur die große ZIP-Bomb zieht bei Verpassen ein Leben ab.
        // Ohne diese Prüfung wäre man sofort Game Over, wenn 3 von 10 Split-Teilen fallen.
        if (canSplit) {
            super.onMissed(logic);
        }
    }

    @Override
    public Color getFallbackColor() {
        return new Color(142, 68, 173); // Lila als Fallback
    }
}