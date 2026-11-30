package consola;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;
import modelo.Bus;
import modelo.Conductor;
import modelo.EstadoBus;
import modelo.EstadoViaje;
import modelo.HorarioParada;
import modelo.Parada;
import modelo.ParadaRuta;
import modelo.Ruta;
import modelo.Viaje;
import negocio.GestorConsulta;
import negocio.GestorFlota;
import negocio.GestorRutas;
import negocio.GestorViajes;
import negocio.ReglaNegocioException;

public class Main {

    public static void main(String[] args) {
        GestorFlota gestorFlota = new GestorFlota();
        GestorRutas gestorRutas = new GestorRutas();
        GestorViajes gestorViajes = new GestorViajes(gestorFlota, gestorRutas);
        GestorConsulta gestorConsulta = new GestorConsulta(gestorViajes, gestorRutas);

        cargarDatosIniciales(gestorFlota, gestorRutas, gestorViajes);

        Scanner sc = new Scanner(System.in);
        boolean ejecutando = true;

        System.out.println("=================================================================");
        System.out.println("              UDLA - SISTEMA DE BUSES UNIVERSITARIOS ");
        System.out.println("=================================================================");

        while (ejecutando) {
            imprimirMenuPrincipal();
            String opcion = sc.nextLine().trim();

            try {
                switch (opcion) {
                    case "1":
                        menuModulo1Flota(sc, gestorFlota);
                        break;
                    case "2":
                        menuModulo2Rutas(sc, gestorRutas);
                        break;
                    case "3":
                        menuModulo3Viajes(sc, gestorViajes, gestorFlota, gestorRutas);
                        break;
                    case "4":
                        menuModulo4Consulta(sc, gestorConsulta, gestorViajes);
                        break;
                    case "5":
                        mostrarDatosActuales(gestorFlota, gestorRutas, gestorViajes);
                        break;
                    case "0":
                        ejecutando = false;
                        System.out.println("Saliendo del sistema...");
                        break;
                    default:
                        System.out.println("[AVISO] Opción no válida. Regresando al menú principal.");
                }
            } catch (ReglaNegocioException ex) {
                System.out.println("[REGLA DE NEGOCIO] " + ex.getMensaje());
            } catch (DateTimeParseException ex) {
                System.out.println("[ERROR DE FORMATO] Revise fecha (AAAA-MM-DD) u hora (HH:MM).");
            } catch (NumberFormatException ex) {
                System.out.println("[ERROR DE FORMATO] Debe ingresar un número entero válido.");
            } catch (IllegalArgumentException ex) {
                System.out.println("[ERROR DE VALOR] Estado no válido.");
            }
        }
        sc.close();
    }

    private static void imprimirMenuPrincipal() {
        System.out.println("\n================ MENÚ PRINCIPAL ================");
        System.out.println("1. Buses y Conductores");
        System.out.println("2. Rutas y Paradas");
        System.out.println("3. Programación de Viajes");
        System.out.println("4. Consulta Estudiantil");
        System.out.println("5. Ver todos los datos actuales del sistema");
        System.out.println("0. Salir");
        System.out.print("Seleccione una opción: ");
    }

    private static void mostrarDatosActuales(GestorFlota flota, GestorRutas rutas, GestorViajes viajes) {
        System.out.println("\n================ DATOS ACTUALES DEL SISTEMA ================");
        System.out.println("--- Buses (" + flota.listarBuses().size() + ") ---");
        if (flota.listarBuses().isEmpty()) {
            System.out.println("  (Sin buses registrados)");
        } else {
            for (Bus b : flota.listarBuses()) {
                System.out.println("  • " + b);
            }
        }

        System.out.println("--- Conductores (" + flota.listarConductores().size() + ") ---");
        if (flota.listarConductores().isEmpty()) {
            System.out.println("  (Sin conductores registrados)");
        } else {
            for (Conductor c : flota.listarConductores()) {
                System.out.println("  • " + c);
            }
        }

        System.out.println("--- Paradas en catálogo (" + rutas.listarParadas().size() + ") ---");
        if (rutas.listarParadas().isEmpty()) {
            System.out.println("  (Sin paradas registradas)");
        } else {
            for (Parada p : rutas.listarParadas()) {
                System.out.println("  • " + p);
            }
        }

        System.out.println("--- Rutas (" + rutas.listarRutas().size() + ") ---");
        if (rutas.listarRutas().isEmpty()) {
            System.out.println("  (Sin rutas registradas)");
        } else {
            for (Ruta r : rutas.listarRutas()) {
                System.out.println("  • " + r);
            }
        }

        System.out.println("--- Viajes (" + viajes.getTodosLosViajes().size() + ") ---");
        if (viajes.getTodosLosViajes().isEmpty()) {
            System.out.println("  (Sin viajes programados)");
        } else {
            for (Viaje v : viajes.getTodosLosViajes()) {
                System.out.println("  • " + v);
            }
        }
    }

