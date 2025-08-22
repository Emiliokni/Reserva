import java.time.*;

/**
 * ControladorReservas: orquesta llamadas desde la capa de vista (Principal) al servicio.
 * No imprime nada por sí mismo.
 */
public class ControladorReservas {
    private final ReservaService service;

    public ControladorReservas(ReservaService service) {
        this.service = service;
    }

    public int crearSolicitud(int id, String responsable, String nombreEvento, TipoEvento tipoEvento,
                              LocalDate fecha, LocalTime ini, LocalTime fin,
                              int participantes, boolean depositoPagado) {
        Reserva r = new Reserva(id, responsable, nombreEvento, tipoEvento, fecha, ini, fin, participantes, depositoPagado);
        return service.solicitarReserva(r);
    }

    public boolean cancelar(int idReserva) { return service.cancelarReserva(idReserva); }

    public int reasignar() { return service.reasignarDesdeEspera(); }

    public Reserva[] verReservasPorCancha(int numero) { return service.reservasDeCancha(numero); }
}