import java.util.concurrent.Semaphore;

public class Parking {
    static final int Capacidad = 2;

    private Semaphore semaforo = new Semaphore(Capacidad, true);
    private boolean[] ocupada = new boolean[Capacidad];   // ← false = libre (por defecto todas libres)

    // ← busca una plaza libre y la ocupa (solo un coche a la vez)
    private synchronized int ocuparPlaza() {
        for (int i = 0; i < Capacidad; i++) {
            if (!ocupada[i]) {
                ocupada[i] = true;
                return i;
            }
        }
        return -1;
    }

    // ← libera la plaza
    private synchronized void liberarPlaza(int p) {
        ocupada[p] = false;
    }

    public void entrarParking(Coche coche) {
        try {
            semaforo.acquire();
            int plaza = ocuparPlaza();                    // ←
            coche.setPlaza(plaza);                        // ←
            System.out.println("El coche " + coche.getNumCoche() + " entra en la plaza " + (plaza + 1)
                    + ". Plazas libres: " + semaforo.availablePermits());
            System.out.println("Coches esperando a entrar: " + semaforo.getQueueLength());
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public void salirParking(Coche coche) {
        liberarPlaza(coche.getPlaza());                   // ←
        semaforo.release();                               // ← ANTES del mensaje
        System.out.println("El coche " + coche.getNumCoche() + " sale de la plaza " + (coche.getPlaza() + 1)
                + ". Plazas libres: " + semaforo.availablePermits());
    }
}