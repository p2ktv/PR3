package Logic;

import java.awt.Image;
import java.awt.geom.Line2D;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import javax.imageio.ImageIO;
import javax.swing.Timer;

//import UI.Input;

public class GameLogic {

    private static final int TICK_MS = 16;

    private int score = 0;
    private int lives = 3;
    private GameState state = GameState.MENU;
    private Timer gameLoop;
    private final List<Icon> activeObjects = new ArrayList<>();
    private Difficulty difficulty = Difficulty.EASY;
    private int currentSwipeMalwareCount = 0;
    private int comboDisplayFrame = 0;

    private final TutorialManager tutorialManager;
    private final HighscoreManager highscoreManager;
    private final Settings settings;
    private final Audio audio; 
    private final Random random = new Random();

    private int playfieldWidth = 800;
    private int playfieldHeight = 600;
    private long timeSinceLastSpawnMS = 0;
    private int errorFlashFrames = 0;
    private int lastComboBonus = 0;
    private Runnable onStateChangedCallback;

    private final List<Icon> pendingSpawns = new ArrayList<>();
    private boolean zipBombTutorialShown = false;
    private Image zipBombImage;

    private final Map<String, Image> iconImages = new HashMap<>();

    public GameLogic(){
        this.tutorialManager = new TutorialManager();
        this.highscoreManager = new HighscoreManager();
        this.settings = new Settings();
        this.audio = new Audio();
        loadAllImages();
    }

    private void loadAllImages(){
        iconImages.put("virus", loadImage("/images/Virus_1.png"));
        iconImages.put("trojaner", loadImage("/images/Trojaner_1.png"));
        iconImages.put("phishing", loadImage("/images/Phishing_1.png"));
        iconImages.put("firewall", loadImage("/images/firewall_1.png"));
        iconImages.put("antivirus", loadImage("/images/antivirus_1.png"));
        iconImages.put("update", loadImage("/images/updates_1.png"));
        zipBombImage = loadImage("/images/zipbomb_1.png");
    }

    private Image loadImage(String resourcePath){
        if (resourcePath == null || resourcePath.isBlank()) {
            return null;
        }
        try (InputStream is = GameLogic.class.getResourceAsStream(resourcePath)) {
            if (is == null) {
                System.err.println("Bild nicht gefunden: " + resourcePath);
                return null;
            }
            return ImageIO.read(is);
        } catch (IOException e) {
            System.err.println("Konnte Bild nicht laden: " + resourcePath);
            return null;
        }
    }

    public void startGame(Difficulty difficulty){
        this.difficulty = (difficulty != null) ? difficulty : Difficulty.EASY;
        this.score = 0;
        this.lives = 3;
        this.activeObjects.clear();
        this.timeSinceLastSpawnMS = this.difficulty.getSpawnInterval();
        this.errorFlashFrames = 0;
        this.lastComboBonus = 0;
        this.currentSwipeMalwareCount = 0;
        this.comboDisplayFrame = 0;

        pendingSpawns.clear();
        zipBombTutorialShown = false;

        audio.setVolume(settings.getVolume());

        if(!settings.isTutorialSkipped()){
            tutorialManager.startTutorial();
        } else{
            tutorialManager.skipTutorial(this);
        }
        setState(GameState.PLAYING);
        startTimerIfNeeded();
        audio.playBackgroundMusic();
    }

    public void pauseGame(){
        if ( state == GameState.PLAYING){
            setState(GameState.PAUSED);
        }
    }

    public void pauseForTutorial(){
        if (state == GameState.PLAYING){
            setState(GameState.TUT_PAUSED);
        }
    }

    public void resumeGame(){
        if (state == GameState.PAUSED || state == GameState.TUT_PAUSED){
            setState(GameState.PLAYING);
        }
    }

