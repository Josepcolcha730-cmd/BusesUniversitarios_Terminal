package modelo;

import java.time.LocalDate;
import java.time.LocalTime;

public class Viaje {
    private String id;
    private LocalDate fecha;
    private LocalTime horaSalida;
    private int duracionEstimadaMinutos;
    private EstadoViaje estado;
    private Ruta ruta;
    private Bus bus;
    private Conductor conductor;

    public Viaje(String id, Ruta ruta, Bus bus, Conductor conductor, LocalDate fecha, LocalTime horaSalida) {
        this.id = id;
        this.ruta = ruta;
        this.bus = bus;
        this.conductor = conductor;
        this.fecha = fecha;
        this.horaSalida = horaSalida;
        this.duracionEstimadaMinutos = ruta != null ? ruta.calcularDuracionTotal() : 0;
        this.estado = EstadoViaje.PROGRAMADO;
    }

    public LocalTime calcularHoraFinEstimada() {
        int duracion = ruta != null ? ruta.calcularDuracionTotal() : duracionEstimadaMinutos;
        return horaSalida.plusMinutes(duracion);
    }

    public boolean seSolapaCon(Viaje otro) {
        if (otro == null || !this.fecha.equals(otro.fecha)) {
            return false;
        }
        if (this.estado == EstadoViaje.CANCELADO || otro.estado == EstadoViaje.CANCELADO) {
            return false;
        }
        LocalTime inicioA = this.horaSalida;
        LocalTime finA = this.calcularHoraFinEstimada();
        LocalTime inicioB = otro.horaSalida;
        LocalTime finB = otro.calcularHoraFinEstimada();

        return inicioA.isBefore(finB) && inicioB.isBefore(finA);
    }

    public void cambiarEstado(EstadoViaje nuevoEstado) {
        if (!this.estado.puedeTransicionarA(nuevoEstado)) {
            throw new IllegalStateException(
                    "Transición no permitida de " + this.estado + " a " + nuevoEstado);
        }
        this.estado = nuevoEstado;
    }

    public String getId() {
        return id;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public LocalTime getHoraSalida() {
        return horaSalida;
    }

    public void setHoraSalida(LocalTime horaSalida) {
        this.horaSalida = horaSalida;
    }

    public int getDuracionEstimadaMinutos() {
        return ruta != null ? ruta.calcularDuracionTotal() : duracionEstimadaMinutos;
    }

    public EstadoViaje getEstado() {
        return estado;
    }

    public Ruta getRuta() {
        return ruta;
    }

    public void setRuta(Ruta ruta) {
        this.ruta = ruta;
        this.duracionEstimadaMinutos = ruta != null ? ruta.calcularDuracionTotal() : 0;
    }

    public Bus getBus() {
        return bus;
    }

    public void setBus(Bus bus) {
        this.bus = bus;
    }

    public Conductor getConductor() {
        return conductor;
    }

    public void setConductor(Conductor conductor) {
        this.conductor = conductor;
    }

    @Override
    public String toString() {
        return id + " | Ruta: " + ruta.getCodigo() + " | Bus: " + bus.getCodigo()
                + " | Cond: " + conductor.getCedula() + " | " + fecha + " " + horaSalida
                + " -> " + calcularHoraFinEstimada() + " [" + estado + "]";
    }
}
