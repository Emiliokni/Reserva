import java.time.*;
import java.util.*;

/**
 * Principal: ÚNICA clase que interactúa con el usuario por consola.
 * Evita penalización por System.out.println fuera de esta clase.
 */
public class Principal {
    public static void main(String[] args) {
        // --- Inicialización de repos y reglas ---
        CanchaList cList = new CanchaList(20);
        // Mínimo 4 canchas
        cList.agregar(new Cancha(1, TipoCancha.FUTBOL, 22, 150.0, 100));
        cList.agregar(new Cancha(2, TipoCancha.BALONCESTO, 10, 100.0, 100));
        cList.agregar(new Cancha(3, TipoCancha.TENIS, 4, 80.0, 100));
        cList.agregar(new Cancha(4, TipoCancha.FUTBOL, 22, 160.0, 100));

        ReservaList rList = new ReservaList(1000);
        PoliticaReserva pol = new PoliticaReserva(LocalTime.of(7,0), LocalTime.of(22,0), 50.0, 4);
        ReservaService service = new ReservaService(cList, rList, pol, 200);
        ControladorReservas ctrl = new ControladorReservas(service);

        Scanner sc = new Scanner(System.in);
        int opcion = -1;
        System.out.println("=== Sistema de Reservas de Canchas ===");
        do {
            System.out.println("1) Solicitar reserva");
            System.out.println("2) Cancelar reserva");
            System.out.println("3) Reasignar lista de espera");
            System.out.println("4) Ver reservas por cancha");
            System.out.println("0) Salir");
            System.out.print("Opción: ");
            try {
                opcion = Integer.parseInt(sc.nextLine().trim());
            } catch (Exception e) {
                opcion = -1;
            }

            try {
                switch (opcion) {
                    case 1: {
                        System.out.print("ID: ");
                        int id = Integer.parseInt(sc.nextLine().trim());
                        System.out.print("Responsable: ");
                        String resp = sc.nextLine().trim();
                        System.out.print("Nombre del evento: ");
                        String ev = sc.nextLine().trim();
                        System.out.print("Tipo (ENTRENAMIENTO/CAMPEONATO/AMISTOSO/OTRO): ");
                        TipoEvento tipo = TipoEvento.valueOf(sc.nextLine().trim().toUpperCase());
                        System.out.print("Fecha (YYYY-MM-DD): ");
                        LocalDate f = LocalDate.parse(sc.nextLine().trim());
                        System.out.print("Hora inicio (HH:MM): ");
                        LocalTime hi = LocalTime.parse(sc.nextLine().trim());
                        System.out.print("Hora fin (HH:MM): ");
                        LocalTime hf = LocalTime.parse(sc.nextLine().trim());
                        System.out.print("Participantes: ");
                        int part = Integer.parseInt(sc.nextLine().trim());
                        System.out.print("Depósito pagado? (true/false): ");
                        boolean dep = Boolean.parseBoolean(sc.nextLine().trim());

                        int genId = ctrl.crearSolicitud(id, resp, ev, tipo, f, hi, hf, part, dep);
                        System.out.println("Solicitud registrada con ID: " + genId + " (confirmada o en espera).");
                        break;
                    }
                    case 2: {
                        System.out.print("ID de la reserva a cancelar: ");
                        int id = Integer.parseInt(sc.nextLine().trim());
                        System.out.println(ctrl.cancelar(id) ? "Reserva cancelada." : "No se pudo cancelar (no encontrada o no confirmada).");
                        break;
                    }
                    case 3: {
                        int n = ctrl.reasignar();
                        System.out.println("Reservas reasignadas desde espera: " + n);
                        break;
                    }
                    case 4: {
                        System.out.print("Número de cancha: ");
                        int num = Integer.parseInt(sc.nextLine().trim());
                        Reserva[] rs = ctrl.verReservasPorCancha(num);
                        System.out.println("Reservas confirmadas en cancha " + num + ":");
                        for (int i = 0; i < rs.length; i++) {
                            Reserva r = rs[i];
                            System.out.println(" - ID " + r.getId() + " | " + r.getFecha() + " " +
                                r.getHoraInicio() + " - " + r.getHoraFin() +
                                " | " + r.getNombreEvento() + " (" + r.getTipoEvento() + ")" +
                                " | Responsable: " + r.getResponsable());
                        }
                        break;
                    }
                    case 0:
                        System.out.println("Saliendo...");
                        break;
                    default:
                        System.out.println("Opción inválida.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        } while (opcion != 0);
        sc.close();
    }
}