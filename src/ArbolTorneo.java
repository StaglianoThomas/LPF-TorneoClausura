import estructuras.ABB;
import estructuras.Lista;

import java.util.Random;

class ArbolTorneo {
    NodoTorneo raiz;
    Random rnd = new Random();

    // ABB con los equipos que todavia NO fueron eliminados (se elimina al perdedor de cada partido)
    private ABB<Equipo> enCarrera = new ABB<Equipo>();

    ArbolTorneo(Lista<Equipo> equipos) {
        // Sorteo de los cruces
        Lista<Equipo> sorteo = equipos.copia();
        sorteo.mezclar(rnd);

        // Primero creo una hoja por cada equipo
        Lista<NodoTorneo> actual = new Lista<NodoTorneo>();
        for (int i = 0; i < sorteo.tamanio(); i++) {
            actual.agregar(new NodoTorneo(sorteo.obtener(i)));
            enCarrera.insertar(sorteo.obtener(i));
        }

        // Despues voy armando las rondas de a pares hasta quedar con un solo nodo
        int nivel = 0;
        while (actual.tamanio() > 1) {
            nivel = nivel + 1;
            Lista<NodoTorneo> siguiente = new Lista<NodoTorneo>();

            for (int i = 0; i < actual.tamanio(); i = i + 2) {
                NodoTorneo partido = new NodoTorneo(actual.obtener(i), actual.obtener(i + 1), nivel);
                siguiente.agregar(partido);
            }

            actual = siguiente;
        }

        raiz = actual.obtener(0);
    }

    // Arma el torneo a partir de un arbol ya existente (lo usa PersistenciaTorneo al cargar una partida)
    ArbolTorneo(NodoTorneo raizCargada) {
        if (raizCargada == null) {
            throw new IllegalArgumentException("El torneo necesita una raiz");
        }
        raiz = raizCargada;
        reconstruirEnCarrera();
    }

    void registrar(NodoTorneo n, Equipo ganador, int golesIzq, int golesDer) {
        n.ganador = ganador;
        n.resultado = golesIzq + "-" + golesDer;

        // El otro equipo del partido queda eliminado: sale del ABB
        Equipo perdedor = perdedorDe(n);
        if (perdedor != null) {
            enCarrera.eliminar(perdedor);
        }
    }

    // Perdedor de un partido ya jugado (el equipo de los hijos que no es el ganador)
    private Equipo perdedorDe(NodoTorneo n) {
        if (n.esHoja() || n.ganador == null) {
            return null;
        }
        if (n.izq.ganador == null || n.der.ganador == null) {
            return null;
        }
        if (n.izq.ganador.equals(n.ganador)) {
            return n.der.ganador;
        }
        return n.izq.ganador;
    }

    // Equipos que siguen en el torneo, ordenados alfabeticamente (recorrido inorden del ABB)
    Lista<Equipo> equiposEnCarrera() {
        return enCarrera.inorden();
    }

    // Vuelve a armar el ABB mirando el arbol: las hojas entran y el perdedor de cada partido jugado sale
    private void reconstruirEnCarrera() {
        enCarrera = new ABB<Equipo>();
        reconstruirRec(raiz);
    }

    private void reconstruirRec(NodoTorneo n) {
        if (n == null) {
            return;
        }
        if (n.esHoja()) {
            if (n.ganador != null) {
                enCarrera.insertar(n.ganador);
            }
            return;
        }

        reconstruirRec(n.izq);
        reconstruirRec(n.der);

        Equipo perdedor = perdedorDe(n);
        if (perdedor != null) {
            enCarrera.eliminar(perdedor);
        }
    }

    void resolverOtrosPartidos(Equipo usuario) {
        resolverRec(raiz, usuario);
    }

    private void resolverRec(NodoTorneo n, Equipo usuario) {
        if (n == null) {
            return;
        }
        if (n.esHoja()) {
            return;
        }

        resolverRec(n.izq, usuario);
        resolverRec(n.der, usuario);

        if (!n.estaListo()) {
            return;
        }

        // Si juega el usuario, no lo simulo
        if (usuario != null) {
            if (n.participa(usuario)) {
                return;
            }
        }

        Equipo a = n.izq.ganador;
        Equipo b = n.der.ganador;

        int ga = 0;
        int gb = 0;

        // Repito hasta que no haya empate
        while (ga == gb) {
            ga = rnd.nextInt(3);
            gb = rnd.nextInt(3);
        }

        if (ga > gb) {
            registrar(n, a, ga, gb);
        } else {
            registrar(n, b, ga, gb);
        }
    }

    NodoTorneo partidoDeUsuario(Equipo usuario) {
        return buscarUsuario(raiz, usuario);
    }

    private NodoTorneo buscarUsuario(NodoTorneo n, Equipo usuario) {
        if (n == null) {
            return null;
        }
        if (n.esHoja()) {
            return null;
        }

        NodoTorneo r = buscarUsuario(n.izq, usuario);
        if (r != null) {
            return r;
        }

        r = buscarUsuario(n.der, usuario);
        if (r != null) {
            return r;
        }

        if (n.estaListo()) {
            if (n.participa(usuario)) {
                return n;
            }
        }

        return null;
    }
}
