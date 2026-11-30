package estructuras;

import java.util.Random;

/**
 * LISTA ENLAZADA propia (con referencia al primero y al ultimo nodo).
 *
 * Funcion en el juego: guarda los equipos, los vertices y aristas del grafo
 * de la cancha, la lista de adyacencia, los rivales moviles y los resultados
 * de los recorridos de los arboles.
 *
 * COMPLEJIDAD (n = cantidad de elementos):
 *   agregar / agregarAlInicio / ver / quitar ...... O(1)
 *   obtener / establecer / eliminar(indice) ....... O(n)
 *   contiene / indiceDe / copia / mezclar ......... O(n)
 */
public class Lista<T> extends EstructuraLineal<T> {

    private NodoLineal<T> primero = null;
    private NodoLineal<T> ultimo = null;

    // Agrega al final - O(1) gracias a la referencia 'ultimo'
    public void agregar(T dato) {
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

    // Agrega adelante de todo - O(1)
    public void agregarAlInicio(T dato) {
        exigirNoNulo(dato);
        NodoLineal<T> nuevo = new NodoLineal<T>(dato);

        nuevo.siguiente = primero;
        primero = nuevo;
        if (ultimo == null) {
            ultimo = nuevo;
        }
        registrarAlta();
    }

    // Devuelve el elemento de la posicion indice (0 = primero) - O(n)
    public T obtener(int indice) {
        validarIndice(indice);
        return nodoEn(indice).dato;
    }

    // Reemplaza el elemento de la posicion indice - O(n)
    public void establecer(int indice, T dato) {
        exigirNoNulo(dato);
        validarIndice(indice);
        nodoEn(indice).dato = dato;
    }

    // Saca el elemento de la posicion indice y lo devuelve - O(n)
    public T eliminar(int indice) {
        validarIndice(indice);

        T sacado;
        if (indice == 0) {
            sacado = primero.dato;
            primero = primero.siguiente;
            if (primero == null) {
                ultimo = null;
            }
        } else {
            NodoLineal<T> anterior = nodoEn(indice - 1);
            NodoLineal<T> aSacar = anterior.siguiente;
            sacado = aSacar.dato;
            anterior.siguiente = aSacar.siguiente;
            if (aSacar == ultimo) {
                ultimo = anterior;
            }
        }
        registrarBaja();
        return sacado;
    }

    // Devuelve la posicion del primer elemento igual (equals) o -1 si no esta - O(n)
    public int indiceDe(T dato) {
        NodoLineal<T> actual = primero;
        int posicion = 0;

        while (actual != null) {
            if (actual.dato.equals(dato)) {
                return posicion;
            }
            actual = actual.siguiente;
            posicion = posicion + 1;
        }
        return -1;
    }

    public boolean contiene(T dato) {
        return indiceDe(dato) >= 0;
    }

    // Copia independiente (los elementos son los mismos objetos) - O(n)
    public Lista<T> copia() {
        Lista<T> nueva = new Lista<T>();
        NodoLineal<T> actual = primero;

        while (actual != null) {
            nueva.agregar(actual.dato);
            actual = actual.siguiente;
        }
        return nueva;
    }

    // Mezcla al azar (Fisher-Yates sobre un arreglo auxiliar) - O(n). La usa el sorteo del torneo.
    public void mezclar(Random azar) {
        if (azar == null) {
            throw new IllegalArgumentException("Hace falta un Random para mezclar");
        }

        Object[] auxiliar = new Object[tamanio()];
        NodoLineal<T> actual = primero;
        for (int i = 0; i < auxiliar.length; i++) {
            auxiliar[i] = actual.dato;
            actual = actual.siguiente;
        }

        for (int i = auxiliar.length - 1; i > 0; i--) {
            int j = azar.nextInt(i + 1);
            Object temporal = auxiliar[i];
            auxiliar[i] = auxiliar[j];
            auxiliar[j] = temporal;
        }

        actual = primero;
        for (int i = 0; i < auxiliar.length; i++) {
            @SuppressWarnings("unchecked")
            T dato = (T) auxiliar[i];
            actual.dato = dato;
            actual = actual.siguiente;
        }
    }

    // ---- Coleccion: la Lista saca siempre el primero ----

    public T quitar() {
        exigirNoVacia("quitar");
        return eliminar(0);
    }

    public T ver() {
        exigirNoVacia("ver");
        return primero.dato;
    }

    public void vaciar() {
        primero = null;
        ultimo = null;
        reiniciarTamanio();
    }

    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        NodoLineal<T> actual = primero;

        while (actual != null) {
            sb.append(actual.dato);
            if (actual.siguiente != null) {
                sb.append(", ");
            }
            actual = actual.siguiente;
        }
        return sb.append("]").toString();
    }

    // ---- auxiliares privados ----

    private void validarIndice(int indice) {
        if (indice < 0 || indice >= tamanio()) {
            throw new IndexOutOfBoundsException("Indice " + indice + " fuera de rango (tamanio " + tamanio() + ")");
        }
    }

    private NodoLineal<T> nodoEn(int indice) {
        NodoLineal<T> actual = primero;
        for (int i = 0; i < indice; i++) {
            actual = actual.siguiente;
        }
        return actual;
    }
}
