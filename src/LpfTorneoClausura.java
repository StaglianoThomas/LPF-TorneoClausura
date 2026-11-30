import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import estructuras.Lista;

// ============================== JUEGO PRINCIPAL ==============================

public class LpfTorneoClausura extends JFrame {

    private CardLayout cartas = new CardLayout();
    private JPanel contenedor = new JPanel(cartas);

    private PanelLlaves llaves = new PanelLlaves();
    // Carga los 8 equipos argentinos del torneo
    private Lista<Equipo> equipos = Equipo.todos();

    private PanelPartido partidoActual;
    private ArbolTorneo arbol;
    private Equipo usuario;

    public LpfTorneoClausura() {
        super("LPF Torneo Clausura");

        // Boton "Iniciar juego": va a la pantalla de elegir equipo
        Runnable accionIniciar = new Runnable() {
            public void run() {
                cartas.show(contenedor, "menu");
            }
        };

        // Boton "Continuar torneo": retoma la partida guardada en disco
        Runnable accionContinuar = new Runnable() {
            public void run() {
                continuarTorneo();
            }
        };

        // Boton "Instrucciones"
        Runnable accionInstrucciones = new Runnable() {
            public void run() {
                mostrarInstrucciones();
            }
        };

        // Boton "Salir"
        Runnable accionSalir = new Runnable() {
            public void run() {
                System.exit(0);
            }
        };

        PanelInicio inicio = new PanelInicio(accionIniciar, accionContinuar, accionInstrucciones, accionSalir);

        // Al elegir equipo en el menu, arranca directo el primer partido (cuartos)
        PanelMenu.AlElegirEquipo alElegir = new PanelMenu.AlElegirEquipo() {
            public void elegido(Equipo e) {
                iniciar(e);
            }
        };

        contenedor.add(inicio, "inicio");
        contenedor.add(new PanelMenu(equipos, alElegir), "menu");
        contenedor.add(llaves, "llaves");

        add(contenedor);

        setSize(1050, 680);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        cartas.show(contenedor, "inicio");
    }

    private void mostrarInstrucciones() {
        String texto = "<html><div style='width:400px; font-family:Arial;'>"
                + "<h2>REGLAS DEL JUEGO</h2>"

                + "<b>1. Elegí tu equipo</b><br>"
                + "Seleccioná uno de los ocho equipos disponibles.<br><br>"

                + "<b>2. Objetivo</b><br>"
                + "Ganale a tus rivales para avanzar en el Torneo Clausura. "
                + "Tenés que superar los cuartos de final, la semifinal y la final.<br><br>"

                + "<b>3. Cómo jugar</b><br>"
                + "Hacé clic sobre tus compañeros para pasarles la pelota. "
                + "Las líneas punteadas indican los pases disponibles.<br><br>"

                + "<b>4. Los rivales</b><br>"
                + "Los jugadores contrarios se mueven e intentan interceptar tus pases. "
                + "Si te quitan la pelota, podés recibir un gol en contra.<br><br>"

                + "<b>5. Cómo hacer goles</b><br>"
                + "Avanzá con pases hasta llegar al arco rival. "
                + "Al seleccionar el arco, tu jugador realizará un remate.<br><br>"

                + "<b>6. Ganar el torneo</b><br>"
                + "Cada partido se gana llegando a dos goles. "
                + "Si perdés, quedás eliminado del torneo.<br><br>";

        JOptionPane.showMessageDialog(this, texto,
                "Instrucciones - LPF Torneo Clausura",
                JOptionPane.INFORMATION_MESSAGE);
    }

    // ARBOL DEL TORNEO: 8 hojas (equipos) y 7 nodos internos (partidos), resuelto en post-orden
    private void iniciar(Equipo elegido) {
        usuario = elegido;

        arbol = new ArbolTorneo(equipos);
        llaves.arbol = arbol;
        llaves.usuario = usuario;

        arbol.resolverOtrosPartidos(usuario);
        PersistenciaTorneo.guardar(usuario, arbol);

        HistorialTorneo.registrarEvento("INICIO TORNEO | Equipo elegido: " + usuario.nombre);

        NodoTorneo primero = arbol.partidoDeUsuario(usuario);

        if (primero != null) {
            jugar(primero, primero.rivalDe(usuario));
        } else {
            mostrarLlaves();
        }
    }

