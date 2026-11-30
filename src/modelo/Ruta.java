package modelo;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class Ruta {
    private String codigo;
    private String nombre;
    private List<ParadaRuta> paradas;

    public Ruta(String codigo, String nombre, List<ParadaRuta> paradas) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.paradas = paradas != null ? new ArrayList<>(paradas) : new ArrayList<>();
    }

    public int calcularDuracionTotal() {
        int total = 0;
        for (int i = 0; i < paradas.size(); i++) {
            if (i > 0) {
                total += paradas.get(i).getMinutosDesdeAnterior();
            }
        }
        return total;
    }

    public LocalTime calcularHoraLlegada(LocalTime horaSalida) {
        return horaSalida.plusMinutes(calcularDuracionTotal());
    }

    public int obtenerPosicionParada(String idParada) {
        if (idParada == null) {
            return -1;
        }
        for (int i = 0; i < paradas.size(); i++) {
            Parada p = paradas.get(i).getParada();
            if (p != null && (p.getId().equalsIgnoreCase(idParada.trim())
                    || p.getNombre().equalsIgnoreCase(idParada.trim()))) {
                return i;
            }
        }
        return -1;
    }

    public boolean contieneSentidoValido(String origen, String destino) {
        int posOrigen = obtenerPosicionParada(origen);
        int posDestino = obtenerPosicionParada(destino);
        return posOrigen != -1 && posDestino != -1 && posOrigen < posDestino;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public List<ParadaRuta> getParadas() {
        return paradas;
    }

    public void setParadas(List<ParadaRuta> paradas) {
        this.paradas = new ArrayList<>(paradas);
    }

    @Override
    public String toString() {
        StringBuilder seq = new StringBuilder();
        for (int i = 0; i < paradas.size(); i++) {
            seq.append(paradas.get(i).getParada().getId()).append(":")
               .append(paradas.get(i).getParada().getNombre());
            if (i < paradas.size() - 1) {
                seq.append(" -> ");
            }
        }
        return codigo + " | " + nombre + " | " + seq + " | Duración: " + calcularDuracionTotal() + " min";
    }
}
