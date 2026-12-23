package UI;

import Logic.GameLogic;
import Logic.GameState;
import java.awt.Point;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Line2D;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Input extends MouseAdapter implements KeyListener {

    public static class SliceTrail{
        public final Line2D line;
        public final long createdAtMS;

        public SliceTrail(Line2D line, long createdAtMS){
            this.line = line;
            this.createdAtMS = createdAtMS;
        }

    }

    private Line2D currentSlice;
    private Point prevPoint;
    private final GameLogic logic;
    private final List<SliceTrail> trails = new ArrayList<>();
    private static final long TRAIL_LIFETIME = 140;

    public Input(GameLogic logic){
        this.logic = logic;
    }

    @Override
    public void mousePressed(MouseEvent e){
        if (e.getButton() == MouseEvent.BUTTON1){
            prevPoint = e.getPoint();
            currentSlice = null;
            logic.startSwipe();
        }
    }

    @Override
    public void mouseDragged(MouseEvent e){
        if (prevPoint == null){
            prevPoint = e.getPoint();
            return;
        }

        Point currPoint = e.getPoint();
        if (prevPoint.distance(currPoint) >= 2.0){
            currentSlice = new Line2D.Double(prevPoint, currPoint);
            synchronized(trails) {
                trails.add(new SliceTrail(currentSlice, System.currentTimeMillis()));
            }
            logic.handleSlice(currentSlice);
            prevPoint = currPoint;
        }
    }

    @Override
    public void mouseReleased(MouseEvent e){
        prevPoint = null;
        currentSlice = null;
        logic.endSwipe();
    }

    @Override
    public void keyPressed(KeyEvent e){
        if (e.getKeyCode() == KeyEvent.VK_ESCAPE){
            if (logic.getState() == GameState.PLAYING){
                logic.pauseGame();
            } else if (logic.getState() == GameState.PAUSED){
                logic.resumeGame();
            }
        }
    }
    @Override
    public void keyTyped(KeyEvent e){
        // NIx
    }
    @Override
    public void keyReleased(KeyEvent e){
        //nix
    }

    public List<Line2D> getActiveTrails() {
        long now = System.currentTimeMillis();
        List<Line2D> result = new ArrayList<>();
        synchronized (trails) {
            Iterator<SliceTrail> it = trails.iterator();
            while(it.hasNext()){
                SliceTrail trail = it.next();
                if(now - trail.createdAtMS > TRAIL_LIFETIME){
                    it.remove();
                }else{ 
                    result.add(trail.line);
                }
            }
        }
        return result;
    }

    public Line2D getCurrentSlice(){
        return currentSlice;
    }

}
