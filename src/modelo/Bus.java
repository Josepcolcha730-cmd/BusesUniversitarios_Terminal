package modelo;

public class Bus {
    private String codigo;
    private String placa;
    private int capacidad;
    private EstadoBus estado;

    public Bus(String codigo, String placa, int capacidad, EstadoBus estado) {
        this.codigo = codigo;
        this.placa = placa;
        this.capacidad = capacidad;
        this.estado = estado != null ? estado : EstadoBus.ACTIVO;
    }

    public boolean estaActivo() {
        return this.estado == EstadoBus.ACTIVO;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getPlaca() {
        return placa;
    }

    public void setPlaca(String placa) {
        this.placa = placa;
    }

    public int getCapacidad() {
        return capacidad;
    }

    public void setCapacidad(int capacidad) {
        this.capacidad = capacidad;
    }

    public EstadoBus getEstado() {
        return estado;
    }

    public void setEstado(EstadoBus estado) {
        this.estado = estado;
    }

    @Override
    public String toString() {
        return codigo + " | Placa: " + placa + " | Cap: " + capacidad + " | Estado: " + estado;
    }
}
