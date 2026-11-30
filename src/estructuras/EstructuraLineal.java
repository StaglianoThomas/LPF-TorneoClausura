package estructuras;

/**
 * Clase ABSTRACTA base de Lista, Pila y Cola.
 *
 * Centraliza lo que las tres comparten: el contador de elementos (privado, asi
 * ninguna subclase puede dejarlo inconsistente) y las validaciones comunes.
 * Lo que cambia entre ellas (agregar, quitar, ver, vaciar) queda abstracto.
 */
public abstract class EstructuraLineal<T> implements Coleccion<T> {

    private int tamanio = 0;

    public final int tamanio() {
        return tamanio;
    }

    public final boolean estaVacia() {
        return tamanio == 0;
    }

    // Las subclases avisan cuando agregan o sacan un nodo
    protected final void registrarAlta() {
        tamanio = tamanio + 1;
    }

    protected final void registrarBaja() {
        tamanio = tamanio - 1;
    }

    protected final void reiniciarTamanio() {
        tamanio = 0;
    }

    // VALIDACIONES: se hacen en un solo lugar y fallan con un mensaje claro
    protected final void exigirNoVacia(String operacion) {
        if (tamanio == 0) {
            throw new IllegalStateException("No se puede " + operacion + ": la estructura esta vacia");
        }
    }

    protected final void exigirNoNulo(T dato) {
        if (dato == null) {
            throw new IllegalArgumentException("La estructura no admite elementos nulos");
        }
    }
}
