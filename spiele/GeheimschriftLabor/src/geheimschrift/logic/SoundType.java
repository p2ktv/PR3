package geheimschrift.logic;

/**
 * Die Töne, die die Logik bei der GUI anfordern kann.
 * Die Logik spielt selbst nichts ab, sie sagt nur Bescheid.
 */
public enum SoundType {
    ROTATE,
    CORRECT,
    WRONG,
    LEVEL_DONE,
    LEVEL_LOST,
    SURPRISE
}
