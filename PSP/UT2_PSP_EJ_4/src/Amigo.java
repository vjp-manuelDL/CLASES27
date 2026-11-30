public class Amigo extends Thread{
    private Globos globos;
    private String nombre;
    private int misglobos = 0;

    public Amigo(Globos globos, String nombre) {
        this.globos = globos;
        this.nombre = nombre;
    }

    public int getMisglobos() {
        return misglobos;
    }

    public String getNombre() {
        return nombre;
    }

    @Override
    public void run(){
        while (globos.explotar()){
            misglobos++;
            System.out.println(nombre + " ha explotado un globo. Total: " + misglobos);
            try {
                Thread.sleep(1);
            } catch (InterruptedException e){
                e.printStackTrace();
            }

        }
    }
}
