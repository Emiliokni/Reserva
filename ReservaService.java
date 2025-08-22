import java.time.*;

/**
 * ReservaService: lógica de asignación, cancelación, lista de espera y reportes.
 * NOTA: Solo esta clase manipula repos, pero no imprime nada (para evitar penalizaciones).
 */
public class ReservaService {
    private final CanchaList canchas;
    private final ReservaList reservas;
    private final PoliticaReserva politica;

    // Lista de espera interna (cola circular basada en arreglo)
    private final Reserva[] espera;
    private int frente = 0, fin = 0, sizeEspera = 0;

    public ReservaService(CanchaList cList, ReservaList rList, PoliticaReserva politica, int capacidadEspera) {
        this.canchas = cList;
        this.reservas = rList;
        this.politica = politica;
        this.espera = new Reserva[Math.max(1, capacidadEspera)];
    }

    /** Intenta confirmar la reserva o la coloca en espera si no hay cancha disponible. */
    public int solicitarReserva(Reserva r) {
        Cancha c = buscarCanchaDisponiblePara(r);
        if (c != null && politica.validar(r, c)) {
            r.setCanchaAsignada(c);
            r.setEstado(EstadoReserva.CONFIRMADA);
            c.agregarReserva(r);
            reservas.agregar(r);
            return r.getId();
        }
        // no hay cancha: en espera
        r.setEstado(EstadoReserva.EN_ESPERA);
        reservas.agregar(r);
        agregarAEspera(r); // ignoramos si está llena: simplemente no se encola
        return r.getId();
    }

    /** Cancela una reserva confirmada y luego intenta reasignar desde espera. */
    public boolean cancelarReserva(int id) {
        Reserva r = reservas.buscarPorId(id);
        if (r == null || r.getEstado() != EstadoReserva.CONFIRMADA) return false;
        Cancha c = r.getCanchaAsignada();
        if (c == null) return false;
        boolean ok = c.cancelarReservaPorId(id);
        if (ok) {
            r.setEstado(EstadoReserva.CANCELADA);
            reasignarDesdeEspera();
        }
        return ok;
    }

    /** Intenta ubicar reservas en espera en huecos que se hayan liberado. */
    public int reasignarDesdeEspera() {
        int reasignadas = 0;
        int tope = sizeEspera; // evitar bucle infinito si ningún pendiente se puede asignar
        while (tope-- > 0 && !esperaVacia()) {
            Reserva pend = sacarDeEspera();
            Cancha c = buscarCanchaDisponiblePara(pend);
            if (c != null && politica.validar(pend, c)) {
                pend.setCanchaAsignada(c);
                pend.setEstado(EstadoReserva.CONFIRMADA);
                c.agregarReserva(pend);
                reasignadas++;
            } else {
                // no se puede aún: la reencolamos
                agregarAEspera(pend);
            }
        }
        return reasignadas;
    }

    /** Reporte por cancha. */
    public Reserva[] reservasDeCancha(int numero) {
        return reservas.porCancha(numero);
    }

    /** Busca la primera cancha que pueda albergar la reserva y que esté disponible. */
    public Cancha buscarCanchaDisponiblePara(Reserva r) {
        Cancha[] all = canchas.todas();
        for (int i = 0; i < all.length; i++) {
            Cancha c = all[i];
            if (c == null) continue;
            if (r.getParticipantes() <= c.getCapacidadMax() &&
                c.estaDisponible(r.getFecha(), r.getHoraInicio(), r.getHoraFin())) {
                return c;
            }
        }
        return null;
    }

    // ---- Cola de espera interna ----
    private boolean agregarAEspera(Reserva r) {
        if (esperaLlena()) return false;
        espera[fin] = r;
        fin = (fin + 1) % espera.length;
        sizeEspera++;
        return true;
    }

    private Reserva sacarDeEspera() {
        if (esperaVacia()) return null;
        Reserva r = espera[frente];
        espera[frente] = null;
        frente = (frente + 1) % espera.length;
        sizeEspera--;
        return r;
    }

    private boolean esperaVacia() { return sizeEspera == 0; }
    private boolean esperaLlena() { return sizeEspera == espera.length; }
}