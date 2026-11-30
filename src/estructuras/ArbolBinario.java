package estructuras;

/**
 * ARBOL BINARIO GENERICO: sirve para cualquier tipo T (Equipo, Integer, String...).
 *
 * Todos los metodos recursivos tienen el mismo CASO BASE: un nodo nulo (arbol vacio)
 * no aporta nada y corta la recursion.
 *
 * Los cuatro recorridos devuelven una Lista (propia) con los datos en el orden visitado:
 *   preorden  : raiz, izquierdo, derecho
 *   inorden   : izquierdo, raiz, derecho   (en un ABB sale ORDENADO)
 *   postorden : izquierdo, derecho, raiz   (el torneo se resuelve asi: primero los hijos)
 *   porNiveles: de arriba hacia abajo, de izquierda a derecha (usa una Cola)
 *
 * COMPLEJIDAD (n = cantidad de nodos, h = altura):
 *   recorridos, cantidadNodos, cantidadHojas, contiene ... O(n)
 *   altura ............................................... O(n)
 *   insertarPorNiveles ................................... O(n)
 */
public class ArbolBinario<T> {

    protected NodoArbol<T> raiz = null;

    public boolean estaVacio() {
        return raiz == null;
    }

    // Inserta en el primer lugar libre recorriendo por niveles: deja el arbol COMPLETO - O(n)
    public void insertarPorNiveles(T dato) {
        if (dato == null) {
            throw new IllegalArgumentException("El arbol no admite datos nulos");
        }

        NodoArbol<T> nuevo = new NodoArbol<T>(dato);
        if (raiz == null) {
            raiz = nuevo;
            return;
        }

        Cola<NodoArbol<T>> pendientes = new Cola<NodoArbol<T>>();
        pendientes.encolar(raiz);

        while (true) {
            NodoArbol<T> actual = pendientes.desencolar();

            if (actual.izq == null) {
                actual.izq = nuevo;
                return;
            }
            if (actual.der == null) {
                actual.der = nuevo;
                return;
            }

            pendientes.encolar(actual.izq);
            pendientes.encolar(actual.der);
        }
    }

    // Altura: un arbol vacio mide 0 y un solo nodo mide 1
    public int altura() {
        return alturaRec(raiz);
    }

    private int alturaRec(NodoArbol<T> n) {
        if (n == null) {
            return 0;
        }
        int izq = alturaRec(n.izq);
        int der = alturaRec(n.der);
        return 1 + Math.max(izq, der);
    }

    public int cantidadNodos() {
        return cantidadNodosRec(raiz);
    }

    private int cantidadNodosRec(NodoArbol<T> n) {
        if (n == null) {
            return 0;
        }
        return 1 + cantidadNodosRec(n.izq) + cantidadNodosRec(n.der);
    }

    public int cantidadHojas() {
        return cantidadHojasRec(raiz);
    }

    private int cantidadHojasRec(NodoArbol<T> n) {
        if (n == null) {
            return 0;
        }
        if (n.esHoja()) {
            return 1;
        }
        return cantidadHojasRec(n.izq) + cantidadHojasRec(n.der);
    }

    // Busqueda en todo el arbol usando equals (un ABB la redefine para buscar mas rapido)
    public boolean contiene(T dato) {
        return contieneRec(raiz, dato);
    }

    private boolean contieneRec(NodoArbol<T> n, T dato) {
        if (n == null) {
            return false;
        }
        if (n.dato.equals(dato)) {
            return true;
        }
        return contieneRec(n.izq, dato) || contieneRec(n.der, dato);
    }

    // ------------------------- LOS CUATRO RECORRIDOS -------------------------

    public Lista<T> preorden() {
        Lista<T> resultado = new Lista<T>();
        preordenRec(raiz, resultado);
        return resultado;
    }

    private void preordenRec(NodoArbol<T> n, Lista<T> salida) {
        if (n == null) {
            return;
        }
        salida.agregar(n.dato);
        preordenRec(n.izq, salida);
        preordenRec(n.der, salida);
    }

    public Lista<T> inorden() {
        Lista<T> resultado = new Lista<T>();
        inordenRec(raiz, resultado);
        return resultado;
    }

    private void inordenRec(NodoArbol<T> n, Lista<T> salida) {
        if (n == null) {
            return;
        }
        inordenRec(n.izq, salida);
        salida.agregar(n.dato);
        inordenRec(n.der, salida);
    }

    public Lista<T> postorden() {
        Lista<T> resultado = new Lista<T>();
        postordenRec(raiz, resultado);
        return resultado;
    }

    private void postordenRec(NodoArbol<T> n, Lista<T> salida) {
        if (n == null) {
            return;
        }
        postordenRec(n.izq, salida);
        postordenRec(n.der, salida);
        salida.agregar(n.dato);
    }

    // Por niveles (BFS sobre el arbol): no es recursivo, usa una Cola
    public Lista<T> porNiveles() {
        Lista<T> resultado = new Lista<T>();
        if (raiz == null) {
            return resultado;
        }

        Cola<NodoArbol<T>> pendientes = new Cola<NodoArbol<T>>();
        pendientes.encolar(raiz);

        while (!pendientes.estaVacia()) {
            NodoArbol<T> actual = pendientes.desencolar();
            resultado.agregar(actual.dato);

            if (actual.izq != null) {
                pendientes.encolar(actual.izq);
            }
            if (actual.der != null) {
                pendientes.encolar(actual.der);
            }
        }
        return resultado;
    }
}
