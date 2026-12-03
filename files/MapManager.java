package files;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import model.GameMap;

public class MapManager {
    public static final File MAPS_DIR = new File("maps");
    private static final String EXTENSION = ".txt";

    public GameMap create(File file) throws IOException {
        List<String> lines = Files.readAllLines(file.toPath(), StandardCharsets.UTF_8);
        return new GameMap(lines);
    }

    public GameMap load(String mapName) throws IOException {
        return create(new File(MAPS_DIR, mapName + EXTENSION));
    }

    public List<String> listMaps() {
        List<String> names = new ArrayList<>();
        File[] mapFiles = MAPS_DIR.listFiles((dir, name) -> name.endsWith(EXTENSION));
        if (mapFiles != null) {
            for (File f : mapFiles) {
                String name = f.getName();
                names.add(name.substring(0, name.length() - EXTENSION.length()));
            }
        }
        Collections.sort(names);
        return names;
    }
}
