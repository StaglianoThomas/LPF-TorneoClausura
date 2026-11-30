package estructuras;

/**
 * PILA (LIFO) con nodos enlazados: el ultimo en entrar es el primero en salir.
 *
 * Funcion en el juego:
 *  - DFS del grafo de la cancha (Grafo.dfs): la pila guarda los jugadores pendientes de visitar.
 *  - Reconstruccion del camino de pases (Grafo.caminoMinimo): se apila el recorrido desde el
 *    arco hacia atras y al desapilar sale en el orden correcto (del que tiene la pelota al arco).
 *  - Jugada actual (LogicaPartido): guarda los jugadores que tocaron la pelota en esta posesion.
 *
 * COMPLEJIDAD: apilar, desapilar, tope ... O(1) | aLista ... O(n)
 */
public class Pila<T> extends EstructuraLineal<T> {

    private NodoLineal<T> cima = null;

    public void apilar(T dato) {
        exigirNoNulo(dato);
        NodoLineal<T> nuevo = new NodoLineal<T>(dato);
        nuevo.siguiente = cima;
        cima = nuevo;
        registrarAlta();
    }

    public T desapilar() {
        exigirNoVacia("desapilar");
        T dato = cima.dato;
        cima = cima.siguiente;
        registrarBaja();
        return dato;
    }

    public T tope() {
        exigirNoVacia("ver el tope");
        return cima.dato;
    }

    // Devuelve el contenido de la base hacia la cima (orden cronologico), sin modificar la pila - O(n)
    public Lista<T> aLista() {
        Lista<T> resultado = new Lista<T>();
        NodoLineal<T> actual = cima;

        while (actual != null) {
            resultado.agregarAlInicio(actual.dato);
            actual = actual.siguiente;
        }
        return resultado;
    }

    // ---- Coleccion ----

    public void agregar(T dato) {
        apilar(dato);
    }

    public T quitar() {
        return desapilar();
    }

    public T ver() {
        return tope();
    }

    public void vaciar() {
        cima = null;
        reiniciarTamanio();
    }

    public String toString() {
        return aLista().toString();
    }
}