    // LLAVES: si ganas seguis a la siguiente ronda; si perdes simula todo y muestra el campeon
    private void mostrarLlaves() {
        cartas.show(contenedor, "llaves");
        llaves.setEnCarrera(textoEnCarrera());

        final NodoTorneo p = arbol.partidoDeUsuario(usuario);

        if (p != null) {
            // Todavia le queda un partido por jugar
            final Equipo rival = p.rivalDe(usuario);

            llaves.setEstado(
                    p.nombreRonda() + ": " + usuario.nombre + " vs " + rival.nombre,
                    "Jugar partido",
                    new Runnable() {
                        public void run() {
                            jugar(p, rival);
                        }
                    });

        } else if (arbol.raiz.ganador != null && arbol.raiz.ganador.equals(usuario)) {
            // Gano la final
            llaves.setEstado(
                    "¡" + usuario.nombre + " es el CAMPEÓN del Torneo Clausura!",
                    "Nuevo torneo",
                    new Runnable() {
                        public void run() {
                            cartas.show(contenedor, "menu");
                        }
                    });

        } else {
            // Perdio
            llaves.setEstado(
                    "Quedaste eliminado con " + usuario.nombre + ".",
                    "Nuevo torneo",
                    new Runnable() {
                        public void run() {
                            cartas.show(contenedor, "menu");
                        }
                    });
        }

        llaves.repaint();
    }

    private void jugar(final NodoTorneo nodo, final Equipo rival) {

        if (partidoActual != null) {
            partidoActual.detenerTimer();
            contenedor.remove(partidoActual);
        }

        PanelPartido.AlFinalizar alFinalizar = new PanelPartido.AlFinalizar() {
            public void fin(int golesMio, int golesRival) {
                finPartido(nodo, rival, golesMio, golesRival);
            }
        };

        partidoActual = new PanelPartido(usuario, rival, nodo.nombreRonda(), alFinalizar);

        contenedor.add(partidoActual, "partido");

        cartas.show(contenedor, "partido");
    }

    private void finPartido(NodoTorneo nodo, Equipo rival, int golesUsuario, int golesRival) {

        boolean gano = false;
        if (golesUsuario > golesRival) {
            gano = true;
        }

        // Veo de que lado del cuadro estaba el usuario para guardar bien el resultado
        boolean usuarioIzq = nodo.izq.ganador.equals(usuario);

        int golesIzq;
        int golesDer;

        if (usuarioIzq) {
            golesIzq = golesUsuario;
            golesDer = golesRival;
        } else {
            golesIzq = golesRival;
            golesDer = golesUsuario;
        }

        if (gano) {
            arbol.registrar(nodo, usuario, golesIzq, golesDer);
            arbol.resolverOtrosPartidos(usuario);
        } else {
            arbol.registrar(nodo, rival, golesIzq, golesDer);
            arbol.resolverOtrosPartidos(null);
        }

        String estado = gano ? "VICTORIA" : "DERROTA";
        HistorialTorneo.registrarEvento(
                nodo.nombreRonda() + " | " + usuario.nombre + " vs " + rival.nombre
                        + " | Resultado: " + golesUsuario + "-" + golesRival + " | " + estado
        );

        if (gano && arbol.raiz.ganador != null && arbol.raiz.ganador.equals(usuario)) {
            HistorialTorneo.registrarEvento("CAMPEON DEL TORNEO CLAUSURA: " + usuario.nombre);
        } else if (!gano) {
            HistorialTorneo.registrarEvento("ELIMINADO con " + usuario.nombre);
        }

        // Torneo terminado (hay campeon): ya no hay nada que retomar. Si no, guardo el avance
        if (arbol.raiz.ganador != null) {
            PersistenciaTorneo.borrarGuardado();
        } else {
            PersistenciaTorneo.guardar(usuario, arbol);
        }

        mostrarLlaves();
    }

    // Retoma el torneo guardado en disco. Si no hay uno valido avisa y borra el archivo danado
    private void continuarTorneo() {
        PersistenciaTorneo.DatosGuardados datos = PersistenciaTorneo.cargar(equipos);

        if (datos == null) {
            JOptionPane.showMessageDialog(this,
                    "No hay un torneo guardado para continuar (o el archivo guardado estaba danado).",
                    "Continuar torneo",
                    JOptionPane.INFORMATION_MESSAGE);
            PersistenciaTorneo.borrarGuardado();
            return;
        }

        usuario = datos.usuario;
        arbol = datos.arbol;
        llaves.arbol = arbol;
        llaves.usuario = usuario;

        HistorialTorneo.registrarEvento("TORNEO RETOMADO | Equipo: " + usuario.nombre);

        mostrarLlaves();
    }

    // Ej: "En carrera (4): Boca Juniors - River Plate - ..." (recorrido inorden del ABB: orden alfabetico)
    private String textoEnCarrera() {
        Lista<Equipo> vivos = arbol.equiposEnCarrera();
        StringBuilder sb = new StringBuilder("En carrera (" + vivos.tamanio() + "): ");

        for (int i = 0; i < vivos.tamanio(); i++) {
            if (i > 0) {
                sb.append(" - ");
            }
            sb.append(vivos.obtener(i).nombre);
        }
        return sb.toString();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new LpfTorneoClausura().setVisible(true);
            }
        });
    }
}