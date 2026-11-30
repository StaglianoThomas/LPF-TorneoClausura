// ======================== LOGICA: REGLAS DEL PARTIDO =======================

import estructuras.Lista;
import estructuras.Pila;

import java.util.Random;

class LogicaPartido {

    // ARCO=11 (ultimo vertice) | META=2 goles | Gol al patear: 60% a 95% | Gol en contra al quitar: 20%
    static final int ARCO = 11;
    static final int META = 2;
    static final double PROB_GOL_RIVAL_AL_QUITAR = 0.20;
    static final double PROB_GOL_MIN = 0.60;
    static final double PROB_GOL_MAX = 0.95;

    static final int TIPO_DEFENSOR = 0;
    static final int TIPO_MEDIO = 1;
    static final int TIPO_DELANTERO = 2;
    static final int TIPO_ARQUERO = 3;

    // Zona donde se mueve el arquero rival (delante de su arco)
    static final double ARQUERO_X = 0.895;
    static final double ARQUERO_MIN_Y = 0.38;
    static final double ARQUERO_MAX_Y = 0.62;
    static final double ARQUERO_VEL_MAX = 0.0065;

    // Clase interna: rival que se mueve por la cancha (NO forma parte del grafo)
    static class RivalMovil {
        int tipo;
        String etiqueta;
        double x;
        double y;
        double vx;
        double vy;

        // Limites de movimiento de cada rival
        double minX = 0.18;
        double maxX = 0.89;
        double minY = 0.10;
        double maxY = 0.90;

        RivalMovil(int tipo, String etiqueta, double x, double y, double vx, double vy) {
            this.tipo = tipo;
            this.etiqueta = etiqueta;
            this.x = x;
            this.y = y;
            this.vx = vx;
            this.vy = vy;
        }
    }

    Grafo cancha = crearCancha();
    Equipo mio;
    Equipo rival;
    Random rnd = new Random();
    Lista<RivalMovil> rivales = new Lista<RivalMovil>();

    // PILA: jugadores que tocaron la pelota en la posesion actual (base = arquero, tope = quien la tiene)
    private Pila<Integer> jugada = new Pila<Integer>();

    // El arquero rival va aparte: no intercepta pases, ataja remates
    RivalMovil arqueroRival;

    int golesMio = 0;
    int golesRival = 0;
    int balon = 0;
    boolean terminado = false;

    String mensaje = "¡Arranca! Elegí a qué compañero pasar y esquivá a los rivales.";

    LogicaPartido(Equipo mio, Equipo rival) {
        this.mio = mio;
        this.rival = rival;

        // Si algun jugador quedara aislado (sin camino hasta el) el juego no se podria ganar
        if (!cancha.esConexo()) {
            throw new IllegalStateException("La cancha no es un grafo conexo");
        }

        crearRivales();

        reiniciarDesdeArquero(mensaje);
    }

    private void crearRivales() {
        // 4 defensores: cada uno en su carril
        for (int i = 0; i < 4; i++) {
            double y = 0.20 + i * 0.20;
            double velocidad = 0.005 + i * 0.001;

            if (i % 2 == 1) {
                velocidad = -velocidad;
            }

            RivalMovil defensor = new RivalMovil(TIPO_DEFENSOR, "DEF", 0.72, y, velocidad, 0.0);
            defensor.minX = 0.58;
            defensor.maxX = 0.85;
            rivales.agregar(defensor);
        }

        // 4 mediocampistas: se mueven por el medio
        double[] carriles = new double[4];
        carriles[0] = 0.15;
        carriles[1] = 0.38;
        carriles[2] = 0.62;
        carriles[3] = 0.85;

        for (int i = 0; i < 4; i++) {
            double velocidad = 0.006 + i * 0.001;

            if (i % 2 == 1) {
                velocidad = -velocidad;
            }

            RivalMovil medio = new RivalMovil(TIPO_MEDIO, "MED", 0.50, carriles[i], velocidad, 0.0);
            medio.minX = 0.32;
            medio.maxX = 0.62;
            rivales.agregar(medio);
        }

        // 2 delanteros: presionan a quien tiene la pelota
        for (int i = 0; i < 2; i++) {
            double angulo = rnd.nextDouble() * Math.PI * 2;
            double velocidad = 0.010;
            double y = 0.35 + i * 0.30;

            rivales.agregar(new RivalMovil(TIPO_DELANTERO, "DEL", 0.35, y,
                    Math.cos(angulo) * velocidad, Math.sin(angulo) * velocidad));
        }

        // Arquero rival: se mueve de palo a palo siguiendo la pelota
        arqueroRival = new RivalMovil(TIPO_ARQUERO, "ARQ", ARQUERO_X, 0.50, 0.0, 0.0);
        arqueroRival.minX = ARQUERO_X;
        arqueroRival.maxX = ARQUERO_X;
        arqueroRival.minY = ARQUERO_MIN_Y;
        arqueroRival.maxY = ARQUERO_MAX_Y;
    }