    public void updateLogic(){
        if (errorFlashFrames > 0) {
            errorFlashFrames--;
        }
        if (comboDisplayFrame > 0) {
            comboDisplayFrame--;
            if (comboDisplayFrame == 0) {
                lastComboBonus = 0;
            }
        }

        if (state != GameState.PLAYING){
            notifyView();
            return;
        }

        if (lives <= 0 && state != GameState.GAMEOVER) {
            gameOver();
            return;
        }

        timeSinceLastSpawnMS += TICK_MS;
        if (timeSinceLastSpawnMS >= difficulty.getSpawnInterval()){
            timeSinceLastSpawnMS = 0;
            spawnRandomIcon();
            if (state != GameState.PLAYING){
                notifyView();
                return;
            }
        }

        Iterator<Icon> iterator = activeObjects.iterator();
        while(iterator.hasNext()){
            Icon icon = iterator.next();
            icon.updatePosition();

            if (icon instanceof ZipBomb zb) {
                if (zb.canSplit() && !zipBombTutorialShown && icon.getYPos() <= playfieldHeight * 0.30) {
                    zipBombTutorialShown = true;
                    tutorialManager.showSingleIconTutorial(icon, this);
                    if (state == GameState.TUT_PAUSED) {
                        notifyView();
                        return;
                    }
                }
            } else if (icon.getYPos() <= playfieldHeight * 0.35) {
                tutorialManager.checkAndPause(icon, this);
                if (state == GameState.TUT_PAUSED) {
                    notifyView();
                    return;
                }
            }

            if (icon.getYPos() > playfieldHeight + 20 && icon.velocity > 0) {
                icon.onMissed(this);
                iterator.remove();
            }
        }

        flushPendingSpawns();

        if (lives <= 0 && state != GameState.GAMEOVER){
            gameOver();
        }
        notifyView();
    }

    public void handleSlice(Line2D line){
        if (line == null) {
            return;
        }
        if (state == GameState.TUT_PAUSED) {
            Icon tutIcon = tutorialManager.getCurrentTutorialIcon();
            if (tutIcon instanceof Malware && tutIcon.checkCollision(line)){
                tutIcon.onSliced(this);
                audio.playSliceSound();
                activeObjects.remove(tutIcon);
                flushPendingSpawns();
                tutorialManager.nextStep(this);
                notifyView();
            }
            return;
        }
        if (state != GameState.PLAYING){
            return;
        }

        Iterator<Icon> iterator = activeObjects.iterator();

        while (iterator.hasNext()) {
            Icon icon = iterator.next();
            if (!icon.isSliced() && icon.checkCollision(line)) {
                icon.onSliced(this);
                if (icon instanceof Malware) {
                    audio.playSliceSound();
                    currentSwipeMalwareCount++;
                    if (currentSwipeMalwareCount == 3) {
                        int bonus = 150;
                        addScore(bonus);
                        lastComboBonus = bonus;
                        comboDisplayFrame = 60;
                    } else if (currentSwipeMalwareCount > 3) {
                        addScore(50);
                        lastComboBonus += 50;
                        comboDisplayFrame = 60;
                    }
                } else if (icon instanceof SafetyMeasures) {
                    audio.playErrorSound();
                    errorFlashFrames = 12;
                }
                iterator.remove(); // Muss NACH dem if/else-Block stehen!
            }
        }

        flushPendingSpawns();
        notifyView();
    }

    private void flushPendingSpawns() {
        if (!pendingSpawns.isEmpty()) {
            activeObjects.addAll(pendingSpawns);
            pendingSpawns.clear();
        }
    }

    private boolean hasActiveBigZipBomb() {
        for (Icon icon : activeObjects) {
            if (icon instanceof ZipBomb zb && zb.canSplit()) {
                return true;
            }
        }
        return false;
    }

    public void addScore(int points){
        if (points > 0){
            this.score += points;
        }
    }

    public void looseLife(){
        if (lives > 0){
            lives--;
        }
        if (lives <= 0){
            lives = 0;
            gameOver();
        }
    }
    
    public void gameOver(){
        if (state == GameState.GAMEOVER){
            return;
        }
        setState(GameState.GAMEOVER);
        stopGameLoop();
        audio.stopBackgroundMusic();
        highscoreManager.updateHighscore(score);
        notifyView();
    }