    private static void menuModulo1Flota(Scanner sc, GestorFlota flota) throws ReglaNegocioException {
        System.out.println("\n[Buses y Conductores]");
        System.out.println("1) Registrar bus");
        System.out.println("2) Actualizar datos de bus (placa / capacidad)");
        System.out.println("3) Cambiar estado de bus (ACTIVO / INACTIVO)");
        System.out.println("4) Eliminar bus");
        System.out.println("5) Registrar conductor");
        System.out.println("6) Actualizar conductor");
        System.out.println("7) Eliminar conductor");
        System.out.println("8) Ver buses y conductores actuales");
        System.out.println("0) Regresar al menú principal");
        System.out.print("Opción: ");
        String op = sc.nextLine().trim();

        switch (op) {
            case "1":
                System.out.print("Código interno: ");
                String cod = sc.nextLine().trim();
                System.out.print("Placa (ej. PBA-1234): ");
                String placa = sc.nextLine().trim().toUpperCase();
                System.out.print("Capacidad pasajeros: ");
                int cap = Integer.parseInt(sc.nextLine().trim());
                System.out.print("Estado (ACTIVO / INACTIVO): ");
                EstadoBus estado = EstadoBus.valueOf(sc.nextLine().trim().toUpperCase());
                flota.registrarBus(new Bus(cod, placa, cap, estado));
                System.out.println("[OK] Bus registrado.");
                break;
            case "2":
                System.out.print("Código o placa del bus a actualizar: ");
                String codAct = sc.nextLine().trim();
                System.out.print("Nueva placa (ej. PBA-1234): ");
                String nuevaPlaca = sc.nextLine().trim().toUpperCase();
                System.out.print("Nueva capacidad: ");
                int nuevaCap = Integer.parseInt(sc.nextLine().trim());
                flota.actualizarDatosBus(codAct, nuevaPlaca, nuevaCap);
                System.out.println("[OK] Datos del bus actualizados.");
                break;
            case "3":
                System.out.print("Código o placa del bus: ");
                String criterio = sc.nextLine().trim();
                System.out.print("Nuevo estado (ACTIVO / INACTIVO): ");
                EstadoBus nuevoEstado = EstadoBus.valueOf(sc.nextLine().trim().toUpperCase());
                flota.actualizarEstadoBus(criterio, nuevoEstado);
                System.out.println("[OK] Estado del bus actualizado.");
                break;
            case "4":
                System.out.print("Código o placa del bus a eliminar: ");
                String codElim = sc.nextLine().trim();
                flota.eliminarBus(codElim);
                System.out.println("[OK] Bus eliminado.");
                break;
            case "5":
                System.out.print("Cédula: ");
                String ced = sc.nextLine().trim();
                System.out.print("Nombre completo: ");
                String nom = sc.nextLine().trim();
                System.out.print("Número de licencia: ");
                String lic = sc.nextLine().trim();
                System.out.print("Vencimiento licencia (AAAA-MM-DD): ");
                LocalDate venc = LocalDate.parse(sc.nextLine().trim());
                System.out.print("Teléfono: ");
                String tel = sc.nextLine().trim();
                Conductor c = new Conductor(ced, nom, lic, venc, tel);
                flota.registrarConductor(c);
                System.out.println("[OK] Conductor registrado. Aptitud: " + c.getEstadoAptitud());
                break;
            case "6":
                System.out.print("Cédula del conductor a actualizar: ");
                String cedAct = sc.nextLine().trim();
                System.out.print("Nuevo nombre completo: ");
                String nomAct = sc.nextLine().trim();
                System.out.print("Nuevo número de licencia: ");
                String licAct = sc.nextLine().trim();
                System.out.print("Nuevo vencimiento (AAAA-MM-DD): ");
                LocalDate vencAct = LocalDate.parse(sc.nextLine().trim());
                System.out.print("Nuevo teléfono: ");
                String telAct = sc.nextLine().trim();
                flota.actualizarConductor(cedAct, nomAct, licAct, vencAct, telAct);
                Conductor actualizado = flota.buscarConductorPorCedula(cedAct);
                System.out.println("[OK] Conductor actualizado. Aptitud: "
                        + (actualizado != null ? actualizado.getEstadoAptitud() : ""));
                break;
            case "7":
                System.out.print("Cédula del conductor a eliminar: ");
                String cedElim = sc.nextLine().trim();
                flota.eliminarConductor(cedElim);
                System.out.println("[OK] Conductor eliminado.");
                break;
            case "8":
                System.out.println("-- Buses --");
                for (Bus b : flota.listarBuses()) {
                    System.out.println("  • " + b);
                }
                System.out.println("-- Conductores --");
                for (Conductor cond : flota.listarConductores()) {
                    System.out.println("  • " + cond);
                }
                break;
            case "0":
                System.out.println("Regresando al menú principal...");
                break;
            default:
                System.out.println("[AVISO] Opción no válida. Regresando al menú principal.");
        }
    }

