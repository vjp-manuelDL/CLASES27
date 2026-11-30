//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {

        Globos globos = new Globos();
        Amigo amigo1 = new Amigo(globos, "Amigo 1");
        Amigo amigo2 = new Amigo(globos, "Amigo 2");
        Amigo amigo3 = new Amigo(globos, "Amigo 3");
        amigo1.start();
        amigo2.start();
        amigo3.start();

        try {
            amigo1.join();
            amigo2.join();
            amigo3.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        System.out.println("Globos explotados: " + globos.getExplotados());

        System.out.println(amigo1.getNombre() + " ha explotado " + amigo1.getMisglobos() + " globos.");
        System.out.println(amigo2.getNombre() + " ha explotado " + amigo2.getMisglobos() + " globos.");
        System.out.println(amigo3.getNombre() + " ha explotado " + amigo3.getMisglobos() + " globos.");
    }
}