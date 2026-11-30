import estructuras.ABB;
import estructuras.ArbolBinario;
import estructuras.Cola;
import estructuras.Coleccion;
import estructuras.Lista;
import estructuras.Pila;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Random;

/**
 * BATERIA DE PRUEBAS (sin librerias externas). Se ejecuta con:
 *
 *   javac -d out src/estructuras/*.java src/*.java
 *   java -cp out PruebasEstructuras
 *
 * Imprime OK / FALLO por cada verificacion y termina con codigo 1 si fallo alguna.
 * Las pruebas de persistencia usan archivos temporales: nunca tocan torneo_guardado.txt.
 */
public class PruebasEstructuras {

    private static int total = 0;
    private static int fallos = 0;

    interface Accion {
        void ejecutar() throws Exception;
    }

    static void verificar(String nombre, boolean condicion) {
        total = total + 1;
        if (condicion) {
            System.out.println("  OK     " + nombre);
        } else {
            fallos = fallos + 1;
            System.out.println("  FALLO  " + nombre);
        }
    }

    // Verifica que la accion lance exactamente esa clase de excepcion
    static void verificarExcepcion(String nombre, Class<? extends Exception> esperada, Accion accion) {
        boolean lanzo = false;
        try {
            accion.ejecutar();
        } catch (Exception e) {
            lanzo = esperada.isInstance(e);
        }
        verificar(nombre, lanzo);
    }

    static void seccion(String titulo) {
        System.out.println();
        System.out.println("== " + titulo + " ==");
    }

    // Convierte los elementos que salen de una Coleccion en texto "a,b,c" (vaciandola)
    static String vaciarATexto(Coleccion<Integer> c) {
        StringBuilder sb = new StringBuilder();
        while (!c.estaVacia()) {
            if (sb.length() > 0) {
                sb.append(",");
            }
            sb.append(c.quitar());
        }
        return sb.toString();
    }

    static boolean estaOrdenada(Lista<Integer> l) {
        for (int i = 1; i < l.tamanio(); i++) {
            if (l.obtener(i - 1) >= l.obtener(i)) {
                return false;
            }
        }
        return true;
    }

    // ------------------------------------------------------------------ LISTA, PILA, COLA

