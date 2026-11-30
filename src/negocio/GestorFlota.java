package negocio;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import modelo.Bus;
import modelo.Conductor;
import modelo.EstadoBus;
import modelo.EstadoViaje;
import modelo.Viaje;

public class GestorFlota {
    private final List<Bus> buses;
    private final List<Conductor> conductores;
    private GestorViajes gestorViajes;

    public GestorFlota() {
        this.buses = new ArrayList<>();
        this.conductores = new ArrayList<>();
    }

    public void setGestorViajes(GestorViajes gestorViajes) {
        this.gestorViajes = gestorViajes;
    }

    // RF-01: Registrar y validar bus en la flota
    public void registrarBus(Bus bus) throws ReglaNegocioException {
        if (bus == null || !Validador.validarTextoNoVacio(bus.getCodigo())) {
            throw new ReglaNegocioException("El código interno del bus es obligatorio.");
        }
        if (!Validador.validarPlaca(bus.getPlaca())) {
            throw new ReglaNegocioException("Formato de placa inválido (ejemplo válido: PBA-1234).");
        }
        if (!Validador.validarCapacidad(bus.getCapacidad())) {
            throw new ReglaNegocioException("La capacidad de pasajeros debe ser estrictamente mayor a cero.");
        }
        for (Bus existente : buses) {
            if (existente.getCodigo().equalsIgnoreCase(bus.getCodigo().trim())) {
                throw new ReglaNegocioException("Ya existe un bus registrado con el código: " + bus.getCodigo());
            }
            if (existente.getPlaca().equalsIgnoreCase(bus.getPlaca().trim())) {
                throw new ReglaNegocioException("Ya existe un bus registrado con la placa: " + bus.getPlaca());
            }
        }
        buses.add(bus);
    }

    public void actualizarDatosBus(String codigo, String nuevaPlaca, int nuevaCapacidad) throws ReglaNegocioException {
        Bus bus = buscarBusPorCodigoOPlaca(codigo);
        if (bus == null) {
            throw new ReglaNegocioException("No se encontró un bus con código o placa: " + codigo);
        }
        if (!Validador.validarPlaca(nuevaPlaca)) {
            throw new ReglaNegocioException("Formato de placa inválido (ejemplo válido: PBA-1234).");
        }
        if (!Validador.validarCapacidad(nuevaCapacidad)) {
            throw new ReglaNegocioException("La capacidad debe ser mayor a cero.");
        }
        for (Bus existente : buses) {
            if (existente != bus && existente.getPlaca().equalsIgnoreCase(nuevaPlaca.trim())) {
                throw new ReglaNegocioException("La placa " + nuevaPlaca + " ya está en uso por otro bus.");
            }
        }
        bus.setPlaca(nuevaPlaca.trim().toUpperCase());
        bus.setCapacidad(nuevaCapacidad);
    }

    public void eliminarBus(String codigo) throws ReglaNegocioException {
        Bus bus = buscarBusPorCodigoOPlaca(codigo);
        if (bus == null) {
            throw new ReglaNegocioException("No se encontró un bus con código o placa: " + codigo);
        }
        if (tieneViajesVigentes(bus)) {
            throw new ReglaNegocioException(
                    "No se puede eliminar el bus " + bus.getCodigo() + " porque tiene viajes Programados o En recorrido.");
        }
        buses.remove(bus);
    }

    // RF-02: Consultar y actualizar estado operativo del bus
    public void actualizarEstadoBus(String codigo, EstadoBus estado) throws ReglaNegocioException {
        Bus bus = buscarBusPorCodigoOPlaca(codigo);
        if (bus == null) {
            throw new ReglaNegocioException("No se encontró un bus con código o placa: " + codigo);
        }
        if (estado == EstadoBus.INACTIVO && tieneViajesVigentes(bus)) {
            throw new ReglaNegocioException(
                    "No se puede inactivar el bus " + bus.getCodigo() + " porque tiene viajes Programados o En recorrido.");
        }
        bus.setEstado(estado);
    }

    private boolean tieneViajesVigentes(Bus bus) {
        if (gestorViajes == null) {
            return false;
        }
        for (Viaje v : gestorViajes.getTodosLosViajes()) {
            if (v.getBus().getCodigo().equalsIgnoreCase(bus.getCodigo())
                    && (v.getEstado() == EstadoViaje.PROGRAMADO || v.getEstado() == EstadoViaje.EN_RECORRIDO)) {
                return true;
            }
        }
        return false;
    }

