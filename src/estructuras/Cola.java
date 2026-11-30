package estructuras;

/**
 * COLA (FIFO) con nodos enlazados: el primero en entrar es el primero en salir.
 *
 * Funcion en el juego:
 *  - BFS del grafo de la cancha (Grafo.caminoMinimo): explora los jugadores por "niveles"
 *    de pases, y eso solo funciona si se atiende primero al que entro primero.
 *  - Recorrido por niveles de los arboles (ArbolBinario.porNiveles).
 *
 * COMPLEJIDAD: encolar, desencolar, frente ... O(1) | aLista ... O(n)
 */
public class Cola<T> extends EstructuraLineal<T> {

    private NodoLineal<T> primero = null;
    private NodoLineal<T> ultimo = null;

    // Agrega al final de la cola - O(1)
    public void encolar(T dato) {
        exigirNoNulo(dato);
        NodoLineal<T> nuevo = new NodoLineal<T>(dato);

        if (primero == null) {
            primero = nuevo;
        } else {
            ultimo.siguiente = nuevo;
        }
        ultimo = nuevo;
        registrarAlta();
    }

    // Saca el que esta al frente - O(1)
    public T desencolar() {
        exigirNoVacia("desencolar");
        T dato = primero.dato;
        primero = primero.siguiente;
        if (primero == null) {
            ultimo = null;
        }
        registrarBaja();
        return dato;
    }

    public T frente() {
        exigirNoVacia("ver el frente");
        return primero.dato;
    }

    // Contenido del frente al final, sin modificar la cola - O(n)
    public Lista<T> aLista() {
        Lista<T> resultado = new Lista<T>();
        NodoLineal<T> actual = primero;

        while (actual != null) {
            resultado.agregar(actual.dato);
            actual = actual.siguiente;
        }
        return resultado;
    }

    // ---- Coleccion ----

    public void agregar(T dato) {
        encolar(dato);
    }

    public T quitar() {
        return desencolar();
    }

    public T ver() {
        return frente();
    }

    public void vaciar() {
        primero = null;
        ultimo = null;
        reiniciarTamanio();
    }

    public String toString() {
        return aLista().toString();
    }
}