    static void pruebasLinealesPropias() {
        seccion("Lista");
        Lista<Integer> l = new Lista<Integer>();
        verificar("lista nueva esta vacia", l.estaVacia() && l.tamanio() == 0);

        l.agregar(1);
        l.agregar(2);
        l.agregar(3);
        verificar("agregar al final: [1, 2, 3]", l.toString().equals("[1, 2, 3]"));

        l.agregarAlInicio(0);
        verificar("agregarAlInicio: [0, 1, 2, 3]", l.toString().equals("[0, 1, 2, 3]") && l.tamanio() == 4);
        verificar("obtener(2) == 2", l.obtener(2) == 2);

        l.establecer(2, 20);
        verificar("establecer(2, 20)", l.obtener(2) == 20);

        verificar("eliminar(1) devuelve 1", l.eliminar(1) == 1);
        verificar("queda [0, 20, 3]", l.toString().equals("[0, 20, 3]"));

        l.eliminar(2);
        l.agregar(9);
        verificar("eliminar el ultimo y agregar de nuevo deja [0, 20, 9]", l.toString().equals("[0, 20, 9]"));

        verificar("contiene(9) y indiceDe(20) == 1", l.contiene(9) && l.indiceDe(20) == 1);
        verificar("indiceDe de un elemento ausente es -1", l.indiceDe(77) == -1);

        verificar("quitar() saca el primero", l.quitar() == 0 && l.tamanio() == 2);

        Lista<Integer> copia = l.copia();
        copia.agregar(5);
        verificar("copia es independiente de la original", l.tamanio() == 2 && copia.tamanio() == 3);

        l.vaciar();
        verificar("vaciar deja la lista vacia y reutilizable", l.estaVacia());
        l.agregar(4);
        verificar("se puede volver a usar despues de vaciar", l.toString().equals("[4]"));

        verificarExcepcion("obtener fuera de rango", IndexOutOfBoundsException.class, () -> new Lista<Integer>().obtener(0));
        verificarExcepcion("eliminar indice negativo", IndexOutOfBoundsException.class, () -> new Lista<Integer>().eliminar(-1));
        verificarExcepcion("agregar null", IllegalArgumentException.class, () -> new Lista<Integer>().agregar(null));
        verificarExcepcion("quitar de lista vacia", IllegalStateException.class, () -> new Lista<Integer>().quitar());

        Lista<Integer> numeros = new Lista<Integer>();
        int suma = 0;
        for (int i = 1; i <= 20; i++) {
            numeros.agregar(i);
            suma = suma + i;
        }
        numeros.mezclar(new Random(1));
        int sumaMezclada = 0;
        for (int i = 0; i < numeros.tamanio(); i++) {
            sumaMezclada = sumaMezclada + numeros.obtener(i);
        }
        verificar("mezclar conserva los 20 elementos", numeros.tamanio() == 20 && sumaMezclada == suma);
        verificar("mezclar cambia el orden", !estaOrdenada(numeros));

        seccion("Pila");
        Pila<Integer> p = new Pila<Integer>();
        p.apilar(1);
        p.apilar(2);
        p.apilar(3);
        verificar("tope es el ultimo apilado", p.tope() == 3);
        verificar("aLista va de la base al tope y no vacia la pila", p.aLista().toString().equals("[1, 2, 3]") && p.tamanio() == 3);
        verificar("desapilar sale en orden LIFO", p.desapilar() == 3 && p.desapilar() == 2 && p.desapilar() == 1);
        verificar("pila vacia al final", p.estaVacia());
        verificarExcepcion("desapilar de pila vacia", IllegalStateException.class, () -> new Pila<Integer>().desapilar());
        verificarExcepcion("tope de pila vacia", IllegalStateException.class, () -> new Pila<Integer>().tope());

        seccion("Cola");
        Cola<Integer> c = new Cola<Integer>();
        c.encolar(1);
        c.encolar(2);
        c.encolar(3);
        verificar("frente es el primero que entro", c.frente() == 1);
        verificar("aLista va del frente al final", c.aLista().toString().equals("[1, 2, 3]"));
        verificar("desencolar sale en orden FIFO", c.desencolar() == 1 && c.desencolar() == 2 && c.desencolar() == 3);
        verificar("cola vacia al final", c.estaVacia());
        c.encolar(8);
        verificar("la cola se reutiliza despues de vaciarse", c.frente() == 8 && c.tamanio() == 1);
        verificarExcepcion("desencolar de cola vacia", IllegalStateException.class, () -> new Cola<Integer>().desencolar());

        seccion("Polimorfismo: misma interfaz Coleccion, distinto orden de salida");
        Coleccion<Integer>[] estructuras = crearEstructuras();
        String[] esperado = {"1,2,3", "3,2,1", "1,2,3"};
        String[] nombres = {"Lista", "Pila", "Cola"};
        for (int i = 0; i < estructuras.length; i++) {
            estructuras[i].agregar(1);
            estructuras[i].agregar(2);
            estructuras[i].agregar(3);
            verificar(nombres[i] + ": ver() no saca nada", estructuras[i].tamanio() == 3);
            verificar(nombres[i] + ": agregar 1,2,3 y quitar -> " + esperado[i], vaciarATexto(estructuras[i]).equals(esperado[i]));
        }
    }

    @SuppressWarnings("unchecked")
    static Coleccion<Integer>[] crearEstructuras() {
        Coleccion<Integer>[] arreglo = (Coleccion<Integer>[]) new Coleccion[3];
        arreglo[0] = new Lista<Integer>();
        arreglo[1] = new Pila<Integer>();
        arreglo[2] = new Cola<Integer>();
        return arreglo;
    }

    // ------------------------------------------------------------------ ARBOLES