    // RF-03: Registrar conductor y verificar vigencia de licencia
    public void registrarConductor(Conductor conductor) throws ReglaNegocioException {
        if (conductor == null || !Validador.validarTextoNoVacio(conductor.getCedula())
                || !Validador.validarTextoNoVacio(conductor.getNombreCompleto())
                || !Validador.validarTextoNoVacio(conductor.getNumeroLicencia())) {
            throw new ReglaNegocioException("Todos los datos personales y de licencia del conductor son obligatorios.");
        }
        if (!Validador.validarLicencia(conductor.getFechaVencimientoLicencia())) {
            throw new ReglaNegocioException("La fecha de vencimiento de la licencia es obligatoria.");
        }
        if (!Validador.validarCedula(conductor.getCedula())) {
            throw new ReglaNegocioException("La cédula ingresada no es válida.");
        }
        for (Conductor existente : conductores) {
            if (existente.getCedula().equalsIgnoreCase(conductor.getCedula().trim())) {
                throw new ReglaNegocioException("Ya existe un conductor registrado con cédula: " + conductor.getCedula());
            }
        }
        conductor.estaApto();
        conductores.add(conductor);
    }

    public void actualizarConductor(String cedula, String nuevoNombre, String nuevaLicencia,
                                    LocalDate nuevoVencimiento, String nuevoTelefono) throws ReglaNegocioException {
        Conductor cond = buscarConductorPorCedula(cedula);
        if (cond == null) {
            throw new ReglaNegocioException("No se encontró conductor con cédula: " + cedula);
        }
        if (!Validador.validarTextoNoVacio(nuevoNombre) || !Validador.validarTextoNoVacio(nuevaLicencia)
                || !Validador.validarLicencia(nuevoVencimiento)) {
            throw new ReglaNegocioException("Nombre, licencia y fecha de vencimiento son obligatorios.");
        }
        cond.setNombreCompleto(nuevoNombre.trim());
        cond.setNumeroLicencia(nuevaLicencia.trim());
        cond.setFechaVencimientoLicencia(nuevoVencimiento);
        cond.setTelefono(nuevoTelefono != null ? nuevoTelefono.trim() : "");
        cond.estaApto();
    }

    public void eliminarConductor(String cedula) throws ReglaNegocioException {
        Conductor cond = buscarConductorPorCedula(cedula);
        if (cond == null) {
            throw new ReglaNegocioException("No se encontró conductor con cédula: " + cedula);
        }
        if (gestorViajes != null) {
            for (Viaje v : gestorViajes.getTodosLosViajes()) {
                if (v.getConductor().getCedula().equalsIgnoreCase(cond.getCedula())
                        && (v.getEstado() == EstadoViaje.PROGRAMADO || v.getEstado() == EstadoViaje.EN_RECORRIDO)) {
                    throw new ReglaNegocioException(
                            "No se puede eliminar al conductor " + cond.getCedula() + " porque tiene viajes vigentes.");
                }
            }
        }
        conductores.remove(cond);
    }

    public boolean validarDisponibilidad(Bus bus, Conductor conductor) throws ReglaNegocioException {
        if (bus == null || !bus.estaActivo()) {
            throw new ReglaNegocioException("El bus seleccionado no existe o se encuentra INACTIVO.");
        }
        if (conductor == null || !conductor.estaApto()) {
            throw new ReglaNegocioException("El conductor no está APTO (licencia vencida o inválida).");
        }
        return true;
    }

    public Bus buscarBusPorCodigoOPlaca(String criterio) {
        if (!Validador.validarTextoNoVacio(criterio)) {
            return null;
        }
        for (Bus b : buses) {
            if (b.getCodigo().equalsIgnoreCase(criterio.trim())
                    || b.getPlaca().equalsIgnoreCase(criterio.trim())) {
                return b;
            }
        }
        return null;
    }

    public Conductor buscarConductorPorCedula(String cedula) {
        if (!Validador.validarTextoNoVacio(cedula)) {
            return null;
        }
        for (Conductor c : conductores) {
            if (c.getCedula().equalsIgnoreCase(cedula.trim())) {
                return c;
            }
        }
        return null;
    }

    public List<Bus> listarBuses() {
        return new ArrayList<>(buses);
    }

    public List<Conductor> listarConductores() {
        return new ArrayList<>(conductores);
    }
}