    private static void menuModulo2Rutas(Scanner sc, GestorRutas rutas) throws ReglaNegocioException {
        System.out.println("\n[Rutas y Paradas]");
        System.out.println("1) Registrar parada en catálogo");
        System.out.println("2) Actualizar parada del catálogo");
        System.out.println("3) Eliminar parada del catálogo");
        System.out.println("4) Crear ruta");
        System.out.println("5) Actualizar nombre o paradas de ruta");
        System.out.println("6) Eliminar ruta");
        System.out.println("7) Ver paradas y rutas actuales");
        System.out.println("0) Regresar al menú principal");
        System.out.print("Opción: ");
        String op = sc.nextLine().trim();

        switch (op) {
            case "1":
                System.out.print("ID parada: ");
                String id = sc.nextLine().trim();
                System.out.print("Nombre parada: ");
                String nombre = sc.nextLine().trim();
                System.out.print("Ubicación referencia: ");
                String ref = sc.nextLine().trim();
                rutas.registrarParadaCatalogo(new Parada(id, nombre, ref));
                System.out.println("[OK] Parada agregada al catálogo.");
                break;
            case "2":
                System.out.print("ID parada a actualizar: ");
                String idAct = sc.nextLine().trim();
                System.out.print("Nuevo nombre: ");
                String nomAct = sc.nextLine().trim();
                System.out.print("Nueva ubicación referencia: ");
                String refAct = sc.nextLine().trim();
                rutas.actualizarParadaCatalogo(idAct, nomAct, refAct);
                System.out.println("[OK] Parada actualizada.");
                break;
            case "3":
                System.out.print("ID parada a eliminar: ");
                String idElim = sc.nextLine().trim();
                rutas.eliminarParadaCatalogo(idElim);
                System.out.println("[OK] Parada eliminada del catálogo.");
                break;
            case "4":
                System.out.print("Código ruta: ");
                String cod = sc.nextLine().trim();
                System.out.print("Nombre ruta: ");
                String nom = sc.nextLine().trim();
                System.out.print("Secuencia (ID:Minutos, ej. P01:0, P02:15, P03:20): ");
                List<ParadaRuta> seq = parsearSecuencia(sc.nextLine(), rutas);
                Ruta r = new Ruta(cod, nom, seq);
                rutas.crearRuta(r);
                System.out.println("[OK] Ruta creada. Duración total: " + r.calcularDuracionTotal() + " min.");
                break;
            case "5":
                System.out.print("Código ruta a modificar: ");
                String codMod = sc.nextLine().trim();
                System.out.print("Nuevo nombre (o Enter para mantener actual): ");
                String nuevoNombre = sc.nextLine().trim();
                if (!nuevoNombre.isEmpty()) {
                    rutas.actualizarNombreRuta(codMod, nuevoNombre);
                }
                System.out.print("Nueva secuencia (ID:Minutos) o Enter para mantener paradas actuales: ");
                String nuevaSeqTexto = sc.nextLine().trim();
                if (!nuevaSeqTexto.isEmpty()) {
                    List<ParadaRuta> nuevaSeq = parsearSecuencia(nuevaSeqTexto, rutas);
                    rutas.modificarParadas(codMod, nuevaSeq);
                }
                System.out.println("[OK] Ruta actualizada. Duración total: " + rutas.calcularDuracion(codMod) + " min.");
                break;
            case "6":
                System.out.print("Código ruta a eliminar: ");
                String codElim = sc.nextLine().trim();
                rutas.eliminarRuta(codElim);
                System.out.println("[OK] Ruta eliminada.");
                break;
            case "7":
                System.out.println("-- Paradas en catálogo --");
                for (Parada p : rutas.listarParadas()) {
                    System.out.println("  • " + p);
                }
                System.out.println("-- Rutas --");
                for (Ruta ruta : rutas.listarRutas()) {
                    System.out.println("  • " + ruta);
                }
                break;
            case "0":
                System.out.println("Regresando al menú principal...");
                break;
            default:
                System.out.println("[AVISO] Opción no válida. Regresando al menú principal.");
        }
    }

