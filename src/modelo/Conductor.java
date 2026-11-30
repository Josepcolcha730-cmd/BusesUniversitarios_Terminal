package modelo;

import java.time.LocalDate;

public class Conductor {
    private String cedula;
    private String nombreCompleto;
    private String numeroLicencia;
    private LocalDate fechaVencimientoLicencia;
    private String telefono;
    private EstadoAptitud estadoAptitud;

    public Conductor(String cedula, String nombre, String licencia, LocalDate fecha, String telefono) {
        this.cedula = cedula;
        this.nombreCompleto = nombre;
        this.numeroLicencia = licencia;
        this.fechaVencimientoLicencia = fecha;
        this.telefono = telefono;
        recalcularAptitud();
    }

    public boolean verificarVigenciaLicencia(LocalDate fecha) {
        if (fechaVencimientoLicencia == null || fecha == null) {
            return false;
        }
        return !fechaVencimientoLicencia.isBefore(fecha);
    }

    public final boolean recalcularAptitud() {
        this.estadoAptitud = verificarVigenciaLicencia(LocalDate.now())
                ? EstadoAptitud.APTO
                : EstadoAptitud.NO_APTO;
        return this.estadoAptitud == EstadoAptitud.APTO;
    }

    public boolean estaApto() {
        return recalcularAptitud();
    }

    public String getCedula() {
        return cedula;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public String getNumeroLicencia() {
        return numeroLicencia;
    }

    public void setNumeroLicencia(String numeroLicencia) {
        this.numeroLicencia = numeroLicencia;
    }

    public LocalDate getFechaVencimientoLicencia() {
        return fechaVencimientoLicencia;
    }

    public void setFechaVencimientoLicencia(LocalDate fechaVencimientoLicencia) {
        this.fechaVencimientoLicencia = fechaVencimientoLicencia;
        recalcularAptitud();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public EstadoAptitud getEstadoAptitud() {
        recalcularAptitud();
        return estadoAptitud;
    }

    @Override
    public String toString() {
        return cedula + " | " + nombreCompleto + " | Lic: " + numeroLicencia
                + " (Vence: " + fechaVencimientoLicencia + ") | Tel: " + telefono
                + " | " + getEstadoAptitud();
    }
}
