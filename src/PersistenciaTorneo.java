import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class PersistenciaTorneo {

    private static final String ARCHIVO = "torneo_guardado.txt";

    // Guarda el equipo del usuario y todo el arbol en pre-orden
    public static void guardar(Equipo usuario, ArbolTorneo arbol) {
        if (usuario == null || arbol == null || arbol.raiz == null) {
            return;
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(ARCHIVO))) {
            bw.write("USUARIO;" + usuario.nombre);
            bw.newLine();
            guardarNodoRec(bw, arbol.raiz);
        } catch (IOException e) {
            System.out.println("Error al guardar partida: " + e.getMessage());
        }
    }

    // Recorre el arbol en pre-orden: NODO;nivel;nombreGanador;resultado
    private static void guardarNodoRec(BufferedWriter bw, NodoTorneo n) throws IOException {
        if (n == null) {
            return;
        }

        String nombreGanador = (n.ganador != null) ? n.ganador.nombre : "NINGUNO";
        String res = (n.resultado != null && !n.resultado.isEmpty()) ? n.resultado : "-";

        bw.write("NODO;" + n.nivel + ";" + nombreGanador + ";" + res);
        bw.newLine();

        guardarNodoRec(bw, n.izq);
        guardarNodoRec(bw, n.der);
    }

    // Devuelve true si hay una partida guardada en disco
    public static boolean existeGuardado() {
        File f = new File(ARCHIVO);
        return f.exists() && f.length() > 0;
    }

    // Borra el archivo (por ejemplo cuando el torneo termina)
    public static void borrarGuardado() {
        File f = new File(ARCHIVO);
        if (f.exists()) {
            f.delete();
        }
    }

    // Carga el usuario y reconstruye el ArbolTorneo desde el .txt
    public static DatosGuardados cargar(List<Equipo> todosLosEquipos) {
        if (!existeGuardado()) {
            return null;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(ARCHIVO))) {
            String lineaUsuario = br.readLine();
            if (lineaUsuario == null || !lineaUsuario.startsWith("USUARIO;")) {
                return null;
            }

            String nombreUsuario = lineaUsuario.split(";", 2)[1];
            Equipo usuario = buscarEquipo(todosLosEquipos, nombreUsuario);
            if (usuario == null) {
                return null;
            }

            NodoTorneo raiz = leerNodoRec(br, todosLosEquipos);
            if (raiz == null) {
                return null;
            }

            ArbolTorneo arbol = new ArbolTorneo(todosLosEquipos);
            arbol.raiz = raiz;

            return new DatosGuardados(usuario, arbol);

        } catch (Exception e) {
            System.out.println("Error al cargar partida: " + e.getMessage());
            return null;
        }
    }

    private static NodoTorneo leerNodoRec(BufferedReader br, List<Equipo> equipos) throws IOException {
        String linea = br.readLine();
        if (linea == null) {
            return null;
        }

        String[] partes = linea.split(";", -1);
        int nivel = Integer.parseInt(partes[1]);
        String nombreGanador = partes[2];
        String res = partes[3].equals("-") ? "" : partes[3];

        Equipo ganador = nombreGanador.equals("NINGUNO") ? null : buscarEquipo(equipos, nombreGanador);

        // Si nivel == 0 es una hoja (equipo inicial)
        if (nivel == 0) {
            return new NodoTorneo(ganador);
        }

        // Si nivel > 0 es un partido con dos hijos
        NodoTorneo izq = leerNodoRec(br, equipos);
        NodoTorneo der = leerNodoRec(br, equipos);

        NodoTorneo nodo = new NodoTorneo(izq, der, nivel);
        nodo.ganador = ganador;
        nodo.resultado = res;
        return nodo;
    }

    private static Equipo buscarEquipo(List<Equipo> equipos, String nombre) {
        for (int i = 0; i < equipos.size(); i++) {
            if (equipos.get(i).nombre.equals(nombre)) {
                return equipos.get(i);
            }
        }
        return null;
    }

    // Clase auxiliar simple para devolver ambos objetos juntos
    public static class DatosGuardados {
        public Equipo usuario;
        public ArbolTorneo arbol;

        public DatosGuardados(Equipo usuario, ArbolTorneo arbol) {
            this.usuario = usuario;
            this.arbol = arbol;
        }
    }
}