    private static List<ParadaRuta> parsearSecuencia(String texto, GestorRutas rutas) throws ReglaNegocioException {
        List<ParadaRuta> lista = new ArrayList<>();
        if (texto == null || texto.trim().isEmpty()) {
            return lista;
        }
        String[] partes = texto.split(",");
        for (int i = 0; i < partes.length; i++) {
            String[] kv = partes[i].trim().split(":");
            if (kv.length != 2) {
                throw new ReglaNegocioException("Formato inválido. Use IDParada:Minutos separados por coma.");
            }
            Parada p = rutas.buscarParadaPorId(kv[0].trim());
            if (p == null) {
                throw new ReglaNegocioException("Parada no encontrada en catálogo: " + kv[0].trim());
            }
            int min = Integer.parseInt(kv[1].trim());
            lista.add(new ParadaRuta(i + 1, min, p));
        }
        return lista;
    }

    private static void menuModulo3Viajes(Scanner sc, GestorViajes viajes,
                                         GestorFlota flota, GestorRutas rutas) throws ReglaNegocioException {
        System.out.println("\n[Programación de Viajes]");
        System.out.println("1) Programar viaje");
        System.out.println("2) Reprogramar fecha / hora de viaje");
        System.out.println("3) Cambiar estado de viaje");
        System.out.println("4) Eliminar viaje");
        System.out.println("5) Ver viajes actuales");
        System.out.println("0) Regresar al menú principal");
        System.out.print("Opción: ");
        String op = sc.nextLine().trim();

        switch (op) {
            case "1":
                System.out.print("ID viaje: ");
                String id = sc.nextLine().trim();
                System.out.print("Código ruta: ");
                Ruta ruta = rutas.buscarRutaPorCodigo(sc.nextLine().trim());
                System.out.print("Código o placa bus: ");
                Bus bus = flota.buscarBusPorCodigoOPlaca(sc.nextLine().trim());
                System.out.print("Cédula conductor: ");
                Conductor cond = flota.buscarConductorPorCedula(sc.nextLine().trim());
                System.out.print("Fecha (AAAA-MM-DD): ");
                LocalDate fecha = LocalDate.parse(sc.nextLine().trim());
                System.out.print("Hora salida (HH:MM): ");
                LocalTime hora = LocalTime.parse(sc.nextLine().trim());

                Viaje v = new Viaje(id, ruta, bus, cond, fecha, hora);
                viajes.programarViaje(v);
                System.out.println("[OK] Viaje programado: " + v);
                break;
            case "2":
                System.out.print("ID viaje a reprogramar: ");
                String idReprog = sc.nextLine().trim();
                System.out.print("Nueva fecha (AAAA-MM-DD): ");
                LocalDate nuevaFecha = LocalDate.parse(sc.nextLine().trim());
                System.out.print("Nueva hora salida (HH:MM): ");
                LocalTime nuevaHora = LocalTime.parse(sc.nextLine().trim());
                viajes.actualizarHorarioViaje(idReprog, nuevaFecha, nuevaHora);
                System.out.println("[OK] Horario de viaje actualizado.");
                break;
            case "3":
                System.out.print("ID viaje: ");
                String idEst = sc.nextLine().trim();
                System.out.print("Nuevo estado (EN_RECORRIDO / FINALIZADO / CANCELADO): ");
                EstadoViaje est = EstadoViaje.valueOf(sc.nextLine().trim().toUpperCase());
                viajes.cambiarEstadoViaje(idEst, est);
                System.out.println("[OK] Estado del viaje actualizado.");
                break;
            case "4":
                System.out.print("ID viaje a eliminar: ");
                String idElim = sc.nextLine().trim();
                viajes.eliminarViaje(idElim);
                System.out.println("[OK] Viaje eliminado.");
                break;
            case "5":
                for (Viaje viaje : viajes.getTodosLosViajes()) {
                    System.out.println("  • " + viaje);
                }
                break;
            case "0":
                System.out.println("Regresando al menú principal...");
                break;
            default:
                System.out.println("[AVISO] Opción no válida. Regresando al menú principal.");
        }
    }