    public void returnToMenu(){
        stopGameLoop();
        audio.stopBackgroundMusic();
        activeObjects.clear();
        pendingSpawns.clear();
        setState(GameState.MENU);
        notifyView();
    }

    public void stopGameLoop() {
        if (gameLoop != null) {
            gameLoop.stop();
            gameLoop = null;
        }
    }

    public void spawnRandomIcon(){
        int margin = 110;
        int usableWidth = Math.max(200, playfieldWidth - (2 * margin));
        double startX = margin + random.nextInt(usableWidth);
        double startY = playfieldHeight - 10;

        double centerOffset = (playfieldWidth / 2.0) - startX;
        double velocityX = (centerOffset / 120.0) + (random.nextDouble() - 0.5) * 1.5;
        double baseVelocityY = -(12.5 + random.nextDouble() * 2.5) * Math.sqrt(difficulty.getSpeedMultiplier());

        // ZIP-Bomb: nur auf SCHWER, ab 5000 Punkten (und nicht während der ersten 2 Pflicht-Schritte)
        if ((!tutorialManager.isActive() || tutorialManager.getCurrStep() >= 2)
                && difficulty == Difficulty.HARD
                && score >= 5000) {
            if (!zipBombTutorialShown && !hasActiveBigZipBomb()) {
                ZipBomb tutBomb = new ZipBomb(startX, startY, baseVelocityY, velocityX, zipBombImage, true);
                tutBomb.velocity = -Math.sqrt(2.0 * tutBomb.gravity * (playfieldHeight * 0.72));
                activeObjects.add(tutBomb);
                return;
            } else if (zipBombTutorialShown && random.nextDouble() < 0.15) {
                activeObjects.add(new ZipBomb(startX, startY, baseVelocityY, velocityX, zipBombImage, true));
                return;
            }
        }

        Icon spawned;
        if (tutorialManager.isActive() && tutorialManager.getCurrStep() == 0){
            spawned = createMalware(startX, startY, baseVelocityY, velocityX);
        } else if(tutorialManager.isActive() && tutorialManager.getCurrStep() == 1){
            spawned = createSafetyMeasures(startX, startY, baseVelocityY, velocityX);
        } else if(random.nextDouble() < 0.70) {
            spawned = createMalware(startX, startY, baseVelocityY, velocityX);
        } else {
            spawned = createSafetyMeasures(startX, startY, baseVelocityY, velocityX);
        }

        if (tutorialManager.needsExplanation(spawned)) {
            spawned.velocity = -Math.sqrt(2.0 * spawned.gravity * (playfieldHeight * 0.72));
        }

        activeObjects.add(spawned);
    }

    private Malware createMalware(double x, double y, double vy, double vx){
        int type = random.nextInt(3);
        return switch (type){
            case 0 -> new Malware(
                "Virus",
                "Ein Computervirus schleicht sich in andere Programme ein, macht den PC langsam oder zerstört Daten. "
                + "Du fängst ihn dir oft über fremde USB-Sticks, unsichere Downloads oder zweifelhafte E-Mail-Anhänge ein. Zerschneide ihn!", 
                x,y,vy,vx, 100, iconImages.get("virus")
            );
            case 1 -> new Malware(
                "Trojaner",
                "Ein Trojaner tarnt sich als harmloses Programm oder kostenloses Spiel, spioniert aber heimlich Passwörter und Daten aus. "
                + "Oft versteckt er sich in gefälschten Downloads, illegalen Apps oder Cheat-Tools aus dem Internet. Zerschneide ihn!",
                x,y,vy,vx,150,iconImages.get("trojaner")
            );
            default -> new Malware(
                "Phishing Mail",
                "Eine Phishing Mail ist eine gefälschte Nachricht, die so tut, als käme sie von einer Bank, einem Shop oder einem Spiel. "
                + "Sie kommt per E-Mail, SMS oder Chat und will mit Druck deine Passwörter klauen. Zerschneide sie!",
                x,y,vy,vx,120,iconImages.get("phishing")
            );
        };
    }

