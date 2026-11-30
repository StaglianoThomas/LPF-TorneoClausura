import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Path2D;
import estructuras.Lista;

// ============================== 1) DATOS ===================================

// Comparable: los equipos se ordenan por nombre (lo necesita el ABB de equipos en carrera)
class Equipo implements Comparable<Equipo> {
    String nombre;
    Color c1;
    Color c2;
    Estilo estilo;

    Equipo(String nombre, Color c1, Color c2, Estilo estilo) {
        this.nombre = nombre;
        this.c1 = c1;
        this.c2 = c2;
        this.estilo = estilo;
    }

    // Dos equipos son iguales si tienen el mismo nombre
    public boolean equals(Object o) {
        if (o == null) {
            return false;
        }
        if (!(o instanceof Equipo)) {
            return false;
        }
        Equipo otro = (Equipo) o;
        return this.nombre.equals(otro.nombre);
    }

    public int hashCode() {
        return nombre.hashCode();
    }

    // Orden alfabetico por nombre (consistente con equals: mismo nombre -> 0)
    public int compareTo(Equipo otro) {
        return this.nombre.compareTo(otro.nombre);
    }

    public String toString() {
        return nombre;
    }

    static Lista<Equipo> todos() {
        Lista<Equipo> lista = new Lista<Equipo>();

        lista.agregar(new Equipo("River Plate", Color.WHITE, Color.RED, Estilo.BANDA_DIAGONAL));
        lista.agregar(new Equipo("Boca Juniors", Color.BLUE, Color.YELLOW, Estilo.BANDA_HORIZONTAL));
        lista.agregar(new Equipo("Independiente", Color.RED, Color.WHITE, Estilo.LISO));
        lista.agregar(new Equipo("Racing Club", new Color(73, 250, 250, 255), Color.WHITE, Estilo.RAYAS));
        lista.agregar(new Equipo("Estudiantes de La Plata", Color.RED, Color.WHITE, Estilo.RAYAS));
        lista.agregar(new Equipo("Rosario Central", Color.BLUE, Color.YELLOW, Estilo.RAYAS));
        lista.agregar(new Equipo("San Lorenzo", Color.RED, Color.BLUE, Estilo.RAYAS));
        lista.agregar(new Equipo("Vélez Sarsfield", Color.WHITE, Color.BLUE, Estilo.V));

        return lista;
    }
}