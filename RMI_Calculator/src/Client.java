import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class Client {
    public static void main(String[] args) {
        try {
            Registry registry = LocateRegistry.getRegistry("localhost", 1099);
            Calculator calc = (Calculator) registry.lookup("CalculatorService");

            System.out.println("5 + 3 = " + calc.add(5, 3));
            System.out.println("10 - 2 = " + calc.subtract(10, 2));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
