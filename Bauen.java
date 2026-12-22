import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;

public class Bauen {
    static final Path OUT = Path.of("out", "classes");

    public static void main(String[] args) throws IOException {
        loeschen(Path.of("out"));
        Files.createDirectories(OUT);

        List<Path> quellordner = new ArrayList<>();
        List<Path> ressourcenordner = new ArrayList<>();
        quellordner.add(Path.of("src", "main", "java"));

        try (Stream<Path> spiele = Files.list(Path.of("spiele"))) {
            for (Path spiel : spiele.filter(Files::isDirectory).sorted().toList()) {
                if (Files.isDirectory(spiel.resolve("src/main/java"))) {
                    quellordner.add(spiel.resolve("src/main/java"));
                } else {
                    quellordner.add(spiel.resolve("src"));
                }
                if (Files.isDirectory(spiel.resolve("src/main/resources"))) {
                    ressourcenordner.add(spiel.resolve("src/main/resources"));
                }
                if (Files.isDirectory(spiel.resolve("resources"))) {
                    ressourcenordner.add(spiel.resolve("resources"));
                }
                System.out.println("Spiel gefunden: " + spiel.getFileName());
            }
        }
        ressourcenordner.addAll(quellordner);

        List<String> befehl = new ArrayList<>(List.of("--release", "21", "-encoding", "UTF-8", "-d", OUT.toString()));
        for (Path ordner : quellordner) {
            for (Path datei : dateien(ordner)) {
                if (datei.toString().endsWith(".java")) {
                    befehl.add(datei.toString());
                }
            }
        }

        Map<String, Path> ressourcen = new HashMap<>();
        boolean doppelt = false;
        for (Path ordner : ressourcenordner) {
            for (Path datei : dateien(ordner)) {
                String name = ordner.relativize(datei).toString().replace('\\', '/');
                if (name.endsWith(".java") || name.endsWith(".DS_Store")) {
                    continue;
                }
                if (ressourcen.containsKey(name)) {
                    System.out.println("Doppelte Datei: " + name + " in " + ressourcen.get(name) + " und " + ordner);
                    doppelt = true;
                }
                ressourcen.put(name, datei);
            }
        }
        if (doppelt) {
            System.out.println("Abbruch: Zwei Spiele benutzen den gleichen Dateipfad. Bitte die Dateien in einen eigenen Ordner legen.");
            System.exit(1);
        }

        JavaCompiler javac = ToolProvider.getSystemJavaCompiler();
        if (javac == null) {
            System.out.println("Abbruch: Kein javac gefunden. Bitte ein JDK 21 benutzen.");
            System.exit(1);
        }
        if (javac.run(null, null, null, befehl.toArray(new String[0])) != 0) {
            System.out.println("Abbruch: Fehler beim Kompilieren.");
            System.exit(1);
        }

        for (Map.Entry<String, Path> eintrag : ressourcen.entrySet()) {
            Path ziel = OUT.resolve(eintrag.getKey());
            Files.createDirectories(ziel.getParent());
            Files.copy(eintrag.getValue(), ziel, StandardCopyOption.REPLACE_EXISTING);
        }

        java.util.spi.ToolProvider jar = java.util.spi.ToolProvider.findFirst("jar").orElseThrow();
        int ergebnis = jar.run(System.out, System.err, "--create", "--file", "darkIT.jar",
                "--main-class", "darkit.DarkIT", "-C", OUT.toString(), ".");
        if (ergebnis != 0) {
            System.out.println("Abbruch: JAR konnte nicht erstellt werden.");
            System.exit(1);
        }
        System.out.println("Fertig: darkIT.jar (Start mit spiel.sh oder spiel.bat)");
    }

    static List<Path> dateien(Path ordner) throws IOException {
        if (!Files.isDirectory(ordner)) {
            return List.of();
        }
        try (Stream<Path> alle = Files.walk(ordner)) {
            return alle.filter(Files::isRegularFile).sorted().toList();
        }
    }

    static void loeschen(Path ordner) throws IOException {
        if (!Files.exists(ordner)) {
            return;
        }
        try (Stream<Path> alle = Files.walk(ordner)) {
            for (Path p : alle.sorted(Comparator.reverseOrder()).toList()) {
                Files.delete(p);
            }
        }
    }
}
