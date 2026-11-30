package estructuras;

/**
 * ARBOL BINARIO DE BUSQUEDA (ABB) generico: para todo nodo, lo que hay a su izquierda es
 * MENOR y lo que hay a su derecha es MAYOR (por compareTo). No admite repetidos.
 *
 * Funcion en el juego: ArbolTorneo lo usa para llevar los equipos que SIGUEN EN CARRERA.
 * Cuando un equipo pierde un partido se lo ELIMINA del ABB, y el inorden devuelve los
 * que quedan ordenados alfabeticamente para mostrarlos en el cuadro.
 * PersistenciaTorneo lo usa para detectar equipos repetidos en un archivo danado.
 *
 * COMPLEJIDAD (h = altura; con datos al azar h ~ log n, en el peor caso h = n):
 *   insertar, contiene, eliminar, minimo, maximo ... O(h)
 */
public class ABB<T extends Comparable<T>> extends ArbolBinario<T> {

    // Devuelve false si el dato ya estaba (no se permiten repetidos)
    public boolean insertar(T dato) {
        if (dato == null) {
            throw new IllegalArgumentException("El ABB no admite datos nulos");
        }
        if (contiene(dato)) {
            return false;
        }
        raiz = insertarRec(raiz, dato);
        return true;
    }

    private NodoArbol<T> insertarRec(NodoArbol<T> n, T dato) {
        if (n == null) {
            return new NodoArbol<T>(dato);
        }
        if (dato.compareTo(n.dato) < 0) {
            n.izq = insertarRec(n.izq, dato);
        } else {
            n.der = insertarRec(n.der, dato);
        }
        return n;
    }

    // En un ABB se descarta una mitad en cada paso (por eso redefine la busqueda general)
    public boolean contiene(T dato) {
        if (dato == null) {
            return false;
        }
        NodoArbol<T> actual = raiz;

        while (actual != null) {
            int cmp = dato.compareTo(actual.dato);
            if (cmp == 0) {
                return true;
            }
            if (cmp < 0) {
                actual = actual.izq;
            } else {
                actual = actual.der;
            }
        }
        return false;
    }

    // Devuelve true si lo elimino, false si no estaba
    public boolean eliminar(T dato) {
        if (!contiene(dato)) {
            return false;
        }
        raiz = eliminarRec(raiz, dato);
        return true;
    }

    // Devuelve la nueva raiz del subarbol. Hay tres casos al encontrar el nodo:
    //   1) es hoja             -> se borra
    //   2) tiene un solo hijo  -> el hijo ocupa su lugar
    //   3) tiene dos hijos     -> se copia el SUCESOR INORDEN (el menor de la derecha) y se borra ese nodo
    private NodoArbol<T> eliminarRec(NodoArbol<T> n, T dato) {
        if (n == null) {
            return null;
        }

        int cmp = dato.compareTo(n.dato);

        if (cmp < 0) {
            n.izq = eliminarRec(n.izq, dato);
        } else if (cmp > 0) {
            n.der = eliminarRec(n.der, dato);
        } else {
            if (n.izq == null) {
                return n.der;
            }
            if (n.der == null) {
                return n.izq;
            }

            NodoArbol<T> sucesor = nodoMinimo(n.der);
            n.dato = sucesor.dato;
            n.der = eliminarRec(n.der, sucesor.dato);
        }
        return n;
    }

    public T minimo() {
        if (raiz == null) {
            throw new IllegalStateException("El ABB esta vacio");
        }
        return nodoMinimo(raiz).dato;
    }

    public T maximo() {
        if (raiz == null) {
            throw new IllegalStateException("El ABB esta vacio");
        }
        NodoArbol<T> actual = raiz;
        while (actual.der != null) {
            actual = actual.der;
        }
        return actual.dato;
    }

    private NodoArbol<T> nodoMinimo(NodoArbol<T> n) {
        NodoArbol<T> actual = n;
        while (actual.izq != null) {
            actual = actual.izq;
        }
        return actual;
    }

    // Insertar por niveles romperia la propiedad de orden: en un ABB esta prohibido
    public void insertarPorNiveles(T dato) {
        throw new UnsupportedOperationException("Un ABB se llena con insertar(), no por niveles");
    }
}
