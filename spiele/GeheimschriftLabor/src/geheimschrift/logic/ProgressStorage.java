package geheimschrift.logic;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.util.Properties;

/**
 * Lädt und speichert den Fortschritt in einer kleinen Textdatei.
 * Gespeichert werden nur Sterne und der Tonstatus.
 */
public class ProgressStorage {

    private static final String DEFAULT_FOLDER = ".darkit";
    private static final String DEFAULT_FILE = "geheimschrift-labor.properties";

    private final File file;

    /** Speicherort im Benutzerordner: ~/.darkit/geheimschrift-labor.properties */
    public ProgressStorage() {
        this(new File(new File(System.getProperty("user.home"), DEFAULT_FOLDER), DEFAULT_FILE));
    }

    /** Eigener Speicherort, für die Tests. */
    public ProgressStorage(File file) {
        this.file = file;
    }

    /**
     * Lädt den Fortschritt. Diese Methode wirft nie eine Exception:
     * Fehlt die Datei oder ist sie kaputt, gebe ich einfach einen neuen Fortschritt
     * mit 0 Sternen zurück. So kann das Spiel nicht beim Start abstürzen.
     */
    public Progress load() {
        Progress progress = new Progress();
        if (file == null || !file.isFile()) {
            return progress;
        }
        Properties props = new Properties();
        try (Reader reader = new FileReader(file)) {
            props.load(reader);
        } catch (IOException | IllegalArgumentException e) {
            // Datei kaputt oder nicht lesbar -> Standardwerte
            return new Progress();
        }
        for (int level = 1; level <= Progress.LEVEL_COUNT; level++) {
            progress.setStars(level, readNumber(props, "level" + level + ".stars"));
        }
        String sound = props.getProperty("sound", "true").trim();
        progress.setSoundOn(!sound.equalsIgnoreCase("false"));
        return progress;
    }

    /**
     * Speichert den Fortschritt
     *
     * @throws IOException wenn nicht geschrieben werden kann (die GUI zeigt dann einen Hinweis)
     */
    public void save(Progress progress) throws IOException {
        if (progress == null) {
            return;
        }
        File folder = file.getParentFile();
        if (folder != null && !folder.exists() && !folder.mkdirs()) {
            throw new IOException("Ordner konnte nicht angelegt werden: " + folder);
        }
        Properties props = new Properties();
        for (int level = 1; level <= Progress.LEVEL_COUNT; level++) {
            props.setProperty("level" + level + ".stars", String.valueOf(progress.getStars(level)));
        }
        props.setProperty("sound", String.valueOf(progress.isSoundOn()));
        try (Writer writer = new FileWriter(file)) {
            props.store(writer, "Geheimschrift-Labor Fortschritt");
        }
    }

    public File getFile() {
        return file;
    }

    /**
     * Liest eine Zahl aus der Datei.
     * Zu große oder negative Werte begrenzt Progress.setStars später auf 0 bis 3.
     */
    private int readNumber(Properties props, String name) {
        String value = props.getProperty(name);
        if (value == null) {
            return 0;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
