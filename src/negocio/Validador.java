package negocio;

import java.time.LocalDate;
import java.util.List;
import modelo.ParadaRuta;
import modelo.Ruta;

public final class Validador {

    private Validador() {
    }

    public static boolean validarTextoNoVacio(String texto) {
        return texto != null && !texto.trim().isEmpty();
    }

    public static boolean validarPlaca(String placa) {
        if (!validarTextoNoVacio(placa)) {
            return false;
        }
        return placa.trim().toUpperCase().matches("^[A-Z]{3}-\\d{3,4}$");
    }

    public static boolean validarCapacidad(int capacidad) {
        return capacidad > 0;
    }

    public static boolean validarLicencia(LocalDate fecha) {
        return fecha != null;
    }

    public static boolean validarRuta(Ruta ruta) {
        if (ruta == null || !validarTextoNoVacio(ruta.getCodigo()) || !validarTextoNoVacio(ruta.getNombre())) {
            return false;
        }
        List<ParadaRuta> paradas = ruta.getParadas();
        if (paradas == null || paradas.size() < 2) {
            return false;
        }
        for (int i = 0; i < paradas.size(); i++) {
            ParadaRuta actual = paradas.get(i);
            if (actual == null || actual.getParada() == null) {
                return false;
            }
            if (i == 0 && actual.getMinutosDesdeAnterior() < 0) {
                return false;
            }
            if (i > 0) {
                if (actual.getMinutosDesdeAnterior() <= 0) {
                    return false;
                }
                ParadaRuta anterior = paradas.get(i - 1);
                if (actual.getParada().getId().equalsIgnoreCase(anterior.getParada().getId())) {
                    return false;
                }
            }
        }
        return true;
    }

    public static boolean validarFechas(LocalDate fecha) {
        return fecha != null;
    }

    public static boolean validarCedula(String cedula) {

        if (!validarTextoNoVacio(cedula)) {

            return false;

        }

        String lim = cedula.trim();

        if (!lim.matches("\\d{10}")) {

            return false;

        }

        int provincia = Integer.parseInt(lim.substring(0, 2));

        boolean provinciaValida = (provincia >= 1 && provincia <= 24) || provincia == 30;

        if (!provinciaValida) {

            return false;

        }

        int tercerDigito = Character.getNumericValue(lim.charAt(2));

        if (tercerDigito >= 6) {

            return false;

        }

        int[] coeficientes = {2, 1, 2, 1, 2, 1, 2, 1, 2};

        int suma = 0;

        for (int i = 0; i < coeficientes.length; i++) {

            int digito = Character.getNumericValue(lim.charAt(i));

            int prod = digito * coeficientes[i];

            if (prod >= 10) {

                prod -= 9;

            }

            suma += prod;

        }

        int verificadorCalculado = (10 - (suma % 10)) % 10;

        int verificadorReal = Character.getNumericValue(lim.charAt(9));

        return verificadorCalculado == verificadorReal;

    }
}