    static void pruebasArbolBinario() {
        seccion("ArbolBinario generico");
        ArbolBinario<Integer> vacio = new ArbolBinario<Integer>();
        verificar("arbol vacio: altura 0, 0 nodos, 0 hojas", vacio.estaVacio() && vacio.altura() == 0
                && vacio.cantidadNodos() == 0 && vacio.cantidadHojas() == 0);
        verificar("arbol vacio: los 4 recorridos devuelven lista vacia", vacio.preorden().estaVacia()
                && vacio.inorden().estaVacia() && vacio.postorden().estaVacia() && vacio.porNiveles().estaVacia());

        ArbolBinario<Integer> a = new ArbolBinario<Integer>();
        for (int i = 1; i <= 7; i++) {
            a.insertarPorNiveles(i);
        }
        verificar("preorden  = [1, 2, 4, 5, 3, 6, 7]", a.preorden().toString().equals("[1, 2, 4, 5, 3, 6, 7]"));
        verificar("inorden   = [4, 2, 5, 1, 6, 3, 7]", a.inorden().toString().equals("[4, 2, 5, 1, 6, 3, 7]"));
        verificar("postorden = [4, 5, 2, 6, 7, 3, 1]", a.postorden().toString().equals("[4, 5, 2, 6, 7, 3, 1]"));
        verificar("porNiveles= [1, 2, 3, 4, 5, 6, 7]", a.porNiveles().toString().equals("[1, 2, 3, 4, 5, 6, 7]"));
        verificar("altura 3, 7 nodos, 4 hojas", a.altura() == 3 && a.cantidadNodos() == 7 && a.cantidadHojas() == 4);

        a.insertarPorNiveles(8);
        verificar("con un 8vo nodo: altura 4, 8 nodos, 4 hojas", a.altura() == 4 && a.cantidadNodos() == 8 && a.cantidadHojas() == 4);
        verificar("contiene(8) y no contiene(99)", a.contiene(8) && !a.contiene(99));
        verificarExcepcion("insertar null", IllegalArgumentException.class, () -> new ArbolBinario<Integer>().insertarPorNiveles(null));

        ArbolBinario<String> palabras = new ArbolBinario<String>();
        palabras.insertarPorNiveles("raiz");
        palabras.insertarPorNiveles("izq");
        palabras.insertarPorNiveles("der");
        verificar("es generico: funciona con String", palabras.preorden().toString().equals("[raiz, izq, der]")
                && palabras.inorden().toString().equals("[izq, raiz, der]"));
    }

    static void pruebasABB() {
        seccion("ABB (insertar, buscar, eliminar)");
        ABB<Integer> abb = new ABB<Integer>();
        int[] datos = {50, 30, 70, 20, 40, 60, 80};
        for (int i = 0; i < datos.length; i++) {
            abb.insertar(datos[i]);
        }
        verificar("inorden sale ordenado", abb.inorden().toString().equals("[20, 30, 40, 50, 60, 70, 80]"));
        verificar("preorden conserva la forma del ABB", abb.preorden().toString().equals("[50, 30, 20, 40, 70, 60, 80]"));
        verificar("no admite repetidos", !abb.insertar(50) && abb.cantidadNodos() == 7);
        verificar("minimo = 20 y maximo = 80", abb.minimo() == 20 && abb.maximo() == 80);
        verificar("contiene 60 y no contiene 65", abb.contiene(60) && !abb.contiene(65));

        verificar("eliminar un valor que no esta devuelve false", !abb.eliminar(99));

        verificar("eliminar HOJA (20)", abb.eliminar(20) && abb.inorden().toString().equals("[30, 40, 50, 60, 70, 80]"));
        verificar("eliminar nodo con UN hijo (30)", abb.eliminar(30) && abb.inorden().toString().equals("[40, 50, 60, 70, 80]"));
        verificar("eliminar nodo con DOS hijos, la raiz (50)", abb.eliminar(50) && abb.inorden().toString().equals("[40, 60, 70, 80]"));
        verificar("tras eliminar sigue ordenado y sin el 50", estaOrdenada(abb.inorden()) && !abb.contiene(50));
        verificar("la raiz nueva es el sucesor inorden (60)", abb.preorden().obtener(0) == 60);

        abb.eliminar(40);
        abb.eliminar(60);
        abb.eliminar(70);
        abb.eliminar(80);
        verificar("se puede vaciar eliminando todo", abb.estaVacio() && abb.inorden().estaVacia());
        verificarExcepcion("minimo de ABB vacio", IllegalStateException.class, () -> new ABB<Integer>().minimo());
        verificarExcepcion("insertarPorNiveles esta prohibido en un ABB", UnsupportedOperationException.class,
                () -> new ABB<Integer>().insertarPorNiveles(1));

        // Prueba de estres: 300 claves al azar, se eliminan 150 en otro orden y se controla todo
        Random azar = new Random(7);
        ABB<Integer> grande = new ABB<Integer>();
        Lista<Integer> claves = new Lista<Integer>();
        while (claves.tamanio() < 300) {
            int k = azar.nextInt(10000);
            if (grande.insertar(k)) {
                claves.agregar(k);
            }
        }
        claves.mezclar(azar);
        boolean todasEliminadas = true;
        for (int i = 0; i < 150; i++) {
            todasEliminadas = todasEliminadas && grande.eliminar(claves.obtener(i));
        }
        boolean restantesPresentes = true;
        for (int i = 150; i < 300; i++) {
            restantesPresentes = restantesPresentes && grande.contiene(claves.obtener(i));
        }
        boolean eliminadasAusentes = true;
        for (int i = 0; i < 150; i++) {
            eliminadasAusentes = eliminadasAusentes && !grande.contiene(claves.obtener(i));
        }
        verificar("estres: 150 eliminaciones correctas", todasEliminadas && grande.cantidadNodos() == 150);
        verificar("estres: quedan los 150 restantes y ninguno de los eliminados", restantesPresentes && eliminadasAusentes);
        verificar("estres: el inorden sigue estrictamente ordenado", estaOrdenada(grande.inorden()));
    }

