/**
 * ReservaList: repositorio simple de reservas basado en arreglos.
 */
public class ReservaList {
    private Reserva[] reservas;
    private int conteo = 0;

    public ReservaList(int capacidad) {
        this.reservas = new Reserva[capacidad];
    }

    public boolean agregar(Reserva r) {
        if (conteo >= reservas.length) return false;
        reservas[conteo++] = r;
        return true;
    }

    public Reserva buscarPorId(int id) {
        for (int i = 0; i < conteo; i++) {
            if (reservas[i].getId() == id) return reservas[i];
        }
        return null;
    }

    public Reserva[] todas() {
        Reserva[] out = new Reserva[conteo];
        for (int i = 0; i < conteo; i++) out[i] = reservas[i];
        return out;
    }

    /** Devuelve solo reservas CONFIRMADAS de una cancha concreta. */
    public Reserva[] porCancha(int numeroCancha) {
        int count = 0;
        for (int i = 0; i < conteo; i++) {
            Reserva r = reservas[i];
            if (r.getEstado() == EstadoReserva.CONFIRMADA &&
                r.getCanchaAsignada() != null &&
                r.getCanchaAsignada().getNumero() == numeroCancha) {
                count++;
            }
        }
        Reserva[] out = new Reserva[count];
        int k = 0;
        for (int i = 0; i < conteo; i++) {
            Reserva r = reservas[i];
            if (r.getEstado() == EstadoReserva.CONFIRMADA &&
                r.getCanchaAsignada() != null &&
                r.getCanchaAsignada().getNumero() == numeroCancha) {
                out[k++] = r;
            }
        }
        return out;
    }

    public int size() { return conteo; }
}