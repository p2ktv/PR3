package Logic;

import static org.junit.jupiter.api.Assertions.*;

import java.awt.geom.Line2D;
import org.junit.jupiter.api.Test;

public class SliceCollisionTest {
    @Test
    void testDirectCenterSliceHitsIcon(){
        Malware virus = new Malware("Virus",  "", 100, 100, 0, 0, 100, null);
        Line2D swipe = new Line2D.Double(50,132,200,132);

        assertTrue(virus.checkCollision(swipe), "Schnitt mitten durch das Icon muss als Treffer gelten");
    }

    @Test
    void testEdgeGrazingSliceHitsIcon(){
        Malware virus = new Malware("Virus",  "", 100, 100, 0, 0, 100, null);
        Line2D grazingSwipe = new Line2D.Double(50,160,200,160);

        assertTrue(virus.checkCollision(grazingSwipe), "Schnitt am äußeren Rand muss als Treffer gelten");
    }

    @Test
    void testSwipeOutsideRadiusMissedIcon(){
        Malware virus = new Malware("Virus",  "", 100, 100, 0, 0, 100, null);
        Line2D missSwipe = new Line2D.Double(50,200,200,200);

        assertFalse(virus.checkCollision(missSwipe), "Schnitt außerhalb des Icon darf nicht als Treffer gelten");
    }

    @Test
    void testShortSegmentEndingBeforeIconDoesNotHit(){
        Malware virus = new Malware("Virus",  "", 100, 100, 0, 0, 100, null);
        Line2D shortSwipe = new Line2D.Double(10,132,80,132);

        assertFalse(virus.checkCollision(shortSwipe), "Schnitt der kurz vor Icon aufhört darf nicht als Treffer gelten");
    }

    @Test
    void testNullLineAndAlreadySlicedIconReturnFalse(){
        Malware virus = new Malware("Virus",  "", 100, 100, 0, 0, 100, null);
        Line2D validSwipe = new Line2D.Double(50,132,200,132);

        assertFalse(virus.checkCollision(null), "Null darf keine NullPointer Exception auslösen");

        virus.onSliced(null);
        assertFalse(virus.checkCollision(validSwipe), "Bereits zerschnittenes Icon darf nicht erneut getroffen werden");
    }

    @Test
    void testUpdatePositionAppliesVelocityAndGravity(){
        Malware virus = new Malware("Virus",  "", 100.0, 200.0, -10.0, 2.5, 100, null);
        virus.updatePosition();

        assertEquals(102.5, virus.getXPos(), 0.001);
        assertEquals(190.0, virus.getYPos(), 0.001);
        assertEquals(-9.75, virus.velocity, 0.001, "Schwerkraft muss Vertikale Geschwindikeit erhöhen");

    }
    
}
