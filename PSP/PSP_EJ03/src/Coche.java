public class Coche implements  Runnable {
    Parking parking;
    int numCoche;
    int plaza;

    public int getPlaza() { return plaza; }
    public void setPlaza(int plaza) { this.plaza = plaza; }

    public int getNumCoche() {
        return numCoche;
    }

    public void setNumCoche(int numCoche) {
        this.numCoche = numCoche;
    }

    public Coche(Parking parking, int numCoche){
        this.parking = parking;
        this.numCoche = numCoche;
    }

    @Override
    public void run() {
        System.out.println("Arranca el coche " + getNumCoche());

        try {
            Thread.sleep((long) (Math.random() * 4000));
            System.out.println("El coche " + getNumCoche() + " quiere entrar al parking");

            parking.entrarParking(this);

            Thread.sleep((long) (Math.random() * 9000));
            parking.salirParking(this);
        }catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

}
