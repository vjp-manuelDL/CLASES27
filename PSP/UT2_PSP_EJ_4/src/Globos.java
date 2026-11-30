import java.util.concurrent.Semaphore;

public class Globos {
    static int cantidad = 1000;
    private int explotados = 0;

    private Semaphore semaforo = new Semaphore(1);

    public boolean explotar() {
        boolean exito = false;
        try {
            semaforo.acquire();
            if (explotados < cantidad) {
                explotados++;
                exito = true;
                System.out.println("Globo explotado: " + explotados);
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        } finally {
            semaforo.release();
        }
     return  exito;

    }
    public int getExplotados() {
        return explotados;
    }
}
