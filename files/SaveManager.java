package files;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import model.GameModel;

public class SaveManager {
    public static final String EXTENSION = "pacsave";

    public void save(GameModel model, File file) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(file))) {
            out.writeObject(model);
        }
    }

    public GameModel load(File file) throws IOException {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            return (GameModel) in.readObject();
        } catch (ClassNotFoundException | ClassCastException e) {
            throw new IOException("Not a valid save file.", e);
        }
    }
}
