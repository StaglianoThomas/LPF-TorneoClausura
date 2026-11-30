// ============================ LOGICA: GRAFO ================================

import estructuras.Cola;
import estructuras.Lista;
import estructuras.Pila;

class Grafo {

    // Clase interna: cada jugador de la cancha es un vertice
    static class Vertice {
        int id;
        int dorsal;
        String nombre;
        double x;
        double y;

        Vertice(int id, int dorsal, String nombre, double x, double y) {
            this.id = id;
            this.dorsal = dorsal;
            this.nombre = nombre;
            this.x = x;
            this.y = y;
        }
    }

    // SIN PESOS: solo guarda los extremos (a, b); todas las aristas valen 1 pase
    static class Arista {
        int a;
        int b;

        Arista(int a, int b) {
            this.a = a;
            this.b = b;
        }
    }

    //12 vertices (0..11) | aristas: para dibujar lineas punteadas | ady: lista de adyacencia (grafo disperso: O(V+E) vs matriz O(V^2))
    Lista<Vertice> vertices = new Lista<Vertice>();
    Lista<Arista> aristas = new Lista<Arista>();
    Lista<Lista<Integer>> ady = new Lista<Lista<Integer>>();

    int agregarVertice(int dorsal, String nombre, double x, double y) {
        int id = vertices.tamanio();
        vertices.agregar(new Vertice(id, dorsal, nombre, x, y));
        ady.agregar(new Lista<Integer>());
        return id;
    }

    //NO DIRIGIDO: guarda la conexion en las dos listas (a <-> b)
    void agregarArista(int a, int b) {
        validarVertice(a);
        validarVertice(b);
        aristas.agregar(new Arista(a, b));
        ady.obtener(a).agregar(b);
        ady.obtener(b).agregar(a);
    }

    //Valida si hay pase directo buscando en ady[a] - O(grado del vertice)
    boolean sonAdyacentes(int a, int b) {
        Lista<Integer> vecinos = ady.obtener(a);
        for (int i = 0; i < vecinos.tamanio(); i++) {
            if (vecinos.obtener(i) == b) {
                return true;
            }
        }
        return false;
    }

    //BFS - O(V+E): camino con menos pases de 'origen' a 'destino', usando una COLA (FIFO).
    //Como no hay pesos no hace falta Dijkstra: el primer camino que encuentra el BFS ya es el mas corto.
    //Devuelve los ids de los jugadores en orden (origen ... destino) o una lista VACIA si no hay camino.
    Lista<Integer> caminoMinimo(int origen, int destino) {
        validarVertice(origen);
        validarVertice(destino);

        int cantidad = vertices.tamanio();

        // padre[v] = jugador desde el que llegamos a v (-1 = todavia no visitado)
        int[] padre = new int[cantidad];
        boolean[] visitado = new boolean[cantidad];
        for (int i = 0; i < cantidad; i++) {
            padre[i] = -1;
        }

        Cola<Integer> cola = new Cola<Integer>();
        visitado[origen] = true;
        cola.encolar(origen);

        boolean llego = false;

        while (!cola.estaVacia() && !llego) {
            int u = cola.desencolar();

            if (u == destino) {
                llego = true;
            } else {
                Lista<Integer> vecinos = ady.obtener(u);
                for (int i = 0; i < vecinos.tamanio(); i++) {
                    int v = vecinos.obtener(i);
                    if (!visitado[v]) {
                        visitado[v] = true;
                        padre[v] = u;
                        cola.encolar(v);
                    }
                }
            }
        }

        Lista<Integer> camino = new Lista<Integer>();
        if (!llego) {
            return camino;
        }

        // Reconstruccion: se sigue 'padre' desde el destino hacia atras apilando,
        // y al desapilar sale en el orden correcto (origen -> destino)
        Pila<Integer> pila = new Pila<Integer>();
        int actual = destino;
        pila.apilar(actual);
        while (actual != origen) {
            actual = padre[actual];
            pila.apilar(actual);
        }

        while (!pila.estaVacia()) {
            camino.agregar(pila.desapilar());
        }
        return camino;
    }

    //Cantidad minima de pases (aristas del camino minimo) o -1 si no se puede llegar
    int minimoPases(int origen, int destino) {
        Lista<Integer> camino = caminoMinimo(origen, destino);
        if (camino.estaVacia()) {
            return -1;
        }
        return camino.tamanio() - 1;
    }

    //DFS ITERATIVO - O(V+E): orden en que se visitan los jugadores alcanzables desde 'origen',
    //usando una PILA (LIFO). Se apilan los vecinos al reves para visitar primero al primero de la lista.
    Lista<Integer> dfs(int origen) {
        validarVertice(origen);

        boolean[] visitado = new boolean[vertices.tamanio()];
        Lista<Integer> orden = new Lista<Integer>();

        Pila<Integer> pila = new Pila<Integer>();
        pila.apilar(origen);

        while (!pila.estaVacia()) {
            int u = pila.desapilar();

            if (!visitado[u]) {
                visitado[u] = true;
                orden.agregar(u);

                Lista<Integer> vecinos = ady.obtener(u);
                for (int i = vecinos.tamanio() - 1; i >= 0; i--) {
                    int v = vecinos.obtener(i);
                    if (!visitado[v]) {
                        pila.apilar(v);
                    }
                }
            }
        }
        return orden;
    }

    //Un grafo es conexo si desde un vertice se llega a todos los demas.
    //LogicaPartido lo chequea al armar la cancha: si no fuera conexo habria jugadores a los que nunca se les puede pasar.
    boolean esConexo() {
        if (vertices.estaVacia()) {
            return true;
        }
        return dfs(0).tamanio() == vertices.tamanio();
    }

    private void validarVertice(int v) {
        if (v < 0 || v >= vertices.tamanio()) {
            throw new IllegalArgumentException("Vertice inexistente: " + v);
        }
    }
}