    // ARQUERO RIVAL: calcula la altura ideal segun donde esta la pelota (si cambias rapido de lado, llega tarde)
    double alturaIdealArquero() {
        Grafo.Vertice vBal = cancha.vertices.obtener(balon);

        double ideal = 0.50 + (vBal.y - 0.50) * 0.45;

        if (ideal < ARQUERO_MIN_Y) {
            ideal = ARQUERO_MIN_Y;
        }
        if (ideal > ARQUERO_MAX_Y) {
            ideal = ARQUERO_MAX_Y;
        }
        return ideal;
    }

    private void moverArquero() {
        double objetivo = alturaIdealArquero();
        double dy = objetivo - arqueroRival.y;

        // Tiene velocidad maxima: si la pelota cambia rapido de lado, llega tarde
        if (dy > ARQUERO_VEL_MAX) {
            dy = ARQUERO_VEL_MAX;
        }
        if (dy < -ARQUERO_VEL_MAX) {
            dy = -ARQUERO_VEL_MAX;
        }

        arqueroRival.vy = dy;
        arqueroRival.y = arqueroRival.y + dy;

        if (arqueroRival.y < arqueroRival.minY) {
            arqueroRival.y = arqueroRival.minY;
        }
        if (arqueroRival.y > arqueroRival.maxY) {
            arqueroRival.y = arqueroRival.maxY;
        }
    }

    // ARMA EL GRAFO - O(V^2): agrega 11 jugadores (0..10) + ARCO (11) = 12 vertices
    static Grafo crearCancha() {
        Grafo g = new Grafo();

        g.agregarVertice(1, "PO", 0.07, 0.50);
        g.agregarVertice(3, "LI", 0.23, 0.15);
        g.agregarVertice(6, "DFC", 0.23, 0.38);
        g.agregarVertice(2, "DFC", 0.23, 0.62);
        g.agregarVertice(4, "LD", 0.23, 0.85);
        g.agregarVertice(7, "MDI", 0.49, 0.20);
        g.agregarVertice(5, "MC", 0.49, 0.50);
        g.agregarVertice(8, "MDD", 0.49, 0.80);
        g.agregarVertice(11, "EI", 0.74, 0.15);
        g.agregarVertice(9, "DC", 0.76, 0.50);
        g.agregarVertice(10, "ED", 0.74, 0.85);
        g.agregarVertice(0, "ARCO", 0.94, 0.50);

        // 26 ARISTAS: conecta pares con distancia <= 0.42
        for (int i = 0; i < g.vertices.tamanio(); i++) {
            for (int j = i + 1; j < g.vertices.tamanio(); j++) {
                Grafo.Vertice a = g.vertices.obtener(i);
                Grafo.Vertice b = g.vertices.obtener(j);

                double difX = a.x - b.x;
                double difY = a.y - b.y;
                double distancia = Math.sqrt(difX * difX + difY * difY);

                if (distancia <= 0.42) {
                    if (!(i == 0 && j == ARCO)) {
                        g.agregarArista(i, j);
                    }
                }
            }
        }

        return g;
    }

    void pasoAnimacionRivales() {
        if (terminado) {
            return;
        }

        Grafo.Vertice vBal = cancha.vertices.obtener(balon);

        moverArquero();

        for (int i = 0; i < rivales.tamanio(); i++) {
            RivalMovil rm = rivales.obtener(i);

            // Solo los delanteros persiguen la pelota
            if (rm.tipo == TIPO_DELANTERO) {
                double dx = vBal.x - rm.x;
                double dy = vBal.y - rm.y;
                double dist = Math.sqrt(dx * dx + dy * dy);
                if (dist < 0.06) {
                    dist = 0.06;
                }

                double empuje = 0.0010;

                rm.vx = rm.vx + (dx / dist) * empuje + (rnd.nextDouble() - 0.5) * 0.003;
                rm.vy = rm.vy + (dy / dist) * empuje + (rnd.nextDouble() - 0.5) * 0.003;

                // Limito la velocidad maxima
                double maxVel = 0.015;
                double velActual = Math.sqrt(rm.vx * rm.vx + rm.vy * rm.vy);

                if (velActual > maxVel) {
                    rm.vx = (rm.vx / velActual) * maxVel;
                    rm.vy = (rm.vy / velActual) * maxVel;
                }
            }

            rm.x = rm.x + rm.vx;
            rm.y = rm.y + rm.vy;

            // Rebote en los limites propios de cada rival
            if (rm.x < rm.minX) {
                rm.x = rm.minX;
                rm.vx = Math.abs(rm.vx);
            }

            if (rm.x > rm.maxX) {
                rm.x = rm.maxX;
                rm.vx = -Math.abs(rm.vx);
            }
            if (rm.y < rm.minY) {
                rm.y = rm.minY;
                rm.vy = Math.abs(rm.vy);
            }
            if (rm.y > rm.maxY) {
                rm.y = rm.maxY;
                rm.vy = -Math.abs(rm.vy);
            }
        }
    }