    private static void menuModulo4Consulta(Scanner sc, GestorConsulta consulta,
                                           GestorViajes viajes) throws ReglaNegocioException {
        System.out.println("\n[Consulta Estudiantil]");
        System.out.println("1) Buscar recorridos e itinerario");
        System.out.println("0) Regresar al menú principal");
        System.out.print("Opción: ");
        String op = sc.nextLine().trim();

        if ("0".equals(op)) {
            System.out.println("Regresando al menú principal...");
            return;
        }
        if (!"1".equals(op)) {
            System.out.println("[AVISO] Opción no válida. Regresando al menú principal.");
            return;
        }

        System.out.print("Parada origen (ID o nombre): ");
        String origen = sc.nextLine().trim();
        System.out.print("Parada destino (ID o nombre): ");
        String destino = sc.nextLine().trim();
        System.out.print("Fecha (AAAA-MM-DD): ");
        LocalDate fecha = LocalDate.parse(sc.nextLine().trim());

        List<Viaje> encontrados = consulta.buscarViajes(origen, destino, fecha);
        if (encontrados.isEmpty()) {
            System.out.println("No se encontraron viajes válidos en ese sentido para la fecha indicada.");
            return;
        }
        for (Viaje v : encontrados) {
            System.out.println("  • " + v);
        }
        System.out.print("Ingrese ID del viaje para ver itinerario (o Enter para regresar): ");
        String idSel = sc.nextLine().trim();
        if (!idSel.isEmpty()) {
            Viaje seleccionado = viajes.buscarViajePorId(idSel);
            List<HorarioParada> itinerario = consulta.obtenerHorarios(seleccionado);
            System.out.println("AVISO: Cálculo planificado (NO corresponde a rastreo GPS en tiempo real):");
            for (HorarioParada hp : itinerario) {
                System.out.println("  • " + hp.getNombreParada() + " -> " + hp.getHoraEstimadaPaso());
            }
        }
    }

    private static void cargarDatosIniciales(GestorFlota flota, GestorRutas rutas, GestorViajes viajes) {
        try {
            Bus b1 = new Bus("B01", "PBA-1024", 42, EstadoBus.ACTIVO);
            Bus b2 = new Bus("B02", "PBB-2048", 38, EstadoBus.ACTIVO);
            flota.registrarBus(b1);
            flota.registrarBus(b2);

            Conductor c1 = new Conductor("1712345678", "Carlos Andrade", "LIC-9081",
                    LocalDate.now().plusYears(2), "0991234567");
            flota.registrarConductor(c1);

            Parada p1 = new Parada("P01", "Campus Granados", "Av. de los Granados");
            Parada p2 = new Parada("P02", "Campus Colón", "Av. Cristóbal Colón");
            Parada p3 = new Parada("P03", "Campus UDLAPark", "Redondel del Ciclista");
            rutas.registrarParadaCatalogo(p1);
            rutas.registrarParadaCatalogo(p2);
            rutas.registrarParadaCatalogo(p3);

            Ruta r1 = new Ruta("R01", "Granados - Colón - UDLAPark", Arrays.asList(
                    new ParadaRuta(1, 0, p1),
                    new ParadaRuta(2, 15, p2),
                    new ParadaRuta(3, 20, p3)
            ));
            rutas.crearRuta(r1);

            Viaje v1 = new Viaje("V01", r1, b1, c1, LocalDate.now(), LocalTime.of(7, 30));
            viajes.programarViaje(v1);
        } catch (ReglaNegocioException ex) {
            System.out.println("[ERROR CARGA INICIAL] " + ex.getMensaje());
        }
    }
}
