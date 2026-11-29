import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class HistorialTorneo {

    private static final String ARCHIVO_HISTORIAL = "historial_torneo.txt";
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // Agrega una linea al final del archivo sin borrar lo anterior (append = true)
    public static void registrarEvento(String texto) {
        String marcaTiempo = LocalDateTime.now().format(FORMATO);
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(ARCHIVO_HISTORIAL, true))) {
            bw.write("[" + marcaTiempo + "] " + texto);
            bw.newLine();
        } catch (IOException e) {
            System.out.println("Error escribiendo historial: " + e.getMessage());
        }
    }
}