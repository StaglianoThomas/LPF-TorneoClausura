import estructuras.ABB;
import estructuras.Lista;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

/**
 * PERSISTENCIA DEL TORNEO (java.io, archivo de texto).
 *
 * FORMATO DEL ARCHIVO (una linea por registro, campos separados por ';'):
 *
 *   USUARIO;<nombre del equipo elegido>
 *   NODO;<nivel>;<ganador o NINGUNO>;<resultado "golesIzq-golesDer" o ->
 *   NODO;...            (el arbol completo en PRE-ORDEN: raiz, subarbol izquierdo, subarbol derecho)
 *
 *   nivel 0  = hoja: un equipo que entro al torneo (no tiene hijos)
 *   nivel >0 = partido (cuartos = 1, semifinal = 2, final = 3): le siguen sus dos hijos
 *
 * Ejemplo (torneo recien sorteado de 4 equipos, nada jugado):
 *   USUARIO;River Plate
 *   NODO;2;NINGUNO;-
 *   NODO;1;NINGUNO;-
 *   NODO;0;River Plate;-
 *   NODO;0;Boca Juniors;-
 *   NODO;1;NINGUNO;-
 *   ...
 *
 * RECONSTRUCCION: como el recorrido es pre-orden, al leer se vuelve a armar el arbol con la
 * misma recursion: cada nodo con nivel > 0 lee a continuacion su hijo izquierdo y su hijo derecho.
 *
 * TOLERANCIA A ERRORES: si el archivo no existe, esta vacio, esta incompleto, tiene lineas
 * mal formadas, equipos desconocidos o repetidos, o un arbol incoherente, cargar() devuelve
 * null (nunca tira una excepcion hacia afuera) y el juego sigue funcionando.
 */
public class PersistenciaTorneo {

    private static final String ARCHIVO = "torneo_guardado.txt";
    private static final String PREFIJO_USUARIO = "USUARIO;";
    private static final int NIVEL_MAXIMO = 10;

    // ------------------------------ GUARDAR ------------------------------

    public static void guardar(Equipo usuario, ArbolTorneo arbol) {
        guardar(usuario, arbol, ARCHIVO);
    }

    // Guarda el equipo del usuario y todo el arbol en pre-orden
    public static void guardar(Equipo usuario, ArbolTorneo arbol, String ruta) {
        if (usuario == null || arbol == null || arbol.raiz == null) {
            return;
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(ruta))) {
            bw.write(PREFIJO_USUARIO + usuario.nombre);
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

    // ------------------------------ ARCHIVO ------------------------------

    // Devuelve true si hay una partida guardada en disco
    public static boolean existeGuardado() {
        return existeGuardado(ARCHIVO);
    }

    public static boolean existeGuardado(String ruta) {
        File f = new File(ruta);
        return f.exists() && f.length() > 0;
    }

    // Borra el archivo (por ejemplo cuando el torneo termina)
    public static void borrarGuardado() {
        borrarGuardado(ARCHIVO);
    }

    public static void borrarGuardado(String ruta) {
        File f = new File(ruta);
        if (f.exists()) {
            f.delete();
        }
    }

    // ------------------------------ CARGAR ------------------------------

    public static DatosGuardados cargar(Lista<Equipo> todosLosEquipos) {
        return cargar(todosLosEquipos, ARCHIVO);
    }

    // Carga el usuario y reconstruye el ArbolTorneo desde el .txt. Devuelve null si falta o esta danado
    public static DatosGuardados cargar(Lista<Equipo> todosLosEquipos, String ruta) {
        if (!existeGuardado(ruta)) {
            return null;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(ruta))) {
            String lineaUsuario = br.readLine();
            if (lineaUsuario == null || !lineaUsuario.startsWith(PREFIJO_USUARIO)) {
                return null;
            }

            String nombreUsuario = lineaUsuario.substring(PREFIJO_USUARIO.length());
            Equipo usuario = buscarEquipo(todosLosEquipos, nombreUsuario);
            if (usuario == null) {
                return null;
            }

            NodoTorneo raiz = leerNodoRec(br, todosLosEquipos);

            // Si sobran lineas despues del arbol, el archivo esta danado
            if (br.readLine() != null) {
                return null;
            }

            if (!arbolValido(raiz, todosLosEquipos)) {
                return null;
            }

            return new DatosGuardados(usuario, new ArbolTorneo(raiz));

        } catch (IOException | RuntimeException e) {
            System.out.println("Error al cargar partida: " + e.getMessage());
            return null;
        }
    }

    // Lee un nodo (y, si es un partido, sus dos hijos). Lanza IOException si el archivo esta mal
    private static NodoTorneo leerNodoRec(BufferedReader br, Lista<Equipo> equipos) throws IOException {
        String linea = br.readLine();
        if (linea == null) {
            throw new IOException("El archivo termina antes de completar el arbol");
        }

        String[] partes = linea.split(";", -1);
        if (partes.length != 4 || !partes[0].equals("NODO")) {
            throw new IOException("Linea con formato invalido: " + linea);
        }

        int nivel;
        try {
            nivel = Integer.parseInt(partes[1]);
        } catch (NumberFormatException e) {
            throw new IOException("Nivel invalido: " + partes[1]);
        }
        if (nivel < 0 || nivel > NIVEL_MAXIMO) {
            throw new IOException("Nivel fuera de rango: " + nivel);
        }

        Equipo ganador = null;
        if (!partes[2].equals("NINGUNO")) {
            ganador = buscarEquipo(equipos, partes[2]);
            if (ganador == null) {
                throw new IOException("Equipo desconocido: " + partes[2]);
            }
        }
        String res = partes[3].equals("-") ? "" : partes[3];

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

    // El arbol leido tiene que ser coherente: una hoja por equipo (sin repetidos) y partidos bien armados
    private static boolean arbolValido(NodoTorneo raiz, Lista<Equipo> equipos) {
        if (raiz == null) {
            return false;
        }

        ABB<Equipo> vistos = new ABB<Equipo>();
        if (!validarRec(raiz, vistos)) {
            return false;
        }
        return vistos.cantidadNodos() == equipos.tamanio();
    }

    private static boolean validarRec(NodoTorneo n, ABB<Equipo> hojasVistas) {
        if (n.esHoja()) {
            // Toda hoja es un equipo, y un equipo no puede aparecer dos veces
            return n.nivel == 0 && n.ganador != null && hojasVistas.insertar(n.ganador);
        }

        if (n.izq == null || n.der == null) {
            return false;
        }
        if (n.izq.nivel != n.nivel - 1 || n.der.nivel != n.nivel - 1) {
            return false;
        }
        if (!validarRec(n.izq, hojasVistas) || !validarRec(n.der, hojasVistas)) {
            return false;
        }

        // Si el partido ya tiene ganador, tiene que ser uno de los dos que llegaron
        if (n.ganador != null) {
            if (n.izq.ganador == null || n.der.ganador == null) {
                return false;
            }
            return n.ganador.equals(n.izq.ganador) || n.ganador.equals(n.der.ganador);
        }
        return true;
    }

    private static Equipo buscarEquipo(Lista<Equipo> equipos, String nombre) {
        for (int i = 0; i < equipos.tamanio(); i++) {
            if (equipos.obtener(i).nombre.equals(nombre)) {
                return equipos.obtener(i);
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
