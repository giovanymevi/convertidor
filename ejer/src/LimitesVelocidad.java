import java.util.Scanner;

public class LimitesVelocidad {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.println("Ingrese su velocidad en km/h:");
        int velocidad = sc.nextInt();

        // Definimos grupos de límites
        int limiteCiudad = 50;
        int limiteCarretera = 80;
        int limiteAutopista = 120;

        if (velocidad <= limiteCiudad) {
            System.out.println("Grupo: Ciudad (límite 50 km/h)");
            if (velocidad > limiteCiudad) {
                System.out.println("Está infringiendo el límite de velocidad en ciudad.");
            } else {
                System.out.println("Está dentro del límite permitido en ciudad.");
            }
        } else if (velocidad <= limiteCarretera) {
            System.out.println("Grupo: Carretera (límite 80 km/h)");
            if (velocidad > limiteCarretera) {
                System.out.println("Está infringiendo el límite de velocidad en carretera.");
            } else {
                System.out.println("Está dentro del límite permitido en carretera.");
            }
        } else if (velocidad <= limiteAutopista) {
            System.out.println("Grupo: Autopista (límite 120 km/h)");
            if (velocidad > limiteAutopista) {
                System.out.println("Está infringiendo el límite de velocidad en autopista.");
            } else {
                System.out.println("Está dentro del límite permitido en autopista.");
            }
        } else {
            System.out.println("Velocidad superior a 120 km/h: ¡Exceso de velocidad grave!");
        }

        sc.close();
    }
}
