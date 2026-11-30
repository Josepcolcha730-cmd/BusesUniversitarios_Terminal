package modelo;

public enum EstadoViaje {
    PROGRAMADO,
    EN_RECORRIDO,
    FINALIZADO,
    CANCELADO;

    public boolean puedeTransicionarA(EstadoViaje nuevoEstado) {
        if (nuevoEstado == null) {
            return false;
        }
        switch (this) {
            case PROGRAMADO:
                return nuevoEstado == EN_RECORRIDO || nuevoEstado == CANCELADO;
            case EN_RECORRIDO:
                return nuevoEstado == FINALIZADO || nuevoEstado == CANCELADO;
            case FINALIZADO:
            case CANCELADO:
            default:
                return false;
        }
    }
}
