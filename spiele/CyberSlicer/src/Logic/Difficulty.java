package Logic;

//* Definiert die Drei Schwierigkeitsstufen für Cyberslicer */
public enum Difficulty {
    EASY(1800, 1.0),
    MEDIUM(1200, 1.3),
    HARD(800, 1.6);

    private final int spawnIntervalMS;
    private final double speedMulitplier;

    Difficulty(int spawnIntervalMS, double speedMulitplier){
        this.spawnIntervalMS = spawnIntervalMS;
        this.speedMulitplier = speedMulitplier;
    }

    //* Gibt die Intervalle zwischen zwei Iconspawns in Millisekunden zurück */
    public int getSpawnInterval(){
        return spawnIntervalMS;
    }

    //* Gibt den Geschwindigkeitsfaktor für die Icons zurück */
    public double getSpeedMultiplier(){
        return speedMulitplier;
    }
    
}
