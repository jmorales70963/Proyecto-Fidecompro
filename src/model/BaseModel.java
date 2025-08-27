
package model;

import java.io.Serializable;

// implementamos serializable para que los objetos que hereden de aquí
// se puedan guardar en archivos o enviar por la red.
public abstract class BaseModel implements Serializable {
    
    protected String id;

    public BaseModel(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    // este método puede ser sobreescrito por las clases hijas
    public String getDisplayText() {
        return "ID: " + id;
    }
}
