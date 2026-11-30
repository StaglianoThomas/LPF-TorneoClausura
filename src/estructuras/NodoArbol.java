package estructuras;

// Nodo de un arbol binario generico: guarda un dato de tipo T y dos hijos. Es interno del paquete.
class NodoArbol<T> {
    T dato;
    NodoArbol<T> izq;
    NodoArbol<T> der;

    NodoArbol(T dato) {
        this.dato = dato;
        this.izq = null;
        this.der = null;
    }

    boolean esHoja() {
        return izq == null && der == null;
    }
}
