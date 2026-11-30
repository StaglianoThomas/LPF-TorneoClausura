package estructuras;

/**
 * Contrato comun de las estructuras lineales propias (Lista, Pila y Cola).
 *
 * Lo importante es el POLIMORFISMO: las tres responden a los mismos mensajes,
 * pero cada una decide en que orden devuelve los elementos.
 *
 *   agregar(1), agregar(2), agregar(3) y despues quitar() tres veces devuelve:
 *     Lista -> 1, 2, 3   (saca siempre el primero)
 *     Cola  -> 1, 2, 3   (FIFO: el primero que entro es el primero que sale)
 *     Pila  -> 3, 2, 1   (LIFO: el ultimo que entro es el primero que sale)
 */
public interface Coleccion<T> {

    /** Agrega un elemento (al final en Lista y Cola, en la cima en Pila). */
    void agregar(T dato);

    /** Saca y devuelve el elemento que le toca a la estructura. Falla si esta vacia. */
    T quitar();

    /** Devuelve (sin sacar) el elemento que saldria con quitar(). Falla si esta vacia. */
    T ver();

    int tamanio();

    boolean estaVacia();

    void vaciar();
}
