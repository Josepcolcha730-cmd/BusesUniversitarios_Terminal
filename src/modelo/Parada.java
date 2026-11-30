package modelo;

public class Parada {
    private String id;
    private String nombre;
    private String ubicacionReferencia;

    public Parada(String id, String nombre, String ubicacionReferencia) {
        this.id = id;
        this.nombre = nombre;
        this.ubicacionReferencia = ubicacionReferencia;
    }

    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getUbicacionReferencia() {
        return ubicacionReferencia;
    }

    public void setUbicacionReferencia(String ubicacionReferencia) {
        this.ubicacionReferencia = ubicacionReferencia;
    }

    @Override
    public String toString() {
        return id + " - " + nombre + " (" + ubicacionReferencia + ")";
    }
}
