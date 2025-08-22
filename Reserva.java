import java.time.*;

/**
 * Reserva: representa una solicitud o reserva confirmada de una cancha.
 */
public class Reserva {
    private int id;
    private String responsable;
    private String nombreEvento;
    private TipoEvento tipoEvento;
    private LocalDate fecha;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private int participantes;
    private boolean depositoPagado;
    private EstadoReserva estado;
    private Cancha canchaAsignada; // null si está en espera o no asignada

    public Reserva(int id, String responsable, String nombreEvento, TipoEvento tipoEvento,
                   LocalDate fecha, LocalTime horaInicio, LocalTime horaFin,
                   int participantes, boolean depositoPagado) {
        this.id = id;
        this.responsable = responsable;
        this.nombreEvento = nombreEvento;
        this.tipoEvento = tipoEvento;
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.participantes = participantes;
        this.depositoPagado = depositoPagado;
        this.estado = EstadoReserva.SOLICITADA;
    }

    public int getId() { return id; }
    public String getResponsable() { return responsable; }
    public String getNombreEvento() { return nombreEvento; }
    public TipoEvento getTipoEvento() { return tipoEvento; }
    public LocalDate getFecha() { return fecha; }
    public LocalTime getHoraInicio() { return horaInicio; }
    public LocalTime getHoraFin() { return horaFin; }
    public int getParticipantes() { return participantes; }
    public boolean isDepositoPagado() { return depositoPagado; }
    public EstadoReserva getEstado() { return estado; }
    public Cancha getCanchaAsignada() { return canchaAsignada; }

    public void setEstado(EstadoReserva e) { this.estado = e; }
    public void setCanchaAsignada(Cancha c) { this.canchaAsignada = c; }

    /** true si hay traslape de horarios (en la misma fecha). */
    public boolean traslapaCon(Reserva otra) {
        if (!this.fecha.equals(otra.fecha)) return false;
        return this.horaInicio.isBefore(otra.horaFin) && otra.horaInicio.isBefore(this.horaFin);
    }

    /** Duración aproximada en horas (enteras). */
    public int duracionHoras() {
        return Math.max(0, this.horaFin.getHour() - this.horaInicio.getHour());
    }

    /** Valida que el intervalo tenga sentido (inicio < fin). */
    public boolean validarIntervalo() {
        return this.horaInicio.isBefore(this.horaFin);
    }
}