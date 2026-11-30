package negocio;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import modelo.EstadoViaje;
import modelo.Viaje;

public class GestorViajes {
    private final List<Viaje> viajes;
    private final GestorFlota gestorFlota;
    private final GestorRutas gestorRutas;

    public GestorViajes(GestorFlota gestorFlota, GestorRutas gestorRutas) {
        this.viajes = new ArrayList<>();
        this.gestorFlota = gestorFlota;
        this.gestorRutas = gestorRutas;
        if (this.gestorFlota != null) {
            this.gestorFlota.setGestorViajes(this);
        }
        if (this.gestorRutas != null) {
            this.gestorRutas.setGestorViajes(this);
        }
    }

    // RF-07: Programar viaje con validación de no solapamiento
    public void programarViaje(Viaje viaje) throws ReglaNegocioException {
        if (viaje == null || !Validador.validarTextoNoVacio(viaje.getId())) {
            throw new ReglaNegocioException("El ID del viaje es obligatorio.");
        }
        if (buscarViajePorId(viaje.getId()) != null) {
            throw new ReglaNegocioException("Ya existe un viaje con el ID: " + viaje.getId());
        }
        if (viaje.getRuta() == null || gestorRutas.buscarRutaPorCodigo(viaje.getRuta().getCodigo()) == null) {
            throw new ReglaNegocioException("La ruta seleccionada no es válida.");
        }
        if (!Validador.validarFechas(viaje.getFecha()) || viaje.getHoraSalida() == null) {
            throw new ReglaNegocioException("La fecha y hora de salida son obligatorias.");
        }
        gestorFlota.validarDisponibilidad(viaje.getBus(), viaje.getConductor());

        if (detectarSolapamiento(viaje, null)) {
            throw new ReglaNegocioException(
                    "Conflicto de horario: el bus o el conductor ya tienen un viaje asignado en ese intervalo.");
        }
        viajes.add(viaje);
    }

    public void actualizarHorarioViaje(String id, LocalDate nuevaFecha, LocalTime nuevaHoraSalida)
            throws ReglaNegocioException {
        Viaje viaje = buscarViajePorId(id);
        if (viaje == null) {
            throw new ReglaNegocioException("No se encontró el viaje con ID: " + id);
        }
        if (!Validador.validarFechas(nuevaFecha) || nuevaHoraSalida == null) {
            throw new ReglaNegocioException("La fecha y hora de salida son obligatorias.");
        }
        Viaje prueba = new Viaje(viaje.getId(), viaje.getRuta(), viaje.getBus(),
                viaje.getConductor(), nuevaFecha, nuevaHoraSalida);
        if (detectarSolapamiento(prueba, viaje)) {
            throw new ReglaNegocioException(
                    "Conflicto de horario al reprogramar: el bus o conductor se solapa con otro viaje.");
        }
        viaje.setFecha(nuevaFecha);
        viaje.setHoraSalida(nuevaHoraSalida);
    }

    public void eliminarViaje(String id) throws ReglaNegocioException {
        Viaje viaje = buscarViajePorId(id);
        if (viaje == null) {
            throw new ReglaNegocioException("No se encontró el viaje con ID: " + id);
        }
        viajes.remove(viaje);
    }

    public boolean detectarSolapamiento(Viaje nuevoViaje, Viaje excluirViaje) {
        for (Viaje existente : viajes) {
            if (existente == excluirViaje) {
                continue;
            }
            if (existente.seSolapaCon(nuevoViaje)) {
                boolean mismoBus = existente.getBus().getCodigo()
                        .equalsIgnoreCase(nuevoViaje.getBus().getCodigo());
                boolean mismoConductor = existente.getConductor().getCedula()
                        .equalsIgnoreCase(nuevoViaje.getConductor().getCedula());
                if (mismoBus || mismoConductor) {
                    return true;
                }
            }
        }
        return false;
    }

    // RF-08: Actualizar estado del viaje mediante máquina de estados
    public void cambiarEstadoViaje(String id, EstadoViaje estado) throws ReglaNegocioException {
        Viaje viaje = buscarViajePorId(id);
        if (viaje == null) {
            throw new ReglaNegocioException("No se encontró el viaje con ID: " + id);
        }
        try {
            viaje.cambiarEstado(estado);
        } catch (IllegalStateException ex) {
            throw new ReglaNegocioException(ex.getMessage());
        }
    }

    public List<Viaje> listarViajesPorFecha(LocalDate fecha) {
        List<Viaje> resultado = new ArrayList<>();
        if (fecha == null) {
            return resultado;
        }
        for (Viaje v : viajes) {
            if (v.getFecha().equals(fecha)) {
                resultado.add(v);
            }
        }
        return resultado;
    }

    public Viaje buscarViajePorId(String id) {
        if (!Validador.validarTextoNoVacio(id)) {
            return null;
        }
        for (Viaje v : viajes) {
            if (v.getId().equalsIgnoreCase(id.trim())) {
                return v;
            }
        }
        return null;
    }

    public List<Viaje> getTodosLosViajes() {
        return new ArrayList<>(viajes);
    }
}
