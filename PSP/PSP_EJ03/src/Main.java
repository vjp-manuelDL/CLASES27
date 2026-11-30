//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {

        Parking parking = new Parking();

        for (int i= 0; i< 5; i++){
            Coche coche =new Coche(parking, i);
            Thread thread = new Thread(coche);
            thread.start();

        }

    }
}