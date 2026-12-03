package files;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ScoreBoardManager {
    public static final int MAX_ENTRIES = 10;

    private final File file;
    private List<ScoreEntry> entries = new ArrayList<>();

    public ScoreBoardManager(File file) {
        this.file = file;
        load();
    }

    public List<ScoreEntry> getEntries() {
        return Collections.unmodifiableList(entries);
    }

    public boolean qualifies(int score) {
        return score > 0
                && (entries.size() < MAX_ENTRIES || score > entries.get(entries.size() - 1).getScore());
    }

    public void add(ScoreEntry entry) throws IOException {
        entries.add(entry);
        Collections.sort(entries);
        while (entries.size() > MAX_ENTRIES) {
            entries.remove(entries.size() - 1);
        }
        save();
    }

    @SuppressWarnings("unchecked")
    private void load() {
        if (!file.exists()) {
            return;
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            entries = new ArrayList<>((List<ScoreEntry>) in.readObject());
            Collections.sort(entries);
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            entries = new ArrayList<>();
        }
    }

    private void save() throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(file))) {
            out.writeObject(new ArrayList<>(entries));
        }
    }
}
