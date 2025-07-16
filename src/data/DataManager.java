
package data;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class DataManager<T extends Serializable> {
    private final String filePath;

    public DataManager(String fileName) {
        this.filePath = fileName;
    }

    // usa una lista (colección) para mantener los datos
    @SuppressWarnings("unchecked")
    public List<T> load() {
        File file = new File(filePath);
        if (!file.exists()) {
            return new ArrayList<>(); // devuelve una lista vacía si el archivo aún no existe
        }

        // manejo de excepciones para la entrada de archivos
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filePath))) {
            return (List<T>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error al cargar los datos desde " + filePath + ": " + e.getMessage());
            return new ArrayList<>(); // devuelve una lista vacía en caso de error
        }
    }

    public void save(List<T> data) {
        // manejo de excepciones para la salida de archivos
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filePath))) {
            oos.writeObject(data);
        } catch (IOException e) {
            System.err.println("Error al guardar los datos en " + filePath + ": " + e.getMessage());
        }
    }
}
