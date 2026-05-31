import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class ProbarConexion {
    public static void main(String[] args) {
        try (Connection conn = ConexionBD.conectar();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT DATABASE()")) {
            rs.next();
            System.out.println("Conexion OK. Base de datos activa: " + rs.getString(1));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