    void reiniciarDesdeArquero(String nuevoMensaje) {
        balon = 0;
        mensaje = nuevoMensaje;

        // Nueva posesion: la jugada vuelve a empezar desde el arquero
        jugada.vaciar();
        jugada.apilar(balon);
    }

    // Jugada actual en orden cronologico, por ejemplo "PO > DFC > MC". Lee la PILA sin vaciarla (aLista)
    String descripcionJugada() {
        Lista<Integer> recorrido = jugada.aLista();
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < recorrido.tamanio(); i++) {
            if (i > 0) {
                sb.append(" > ");
            }
            sb.append(cancha.vertices.obtener(recorrido.obtener(i)).nombre);
        }
        return sb.toString();
    }

    // INTERCEPCION (rivales NO estan en el grafo): corta si esta a < 0.042 de la linea o < 0.050 del receptor
    private boolean hayInterceptor(int origenId, int destinoId) {
        Grafo.Vertice u = cancha.vertices.obtener(origenId);
        Grafo.Vertice v = cancha.vertices.obtener(destinoId);

        double vx = v.x - u.x;
        double vy = v.y - u.y;
        double largoCuadrado = vx * vx + vy * vy;

        if (largoCuadrado < 0.000001) {
            return false;
        }

        for (int i = 0; i < rivales.tamanio(); i++) {
            RivalMovil rm = rivales.obtener(i);

            // Punto mas cercano del rival sobre la linea del pase
            double t = ((rm.x - u.x) * vx + (rm.y - u.y) * vy) / largoCuadrado;
            if (t < 0.0) {
                t = 0.0;
            }
            if (t > 1.0) {
                t = 1.0;
            }

            double px = u.x + t * vx;
            double py = u.y + t * vy;

            double d1x = rm.x - px;
            double d1y = rm.y - py;
            double distLinea = Math.sqrt(d1x * d1x + d1y * d1y);

            double d2x = rm.x - v.x;
            double d2y = rm.y - v.y;
            double distDestino = Math.sqrt(d2x * d2x + d2y * d2y);

            if (distLinea < 0.042) {
                return true;
            }
            if (distDestino < 0.050) {
                return true;
            }
        }

        return false;
    }

    // 4 CHEQUEOS EN ORDEN: 1) mismo jugador -> 2) sonAdyacentes -> 3) hayInterceptor -> 4) tirarAlArco o mover balon
    void intentarPase(int destino) {
        if (terminado) {
            return;
        }

        if (destino == balon) {
            mensaje = "Ya tiene la pelota ese jugador. Elegí otro pase.";
            return;
        }

        if (!cancha.sonAdyacentes(balon, destino)) {
            mensaje = "Pase demasiado largo o sin línea directa desde ahí.";
            return;
        }

        if (hayInterceptor(balon, destino)) {
            teLaSaco("¡Un rival te sacó la pelota en el pase!");
            return;
        }

        if (destino == ARCO) {
            // Calculo el remate antes de mover la pelota, asi el arquero
            // se compara contra la posicion del que patea
            tirarAlArco();
            return;
        }

        balon = destino;
        jugada.apilar(destino);

        mensaje = "Pase a " + cancha.vertices.obtener(destino).nombre + ". ¡Seguí avanzando!";
    }

    // PROBABILIDAD DINAMICA (60% a 95%): cuanto mas descolocado esta el arquero rival, mayor chance de gol
    double probabilidadGol() {
        double desfase = Math.abs(arqueroRival.y - alturaIdealArquero());

        double factor = desfase / 0.10;
        if (factor > 1.0) {
            factor = 1.0;
        }

        return PROB_GOL_MIN + (PROB_GOL_MAX - PROB_GOL_MIN) * factor;
    }

    private void tirarAlArco() {
        if (rnd.nextDouble() < probabilidadGol()) {
            golesMio = golesMio + 1;

            if (golesMio >= META) {
                terminado = true;
                balon = ARCO;
                mensaje = "¡¡GOOOL de " + mio.nombre + "!! ¡Ganaste el partido!";
            } else {
                reiniciarDesdeArquero("¡¡GOOOL de " + mio.nombre + "!! Volvés a empezar desde el arquero.");
            }
        } else {
            teLaSaco("¡El arquero rival tapó el remate!");
        }
    }

    private void teLaSaco(String motivo) {
        if (rnd.nextDouble() < PROB_GOL_RIVAL_AL_QUITAR) {
            golesRival = golesRival + 1;

            if (golesRival >= META) {
                terminado = true;
                mensaje = motivo + " ¡Gol de " + rival.nombre + "!";
            } else {
                reiniciarDesdeArquero(motivo + " ¡GOL de " + rival.nombre + "! Volvés a empezar desde el arquero.");
            }
        } else {
            reiniciarDesdeArquero(motivo + " Volvés a empezar desde el arquero.");
        }
    }
}