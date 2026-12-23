package Logic;

import static org.junit.jupiter.api.Assertions.*;

import java.awt.geom.Line2D;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GameLogicTest {

    private GameLogic logic;

    @BeforeEach
    void setUp(){
        logic = new GameLogic();
        logic.getSettings().setVolume(0.0f);
        logic.getSettings().setTutorialSkipped(true);

    }

    @AfterEach
    void tearDown(){
        logic.stopGameLoop();
    }

    @Test
    void testInitialStateAndStartGameReset(){
        assertEquals(GameState.MENU, logic.getState());
        assertEquals(3, logic.getLives());
        assertEquals(0, logic.getScore());

        logic.startGame(Difficulty.MEDIUM);

        assertEquals(GameState.PLAYING, logic.getState());
        assertEquals(Difficulty.MEDIUM, logic.getDifficulty());
        assertEquals(3, logic.getLives());
        assertEquals(0, logic.getScore());

    }

    @Test
    void testSlicingMalwareIncreasesScoreAndRemovesIcon(){
        logic.startGame(Difficulty.MEDIUM);
        Malware virus = new Malware("Virus","Erklärung", 100, 100, 0, 0, 100, null);
        logic.addIcon(virus);

        logic.handleSlice(new Line2D.Double(80, 130, 180,130));

        assertEquals(100, logic.getScore());
        assertTrue(virus.isSliced());
        assertFalse(logic.getActiveObjects().contains(virus));
    }

    @Test
    void testSlicingSafetyMeasureReducesLifeAndActivatesFlash(){
        logic.startGame(Difficulty.EASY);
        SafetyMeasures firewall = new SafetyMeasures("Firewall","Erklärung", 100, 100, 0,  0, null);
        logic.addIcon(firewall);

        logic.handleSlice(new Line2D.Double(80, 130, 180,130));

        assertEquals(2, logic.getLives());
        assertTrue(logic.isErrorFlashActive());
        assertFalse(logic.getActiveObjects().contains(firewall));

    }

    @Test
    void testMissedMalwareCostsLifeWhileSafetyMeasuresDont(){
        logic.startGame(Difficulty.EASY);
        logic.setPlayfieldSize(800, 600);

        Malware missedMalware = new Malware("Virus", "Erklärung", 200, 650, 5.0, 0, 100, null);
        SafetyMeasures missedSafetyMeasure = new SafetyMeasures("Firewall", "Erklärung", 300, 650, 5.0, 0, null);
        logic.addIcon(missedMalware);
        logic.addIcon(missedSafetyMeasure);

        logic.updateLogic();

        assertEquals(2, logic.getLives(), "NIcht getroffene Malware zieht ein Leben ab, SafetyMeasure nicht");
        assertFalse(logic.getActiveObjects().contains(missedMalware), "Herausgefallene Icons müssen entfernt werden");
        assertFalse(logic.getActiveObjects().contains(missedSafetyMeasure), "Herausgefallene Icons müssen entfernt werden");

    }

    @Test
    void loosingAllLivesTriggersGameOver(){
        logic.startGame(Difficulty.HARD);
        logic.addScore(250);

        logic.looseLife();
        logic.looseLife();
        assertEquals(GameState.PLAYING, logic.getState());

        logic.looseLife();
        assertEquals(0, logic.getLives());
        assertEquals(GameState.GAMEOVER, logic.getState());
        assertTrue(logic.getHighscore() >= 250);


    }

    @Test
    void testMultiSliceComboBonus(){
        logic.startGame(Difficulty.EASY);
        logic.addIcon(new Malware("Virus", "1", 100, 100, 0, 0, 100, null));
        logic.addIcon(new Malware("Trojaner", "2", 100, 100, 0, 0, 100, null));
        logic.addIcon(new Malware("Phishing", "3", 100, 100, 0, 0, 100, null));

        logic.handleSlice(new Line2D.Double(50, 130, 400, 130));
        //3 * 100 Basis + 3 * 50 Bonuspunkte 
        assertEquals(450, logic.getScore());
        assertEquals(150, logic.getLastCombo());
    }

    @Test
    void testTutorialHardPauseForMalwareAndSafetyMeasure(){
        logic.getSettings().setTutorialSkipped(false);
        logic.startGame(Difficulty.EASY);

        logic.spawnRandomIcon();
        for (int i = 0; i < 60 && logic.getState() == GameState.PLAYING; i++) {
            logic.updateLogic();
        }
        assertEquals(GameState.TUT_PAUSED, logic.getState());
        Icon firstIcon = logic.getTutorialManager().getCurrentTutorialIcon();
        assertInstanceOf(Malware.class, firstIcon);

        double cx = firstIcon.getXPos() + 32;
        double cy = firstIcon.getYPos() + 32;
        logic.handleSlice(new Line2D.Double(cx - 40, cy, cx + 40, cy));
        assertEquals(GameState.PLAYING, logic.getState());

        logic.spawnRandomIcon();
        for (int i = 0; i < 60 && logic.getState() == GameState.PLAYING; i++) {
            logic.updateLogic();
        }
        assertEquals(GameState.TUT_PAUSED, logic.getState());
        assertInstanceOf(SafetyMeasures.class, logic.getTutorialManager().getCurrentTutorialIcon());

        logic.getTutorialManager().nextStep(logic);
        assertEquals(GameState.PLAYING, logic.getState());


    }

    @Test
    void testRobustnessAgainstNullAndInvalidStateTransition(){
        assertDoesNotThrow(() -> logic.handleSlice(null));
        assertDoesNotThrow(() -> logic.startGame(null));
        assertEquals(Difficulty.EASY, logic.getDifficulty());

        logic.returnToMenu();
        assertEquals(GameState.MENU, logic.getState());
        logic.pauseGame();
        assertEquals(GameState.MENU, logic.getState(), "Pause im Hauptmenu darf ZUstand nicht ändern"); 

    }

    

    
}
