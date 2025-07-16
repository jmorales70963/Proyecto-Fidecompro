
package model;

import java.io.Serializable;

// clase base para los modelos para demostrar la herencia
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

    // este método será sobrescrito por las subclases (polimorfismo)
    public abstract String getDisplayText();
}