    // ------------------------------------------------------------------ GRAFO

    static void pruebasGrafo() {
        seccion("Grafo de la cancha (BFS, DFS, camino minimo)");
        Grafo g = LogicaPartido.crearCancha();
        int n = g.vertices.tamanio();

        verificar("12 vertices (11 jugadores + arco)", n == 12);
        verificar("26 aristas", g.aristas.tamanio() == 26);
        verificar("la cancha es un grafo conexo", g.esConexo());

        // Referencia independiente: Floyd-Warshall sobre las mismas adyacencias
        int infinito = 1000000;
        int[][] d = new int[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (i == j) {
                    d[i][j] = 0;
                } else if (g.sonAdyacentes(i, j)) {
                    d[i][j] = 1;
                } else {
                    d[i][j] = infinito;
                }
            }
        }
        for (int k = 0; k < n; k++) {
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    if (d[i][k] + d[k][j] < d[i][j]) {
                        d[i][j] = d[i][k] + d[k][j];
                    }
                }
            }
        }

        boolean distanciasOk = true;
        boolean caminosOk = true;
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                int esperado = d[i][j] >= infinito ? -1 : d[i][j];
                if (g.minimoPases(i, j) != esperado) {
                    distanciasOk = false;
                }

                Lista<Integer> camino = g.caminoMinimo(i, j);
                if (esperado == -1) {
                    caminosOk = caminosOk && camino.estaVacia();
                } else {
                    boolean valido = camino.tamanio() == esperado + 1
                            && camino.obtener(0) == i
                            && camino.obtener(camino.tamanio() - 1) == j;
                    for (int t = 1; t < camino.tamanio(); t++) {
                        valido = valido && g.sonAdyacentes(camino.obtener(t - 1), camino.obtener(t));
                    }
                    caminosOk = caminosOk && valido;
                }
            }
        }
        verificar("minimoPases coincide con Floyd-Warshall en los 144 pares", distanciasOk);
        verificar("caminoMinimo es un camino valido y de largo minimo en los 144 pares", caminosOk);
        verificar("minimoPases(5, 5) == 0", g.minimoPases(5, 5) == 0);

        Lista<Integer> recorrido = g.dfs(0);
        boolean sinRepetidos = true;
        for (int i = 0; i < recorrido.tamanio(); i++) {
            for (int j = i + 1; j < recorrido.tamanio(); j++) {
                if (recorrido.obtener(i).equals(recorrido.obtener(j))) {
                    sinRepetidos = false;
                }
            }
        }
        verificar("dfs(0) empieza en 0 y visita los 12 jugadores sin repetir",
                recorrido.obtener(0) == 0 && recorrido.tamanio() == 12 && sinRepetidos);

        // Cada jugador que se visita (salvo el primero) tiene que ser vecino de alguno ya visitado
        boolean cadenaOk = true;
        for (int i = 1; i < recorrido.tamanio(); i++) {
            boolean vecinoDeAnterior = false;
            for (int j = 0; j < i; j++) {
                if (g.sonAdyacentes(recorrido.obtener(j), recorrido.obtener(i))) {
                    vecinoDeAnterior = true;
                }
            }
            cadenaOk = cadenaOk && vecinoDeAnterior;
        }
        verificar("dfs: cada visitado es vecino de uno visitado antes", cadenaOk);

        Grafo partido = new Grafo();
        partido.agregarVertice(1, "A", 0, 0);
        partido.agregarVertice(2, "B", 0, 0);
        partido.agregarVertice(3, "C", 0, 0);
        partido.agregarArista(0, 1);
        verificar("grafo desconectado: esConexo() == false", !partido.esConexo());
        verificar("grafo desconectado: minimoPases(0, 2) == -1", partido.minimoPases(0, 2) == -1);
        verificar("grafo desconectado: caminoMinimo vacio", partido.caminoMinimo(0, 2).estaVacia());
        verificar("grafo desconectado: dfs(0) solo alcanza A y B", partido.dfs(0).toString().equals("[0, 1]"));
        verificarExcepcion("vertice inexistente", IllegalArgumentException.class, () -> partido.caminoMinimo(0, 99));
    }

    // ------------------------------------------------------------------ ARBOL DEL TORNEO

    static void pruebasTorneo() {
        seccion("ArbolTorneo + ABB de equipos en carrera");
        Lista<Equipo> equipos = Equipo.todos();
        ArbolTorneo arbol = new ArbolTorneo(equipos);

        Lista<Equipo> vivos = arbol.equiposEnCarrera();
        boolean ordenAlfabetico = true;
        for (int i = 1; i < vivos.tamanio(); i++) {
            if (vivos.obtener(i - 1).compareTo(vivos.obtener(i)) >= 0) {
                ordenAlfabetico = false;
            }
        }
        verificar("al empezar siguen en carrera los 8 equipos, ordenados", vivos.tamanio() == 8 && ordenAlfabetico);
        verificar("el nivel de la raiz es 3 (final)", arbol.raiz.nivel == 3);

        Equipo usuario = equipos.obtener(0);
        arbol.resolverOtrosPartidos(usuario);
        verificar("simulados los demas partidos quedan 4 equipos", arbol.equiposEnCarrera().tamanio() == 4);
        verificar("el usuario sigue en carrera (todavia no jugo)", arbol.equiposEnCarrera().contiene(usuario));

        NodoTorneo suPartido = arbol.partidoDeUsuario(usuario);
        Equipo rival = suPartido.rivalDe(usuario);
        arbol.registrar(suPartido, usuario, 2, 0);
        verificar("el perdedor sale del ABB y el ganador queda", !arbol.equiposEnCarrera().contiene(rival)
                && arbol.equiposEnCarrera().contiene(usuario) && arbol.equiposEnCarrera().tamanio() == 3);

        ArbolTorneo completo = new ArbolTorneo(equipos);
        completo.resolverOtrosPartidos(null);
        verificar("torneo completo: hay campeon", completo.raiz.ganador != null);
        verificar("torneo completo: en carrera queda solo el campeon",
                completo.equiposEnCarrera().tamanio() == 1 && completo.equiposEnCarrera().obtener(0).equals(completo.raiz.ganador));
    }

    // ------------------------------------------------------------------ PERSISTENCIA

    static String volcar(NodoTorneo n) {
        if (n == null) {
            return "";
        }
        String g = n.ganador == null ? "-" : n.ganador.nombre;
        return "(" + n.nivel + ":" + g + ":" + n.resultado + volcar(n.izq) + volcar(n.der) + ")";
    }

    static String leerArchivo(String ruta) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader(ruta))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                sb.append(linea).append("\n");
            }
        }
        return sb.toString();
    }

    static void escribirArchivo(String ruta, String contenido) throws IOException {
        try (FileWriter fw = new FileWriter(ruta)) {
            fw.write(contenido);
        }
    }

    static boolean cargaFalla(Lista<Equipo> equipos, String ruta, String contenido) throws IOException {
        escribirArchivo(ruta, contenido);
        return PersistenciaTorneo.cargar(equipos, ruta) == null;
    }

    static void pruebasPersistencia() throws IOException {
        seccion("Persistencia (java.io)");
        Lista<Equipo> equipos = Equipo.todos();
        Equipo usuario = equipos.obtener(2);

        File temporal = File.createTempFile("torneo_prueba", ".txt");
        temporal.deleteOnExit();
        String ruta = temporal.getAbsolutePath();

        ArbolTorneo arbol = new ArbolTorneo(equipos);
        arbol.resolverOtrosPartidos(usuario);

        PersistenciaTorneo.guardar(usuario, arbol, ruta);
        verificar("guardar crea un archivo con contenido", PersistenciaTorneo.existeGuardado(ruta));

        PersistenciaTorneo.DatosGuardados datos = PersistenciaTorneo.cargar(equipos, ruta);
        verificar("cargar devuelve datos", datos != null);
        verificar("se recupera el equipo del usuario", datos != null && datos.usuario.equals(usuario));
        verificar("el arbol reconstruido es identico (partidos, ganadores y resultados)",
                datos != null && volcar(datos.arbol.raiz).equals(volcar(arbol.raiz)));
        verificar("el ABB de equipos en carrera tambien se reconstruye",
                datos != null && datos.arbol.equiposEnCarrera().toString().equals(arbol.equiposEnCarrera().toString()));
        verificar("se puede seguir jugando: el partido del usuario esta pendiente",
                datos != null && datos.arbol.partidoDeUsuario(usuario) != null);

        // Archivo guardado valido, para fabricar versiones danadas
        String valido = leerArchivo(ruta);
        String[] lineas = valido.split("\n");

        PersistenciaTorneo.borrarGuardado(ruta);
        verificar("borrarGuardado elimina el archivo", !PersistenciaTorneo.existeGuardado(ruta));
        verificar("archivo inexistente: cargar devuelve null", PersistenciaTorneo.cargar(equipos, ruta) == null);

        escribirArchivo(ruta, "");
        verificar("archivo vacio: cargar devuelve null", PersistenciaTorneo.cargar(equipos, ruta) == null);

        verificar("danado: texto cualquiera", cargaFalla(equipos, ruta, "hola mundo\nesto no es un torneo\n"));

        StringBuilder truncado = new StringBuilder();
        for (int i = 0; i < lineas.length - 3; i++) {
            truncado.append(lineas[i]).append("\n");
        }
        verificar("danado: archivo cortado a la mitad", cargaFalla(equipos, ruta, truncado.toString()));

        verificar("danado: sobran lineas al final", cargaFalla(equipos, ruta, valido + "NODO;0;River Plate;-\n"));
        verificar("danado: equipo desconocido",
                cargaFalla(equipos, ruta, valido.replaceFirst("NODO;0;[^;]+;", "NODO;0;Equipo Fantasma;")));
        verificar("danado: usuario desconocido", cargaFalla(equipos, ruta, valido.replaceFirst("USUARIO;[^\n]+", "USUARIO;Nadie FC")));
        verificar("danado: nivel que no es numero", cargaFalla(equipos, ruta, valido.replaceFirst("NODO;3;", "NODO;tres;")));
        verificar("danado: linea con campos de menos", cargaFalla(equipos, ruta, valido.replaceFirst("NODO;0;", "NODO;")));

        // Dos hojas con el mismo equipo: tiene que detectarlo el ABB
        String primerEquipo = lineas[3].split(";")[2];
        String segundoEquipo = lineas[4].split(";")[2];
        verificar("danado: equipo repetido en dos hojas",
                cargaFalla(equipos, ruta, valido.replaceFirst("NODO;0;" + segundoEquipo + ";", "NODO;0;" + primerEquipo + ";")));

        // Arbol recien sorteado pero con un ganador de la final que nadie jugo
        ArbolTorneo recien = new ArbolTorneo(equipos);
        PersistenciaTorneo.guardar(usuario, recien, ruta);
        String sinJugar = leerArchivo(ruta);
        verificar("sin danar, un torneo recien sorteado carga bien", PersistenciaTorneo.cargar(equipos, ruta) != null);
        verificar("danado: final con ganador pero sin semifinalistas definidos",
                cargaFalla(equipos, ruta, sinJugar.replaceFirst("NODO;3;NINGUNO;-", "NODO;3;River Plate;2-1")));

        PersistenciaTorneo.borrarGuardado(ruta);
    }

    // ------------------------------------------------------------------ MAIN

    public static void main(String[] args) throws Exception {
        pruebasLinealesPropias();
        pruebasArbolBinario();
        pruebasABB();
        pruebasGrafo();
        pruebasTorneo();
        pruebasPersistencia();

        System.out.println();
        System.out.println("Resultado: " + (total - fallos) + " de " + total + " verificaciones OK");
        if (fallos > 0) {
            System.out.println("HAY " + fallos + " FALLOS");
            System.exit(1);
        }
        System.out.println("TODO OK");
    }
}
