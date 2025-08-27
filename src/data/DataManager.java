
package data;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

// esta clase es genérica, puede guardar cualquier tipo de objeto
// siempre y cuando ese objeto implemente la interfaz 'serializable'
public class DataManager<T extends Serializable> {

    private final String filePath;

    public DataManager(String fileName) {
        this.filePath = fileName;
    }

    @SuppressWarnings("unchecked")
    public List<T> load() {
        // si el archivo no existe, devolvemos una lista vacía para evitar errores
        File file = new File(filePath);
        if (!file.exists()) {
            return new ArrayList<>();
        }

        // usamos try-with-resources para que los 'streams' se cierren solos
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filePath))) {
            return (List<T>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("error al cargar los datos desde " + filePath + ": " + e.getMessage());
            // en caso de error, devolvemos una lista vacía para que el programa pueda continuar
            return new ArrayList<>();
        }
    }

    public void save(List<T> data) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filePath))) {
            oos.writeObject(data);
        } catch (IOException e) {
            System.err.println("error al guardar los datos en " + filePath + ": " + e.getMessage());
        }
    }
}
