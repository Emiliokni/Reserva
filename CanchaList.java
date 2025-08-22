/**
 * CanchaList: repositorio simple basado en arreglos.
 */
public class CanchaList {
    private Cancha[] canchas;
    private int conteo = 0;

    public CanchaList(int capacidad) {
        this.canchas = new Cancha[capacidad];
    }

    public boolean agregar(Cancha c) {
        if (conteo >= canchas.length) return false;
        canchas[conteo++] = c;
        return true;
    }

    public Cancha buscarPorNumero(int numero) {
        for (int i = 0; i < conteo; i++) {
            if (canchas[i].getNumero() == numero) return canchas[i];
        }
        return null;
    }

    public Cancha[] todas() {
        Cancha[] out = new Cancha[conteo];
        for (int i = 0; i < conteo; i++) out[i] = canchas[i];
        return out;
    }

    public int size() { return conteo; }
}