    private SafetyMeasures createSafetyMeasures(double x, double y, double vy, double vx){
        int type = random.nextInt(3);
        return switch (type){
            case 0 -> new SafetyMeasures(
                "Firewall",
                "Eine Firewall arbeitet wie ein Schutzschild für deinen PC und blockiert gefährliche Angriffe aus dem Internet. "
                + "Sie ist meistens schon direkt im Betriebssystem oder im WLAN-Router eingebaut und sollte immer an bleiben. Nicht zerschneiden!", 
                x,y,vy,vx, iconImages.get("firewall")
            );
            case 1 -> new SafetyMeasures(
                "Antivirus",
                "Ein Antivirenprogramm sucht ständig nach Schadsoftware und blockiert Viren oder Trojaner, bevor sie Schaden anrichten. "
                + "Du bekommst es direkt im Betriebssystem oder als geprüfte App von bekannten Herstellern. Lass es herunterfallen!",
                x,y,vy,vx,iconImages.get("antivirus")
            );
            default -> new SafetyMeasures(
                "System Updates",
                "System Updates schließen gefährliche Sicherheitslücken in Apps und im Betriebssystem, bevor Angreifer sie ausnutzen können. "
                + "Du bekommst sie direkt über die Einstellungen oder den offiziellen App Store. Lass es herunterfallen!",
                x,y,vy,vx,iconImages.get("update")
            );
        };
    }

    private void startTimerIfNeeded(){
        stopGameLoop();
        gameLoop = new Timer(TICK_MS, e -> updateLogic());
        gameLoop.start();
    }

    private void setState(GameState newState){
        this.state = newState;
    }

    private void notifyView() {
        if (onStateChangedCallback != null){
            onStateChangedCallback.run();
        }
    }

    public void spawnZipBombSplit(double originX, double originY) {
        int count = 10;
        double centerX = originX + 16; // gleicht den Größenunterschied 96 -> 64 px aus
        double centerY = originY + 16;
        for (int i = 0; i < count; i++) {
            // Fächerförmig nach links/rechts verteilen (-6.5 bis +6.5 + leichtes Zufalls-Jitter)
            double spread = -6.5 + (i * (13.0 / (count - 1))) + (Math.random() * 1.2 - 0.6);
            double upwardSpeed = -(5.5 + Math.random() * 3.0);
            pendingSpawns.add(new ZipBomb(centerX, centerY, upwardSpeed, spread, zipBombImage, false));
        }
    }

    public void setOnStateChangedCallback(Runnable callback) {
        this.onStateChangedCallback = callback;
    }

    public void setPlayfieldSize(int width, int heigth){
        if (width > 200 && heigth > 200){
            this.playfieldWidth = width;
            this.playfieldHeight = heigth;
        }
    }

    public int getScore(){
        return score;
    }

    public int getLives(){
        return lives;
    }

    public GameState getState(){
        return state;
    }

    public Difficulty getDifficulty(){
        return difficulty;
    }

    public float getVolume() {
        return settings.getVolume();
    }

    public int getHighscore(){
        return highscoreManager.getHighscore();
    }

    public List<Icon> getActiveObjects(){
        return Collections.unmodifiableList(activeObjects);
    }

    public TutorialManager getTutorialManager(){
        return tutorialManager;
    }

    public HighscoreManager getHighscoreManager(){
        return highscoreManager;
    }

    public Settings getSettings(){
        return settings;
    }

    public Audio getAudio(){
        return audio;
    }

    public boolean isErrorFlashActive(){
        return errorFlashFrames > 0;
    }

    public int getLastCombo(){
        return lastComboBonus;
    }

    void addIcon(Icon icon){
        if (icon != null) {
            activeObjects.add(icon);
        }
    }

    public void startSwipe(){
        currentSwipeMalwareCount = 0;
    }

    public void endSwipe(){
        currentSwipeMalwareCount = 0;
    }
}