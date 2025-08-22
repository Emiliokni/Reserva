import java.time.*;

/**
 * PoliticaReserva: reglas del complejo deportivo.
 */
public class PoliticaReserva {
    private LocalTime horaApertura;
    private LocalTime horaCierre;
    private double depositoMinimo;
    private int maxHorasPorReserva;

    public PoliticaReserva(LocalTime apertura, LocalTime cierre, double depositoMinimo, int maxHoras) {
        this.horaApertura = apertura;
        this.horaCierre = cierre;
        this.depositoMinimo = depositoMinimo;
        this.maxHorasPorReserva = maxHoras;
    }

    public LocalTime getHoraApertura() { return horaApertura; }
    public LocalTime getHoraCierre() { return horaCierre; }
    public double getDepositoMinimo() { return depositoMinimo; }
    public int getMaxHorasPorReserva() { return maxHorasPorReserva; }

    /** Valida las reglas básicas sobre una reserva en una cancha. */
    public boolean validar(Reserva r, Cancha c) {
        // intervalo válido
        if (!r.validarIntervalo()) return false;
        // Regla 1: horario hábil
        if (r.getHoraInicio().isBefore(horaApertura) || r.getHoraFin().isAfter(horaCierre)) return false;
        // Regla 2: duración máxima (en horas enteras)
        int horas = r.duracionHoras();
        if (horas <= 0 || horas > maxHorasPorReserva) return false;
        // Regla 3: depósito pagado
        if (!r.isDepositoPagado()) return false;
        // Regla 4: capacidad
        if (r.getParticipantes() > c.getCapacidadMax()) return false;

        return true;
    }
}