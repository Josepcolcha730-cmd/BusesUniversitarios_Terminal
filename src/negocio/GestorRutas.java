package negocio;

import java.util.ArrayList;
import java.util.List;
import modelo.Parada;
import modelo.ParadaRuta;
import modelo.Ruta;
import modelo.Viaje;

public class GestorRutas {
    private final List<Ruta> rutas;
    private final List<Parada> paradas;
    private GestorViajes gestorViajes;

    public GestorRutas() {
        this.rutas = new ArrayList<>();
        this.paradas = new ArrayList<>();
    }

    public void setGestorViajes(GestorViajes gestorViajes) {
        this.gestorViajes = gestorViajes;
    }

    public void registrarParadaCatalogo(Parada parada) throws ReglaNegocioException {
        if (parada == null || !Validador.validarTextoNoVacio(parada.getId())
                || !Validador.validarTextoNoVacio(parada.getNombre())) {
            throw new ReglaNegocioException("El ID y nombre de la parada son obligatorios.");
        }
        if (buscarParadaPorId(parada.getId()) != null) {
            throw new ReglaNegocioException("Ya existe una parada con el ID: " + parada.getId());
        }
        paradas.add(parada);
    }

    public void actualizarParadaCatalogo(String id, String nuevoNombre, String nuevaReferencia)
            throws ReglaNegocioException {
        Parada parada = buscarParadaPorId(id);
        if (parada == null) {
            throw new ReglaNegocioException("No se encontró parada con ID: " + id);
        }
        if (!Validador.validarTextoNoVacio(nuevoNombre)) {
            throw new ReglaNegocioException("El nombre de la parada no puede estar vacío.");
        }
        parada.setNombre(nuevoNombre.trim());
        parada.setUbicacionReferencia(nuevaReferencia != null ? nuevaReferencia.trim() : "");
    }

    public void eliminarParadaCatalogo(String id) throws ReglaNegocioException {
        Parada parada = buscarParadaPorId(id);
        if (parada == null) {
            throw new ReglaNegocioException("No se encontró parada con ID: " + id);
        }
        for (Ruta r : rutas) {
            for (ParadaRuta pr : r.getParadas()) {
                if (pr.getParada() != null && pr.getParada().getId().equalsIgnoreCase(parada.getId())) {
                    throw new ReglaNegocioException(
                            "No se puede eliminar la parada " + parada.getId() + " porque está usada en la ruta " + r.getCodigo());
                }
            }
        }
        paradas.remove(parada);
    }

    // RF-04: Crear ruta con secuencia ordenada de paradas
    public void crearRuta(Ruta ruta) throws ReglaNegocioException {
        if (!Validador.validarRuta(ruta)) {
            throw new ReglaNegocioException(
                    "Ruta inválida: verifique código/nombre, al menos 2 paradas, sin repetidas consecutivas y tiempos positivos.");
        }
        if (buscarRutaPorCodigo(ruta.getCodigo()) != null) {
            throw new ReglaNegocioException("Ya existe una ruta con el código: " + ruta.getCodigo());
        }
        rutas.add(ruta);
    }

    public void actualizarNombreRuta(String codigo, String nuevoNombre) throws ReglaNegocioException {
        Ruta ruta = buscarRutaPorCodigo(codigo);
        if (ruta == null) {
            throw new ReglaNegocioException("No se encontró la ruta con código: " + codigo);
        }
        if (!Validador.validarTextoNoVacio(nuevoNombre)) {
            throw new ReglaNegocioException("El nombre de la ruta es obligatorio.");
        }
        ruta.setNombre(nuevoNombre.trim());
    }

    public void eliminarRuta(String codigo) throws ReglaNegocioException {
        Ruta ruta = buscarRutaPorCodigo(codigo);
        if (ruta == null) {
            throw new ReglaNegocioException("No se encontró la ruta con código: " + codigo);
        }
        if (gestorViajes != null) {
            for (Viaje v : gestorViajes.getTodosLosViajes()) {
                if (v.getRuta() != null && v.getRuta().getCodigo().equalsIgnoreCase(ruta.getCodigo())) {
                    throw new ReglaNegocioException(
                            "No se puede eliminar la ruta " + ruta.getCodigo() + " porque tiene viajes asociados.");
                }
            }
        }
        rutas.remove(ruta);
    }

    // RF-05: Consultar y actualizar estructura de paradas de una ruta
    public void modificarParadas(String codigo, List<ParadaRuta> nuevasParadas) throws ReglaNegocioException {
        Ruta ruta = buscarRutaPorCodigo(codigo);
        if (ruta == null) {
            throw new ReglaNegocioException("No se encontró la ruta con código: " + codigo);
        }
        Ruta temporal = new Ruta(ruta.getCodigo(), ruta.getNombre(), nuevasParadas);
        if (!Validador.validarRuta(temporal)) {
            throw new ReglaNegocioException(
                    "Estructura inválida: debe tener al menos 2 paradas, sin repeticiones consecutivas y tiempos > 0.");
        }
        ruta.setParadas(nuevasParadas);
    }

    // RF-06: Calcular duración total estimada de la ruta
    public int calcularDuracion(String codigo) throws ReglaNegocioException {
        Ruta ruta = buscarRutaPorCodigo(codigo);
        if (ruta == null) {
            throw new ReglaNegocioException("No se encontró la ruta con código: " + codigo);
        }
        return ruta.calcularDuracionTotal();
    }

    public Ruta buscarRutaPorCodigo(String codigo) {
        if (!Validador.validarTextoNoVacio(codigo)) {
            return null;
        }
        for (Ruta r : rutas) {
            if (r.getCodigo().equalsIgnoreCase(codigo.trim())) {
                return r;
            }
        }
        return null;
    }

    public Parada buscarParadaPorId(String id) {
        if (!Validador.validarTextoNoVacio(id)) {
            return null;
        }
        for (Parada p : paradas) {
            if (p.getId().equalsIgnoreCase(id.trim())) {
                return p;
            }
        }
        return null;
    }

    public List<Ruta> listarRutas() {
        return new ArrayList<>(rutas);
    }

    public List<Parada> listarParadas() {
        return new ArrayList<>(paradas);
    }
}
