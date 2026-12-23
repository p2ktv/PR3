package Logic;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.geom.Line2D;

//* Abstrake Basisklasse für alle Schadsoftware- und Schutzmaßnahme Icons */
public abstract class Icon {

    protected double xPos;
    protected double yPos;
    protected double velocity;
    protected double velocityX;
    protected double gravity = 0.25; 
    protected boolean isSliced;
    protected Image iconImage; 

    protected int size = 96;
    protected  String title;
    protected String explanation;

    private double animTime = Math.random() * Math.PI * 2; // zufälliger Start, damit nicht alle synchron wackeln
    private final double animSpeed = 0.12;

    /**
     * Erstellt ein neues Icon an der angegebenen Startposition.
     *
     * @param title       Anzeigename für das Tutorial 
     * @param explanation Erklärungstext für die Hard-Pause
     * @param xPos        Start-X-Koordinate
     * @param yPos        Start-Y-Koordinate
     * @param velocity    Initiale vertikale Geschwindigkeit (negativ = nach oben)
     * @param velocityX   Horizontale Geschwindigkeit
     * @param iconImage   Optionales Bild-Asset (darf null sein)
     */
    protected  Icon(String title, String explanation,double xPos, double yPos, double velocity, double velocityX, Image iconImage){
        this.title = title;
        this.explanation = explanation;
        this.xPos = xPos;
        this.yPos = yPos;
        this.velocity = velocity;
        this.velocityX = velocityX;
        this.iconImage = iconImage;
        this.isSliced = false;
    }
    //* Aktualisiert die Position des Icons */
    public void updatePosition(){
        xPos += velocityX;
        yPos += velocity;
        velocity += gravity;
        animTime += animSpeed;

    }
    //* Zeichnet das Icon auf die Spielfläche */
    public void draw(Graphics2D g){
        if (g == null){
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();

        double centerX = xPos + (size / 2.0);
        double centerY = yPos + (size / 2.0);

        // Sanftes Wackeln (±8°) & leichtes "Wabern" / Squash & Stretch (±6 %)
        double angle = Math.sin(animTime * 0.7) * 0.14;
        double scaleX = 1.0 + Math.sin(animTime) * 0.06;
        double scaleY = 1.0 - Math.sin(animTime) * 0.06;

        g2.translate(centerX, centerY);
        g2.rotate(angle);
        g2.scale(scaleX, scaleY);

        int half = size / 2;
        if (iconImage != null) {
            g2.drawImage(iconImage, -half, -half, size, size, null);
        } else {
            g2.setColor(getFallbackColor());
            g2.fillOval(-half, -half, size, size);
        }

        g2.dispose();
    }

    public boolean checkCollision(Line2D line){
        if(line == null || isSliced){
            return false;
        }
        double centerX = xPos + (size/2.0);
        double centerY = yPos + (size/2.0);
        double radius = size / 2.0;
        return line.ptSegDist(centerX, centerY) <= radius;
    }

    public abstract void onSliced(GameLogic logic);

    public abstract void onMissed(GameLogic logic);

    protected abstract Color getFallbackColor();

    public double getXPos(){
        return xPos;
    }
    public double getYPos(){
        return yPos;
    }
    public boolean isSliced(){
        return isSliced;
    }
    public String getTitle(){
        return  title;
    }
    public String getExplanation(){
        return explanation;
    }

    public int getSize(){
        return size;
    }
}
