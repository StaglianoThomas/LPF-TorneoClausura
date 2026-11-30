package estructuras;

// Nodo simple enlazado: lo usan Lista, Pila y Cola. Es interno del paquete.
class NodoLineal<T> {
    T dato;
    NodoLineal<T> siguiente;

    NodoLineal(T dato) {
        this.dato = dato;
        this.siguiente = null;
    }
}
