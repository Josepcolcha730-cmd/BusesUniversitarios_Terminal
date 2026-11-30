package negocio;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import modelo.EstadoViaje;
import modelo.HorarioParada;
import modelo.ParadaRuta;
import modelo.Ruta;
import modelo.Viaje;

public class GestorConsulta {
    private final GestorViajes gestorViajes;
    private final GestorRutas gestorRutas;

    public GestorConsulta(GestorViajes gestorViajes, GestorRutas gestorRutas) {
        this.gestorViajes = gestorViajes;
        this.gestorRutas = gestorRutas;
    }

    // RF-09: Filtrar recorridos válidos por sentido origen-destino
    public List<Viaje> buscarViajes(String origen, String destino, LocalDate fecha) throws ReglaNegocioException {
        if (!Validador.validarTextoNoVacio(origen) || !Validador.validarTextoNoVacio(destino)) {
            throw new ReglaNegocioException("Debe ingresar la parada de origen y la parada de destino.");
        }
        if (origen.trim().equalsIgnoreCase(destino.trim())) {
            throw new ReglaNegocioException("La parada de origen y destino no pueden ser iguales.");
        }
        if (!Validador.validarFechas(fecha)) {
            throw new ReglaNegocioException("La fecha de consulta es obligatoria.");
        }

        List<Viaje> disponibles = new ArrayList<>();
        for (Viaje v : gestorViajes.listarViajesPorFecha(fecha)) {
            boolean estadoValido = v.getEstado() == EstadoViaje.PROGRAMADO
                    || v.getEstado() == EstadoViaje.EN_RECORRIDO;
            if (estadoValido && v.getRuta().contieneSentidoValido(origen, destino)) {
                disponibles.add(v);
            }
        }
        return disponibles;
    }

    // RF-10: Calcular horario estimado de paso por parada
    public List<HorarioParada> obtenerHorarios(Viaje viaje) throws ReglaNegocioException {
        if (viaje == null || viaje.getRuta() == null) {
            throw new ReglaNegocioException("Debe seleccionar un viaje válido para calcular el itinerario.");
        }
        Ruta ruta = viaje.getRuta();
        List<HorarioParada> itinerario = new ArrayList<>();
        LocalTime tiempoAcumulado = viaje.getHoraSalida();

        List<ParadaRuta> paradas = ruta.getParadas();
        for (int i = 0; i < paradas.size(); i++) {
            ParadaRuta pr = paradas.get(i);
            if (i > 0) {
                tiempoAcumulado = tiempoAcumulado.plusMinutes(pr.getMinutosDesdeAnterior());
            }
            itinerario.add(new HorarioParada(pr.getParada().getNombre(), tiempoAcumulado));
        }
        return itinerario;
    }

    public GestorRutas getGestorRutas() {
        return gestorRutas;
    }
}
