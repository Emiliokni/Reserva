import java.time.*;

/**
 * Cancha: contiene información básica y un calendario simple (arreglo de reservas).
 */
public class Cancha {
    private int numero;
    private TipoCancha tipo;
    private int capacidadMax;
    private double costoHora;

    private Reserva[] reservas;
    private int nReservas = 0;

    public Cancha(int numero, TipoCancha tipo, int capacidadMax, double costoHora, int capacidadCalendario) {
        this.numero = numero;
        this.tipo = tipo;
        this.capacidadMax = capacidadMax;
        this.costoHora = costoHora;
        this.reservas = new Reserva[capacidadCalendario];
    }

    public int getNumero() { return numero; }
    public TipoCancha getTipo() { return tipo; }
    public int getCapacidadMax() { return capacidadMax; }
    public void setCapacidadMax(int capacidadMax) {
        if (capacidadMax > 0) this.capacidadMax = capacidadMax;
    }
    public double getCostoHora() { return costoHora; }
    public void setCostoHora(double costoHora) {
        if (costoHora >= 0) this.costoHora = costoHora;
    }

    /** true si la cancha no tiene reservas confirmadas que traslapen el período dado. */
    public boolean estaDisponible(LocalDate fecha, LocalTime inicio, LocalTime fin) {
        for (int i = 0; i < nReservas; i++) {
            Reserva r = reservas[i];
            if (r.getEstado() == EstadoReserva.CONFIRMADA && r.getFecha().equals(fecha)) {
                if (inicio.isBefore(r.getHoraFin()) && r.getHoraInicio().isBefore(fin)) {
                    return false;
                }
            }
        }
        return true;
    }

    /** Registra una reserva en el calendario (no valida reglas). */
    public boolean agregarReserva(Reserva r) {
        if (nReservas >= reservas.length) return false;
        reservas[nReservas++] = r;
        return true;
    }

    /** Cancela una reserva por ID si está confirmada. */
    public boolean cancelarReservaPorId(int idReserva) {
        for (int i = 0; i < nReservas; i++) {
            Reserva r = reservas[i];
            if (r.getId() == idReserva && r.getEstado() == EstadoReserva.CONFIRMADA) {
                r.setEstado(EstadoReserva.CANCELADA);
                return true;
            }
        }
        return false;
    }

    /** Copia de reservas de una fecha dada (de cualquier estado). */
    public Reserva[] reservasDeFecha(LocalDate fecha) {
        int count = 0;
        for (int i = 0; i < nReservas; i++) if (reservas[i].getFecha().equals(fecha)) count++;
        Reserva[] out = new Reserva[count];
        int k = 0;
        for (int i = 0; i < nReservas; i++)
            if (reservas[i].getFecha().equals(fecha)) out[k++] = reservas[i];
        return out;
    }

    /** Copia de todas las reservas almacenadas en esta cancha. */
    public Reserva[] getTodasLasReservas() {
        Reserva[] out = new Reserva[nReservas];
        for (int i = 0; i < nReservas; i++) out[i] = reservas[i];
        return out;
    }
}