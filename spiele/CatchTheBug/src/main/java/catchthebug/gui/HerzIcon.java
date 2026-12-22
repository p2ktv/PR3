package catchthebug.gui;

import java.awt.Component;
import java.awt.Graphics;
import javax.swing.Icon;
import javax.swing.ImageIcon;

class HerzIcon implements Icon {
    private static final int ABSTAND = 4;

    private final int leben;
    private final int maximum;

    HerzIcon(int leben, int maximum) {
        this.leben = leben;
        this.maximum = maximum;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        ImageIcon voll = Design.bild("herz.png");
        ImageIcon leer = Design.bild("herz_leer.png");
        for (int i = 0; i < maximum; i++) {
            ImageIcon herz = i < leben ? voll : leer;
            herz.paintIcon(c, g, x + i * (herz.getIconWidth() + ABSTAND), y);
        }
    }

    @Override
    public int getIconWidth() {
        return maximum * (Design.bild("herz.png").getIconWidth() + ABSTAND);
    }

    @Override
    public int getIconHeight() {
        return Design.bild("herz.png").getIconHeight();
    }
}
