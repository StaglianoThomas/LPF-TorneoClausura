# LPF Torneo Clausura

Juego de fútbol por turnos hecho en Java con Swing, para la materia Programación II.

Elegís uno de ocho equipos del fútbol argentino y tratás de ganar el torneo: cuartos de final, semifinal y final.

## Cómo se juega

1. Elegí tu equipo en el menú inicial.
2. Se sortean los cruces y se muestra el cuadro del torneo (las llaves).
3. En cada partido, hacé clic en un compañero para pasarle la pelota. Las líneas punteadas muestran los pases posibles.
4. Los rivales se mueven por la cancha e intentan interceptar los pases.
5. Para hacer un gol, llegá hasta el arco con pases y pegale. El arquero rival se mueve de palo a palo siguiendo la pelota: si pateás cuando quedó descolocado (por ejemplo, después de un cambio de frente rápido), tenés más chances de hacer el gol.
6. El partido se gana llegando a 2 goles. Si perdés, quedás eliminado.

Si un rival te saca la pelota, volvés a empezar desde el arquero y hay una probabilidad de que te hagan un gol en la contra.

## Estructuras de datos usadas

Todas las estructuras son propias (paquete `estructuras`): el proyecto no usa ninguna colección de `java.util` (solo `Random`).

| Estructura | Clase | Para qué se usa en el juego | Complejidad |
|---|---|---|---|
| **Lista** enlazada | `Lista` | Equipos, vértices y aristas de la cancha, lista de adyacencia, rivales y resultados de los recorridos | agregar O(1), obtener O(n) |
| **Pila** (LIFO) | `Pila` | DFS del grafo, reconstrucción del camino de pases y "Jugada actual" del partido | apilar/desapilar O(1) |
| **Cola** (FIFO) | `Cola` | BFS del grafo (camino con menos pases) y recorrido por niveles de los árboles | encolar/desencolar O(1) |
| **Árbol binario genérico** | `ArbolBinario<T>` | Base de los árboles: `preorden`, `inorden`, `postorden` y `porNiveles` devuelven una `Lista` | recorridos O(n) |
| **ABB** con eliminación | `ABB<T>` | Equipos que siguen en carrera: al perder un partido el equipo se elimina del ABB | insertar/buscar/eliminar O(h) |
| **Árbol del torneo** | `ArbolTorneo`, `NodoTorneo` | Cuadro: las hojas son los equipos y cada nodo interno es un partido. Se resuelve en post-orden | O(n) |
| **Grafo** | `Grafo` | Cada jugador es un vértice y cada pase posible una arista (lista de adyacencia) | O(V+E) |

Algoritmos del grafo (`Grafo`): **BFS** con Cola (`caminoMinimo`, `minimoPases`), **DFS** iterativo con Pila (`dfs`) y `esConexo` (la cancha se valida al armar cada partido).

Jerarquía de las estructuras lineales: la interfaz `Coleccion<T>` define `agregar / quitar / ver`; la clase abstracta `EstructuraLineal<T>` guarda el tamaño y las validaciones; `Lista`, `Pila` y `Cola` la extienden. Con el mismo `agregar(1,2,3)` y tres `quitar()` la Lista y la Cola devuelven 1, 2, 3 y la Pila devuelve 3, 2, 1.

## Persistencia

- `PersistenciaTorneo`: guarda el torneo en `torneo_guardado.txt` después de cada partido y lo retoma con el botón **CONTINUAR TORNEO**. El formato del archivo está documentado en la propia clase. Si el archivo falta o está dañado, el juego sigue funcionando.
- `HistorialTorneo`: agrega cada evento del torneo a `historial_torneo.txt`.

## Estructura del proyecto

| Clase | Qué hace |
|---|---|
| `LpfTorneoClausura` | Clase principal, maneja las pantallas del juego |
| `Equipo`, `Estilo` | Datos de los equipos y estilo de camiseta |
| `ArbolTorneo`, `NodoTorneo` | Lógica del torneo |
| `Grafo` | Cancha como grafo, BFS, DFS y camino mínimo |
| `LogicaPartido` | Reglas del partido y movimiento de rivales |
| `PersistenciaTorneo`, `HistorialTorneo` | Guardado de la partida e historial |
| `PanelInicio`, `PanelMenu`, `BotonEquipo` | Pantallas de inicio y elección de equipo |
| `PanelLlaves` | Dibujo del cuadro del torneo y equipos en carrera |
| `PanelPartido` | Pantalla del partido |
| `Dibujo` | Utilidades para dibujar camisetas y textos |
| `estructuras.*` | Lista, Pila, Cola, ArbolBinario, ABB y sus clases base |
| `PruebasEstructuras` | Batería de pruebas de las estructuras, el grafo y la persistencia |

## Cómo ejecutarlo

Requisitos: JDK instalado (versión 8 o superior).

1. Clonar el repositorio:
   ```
   git clone https://github.com/TU_USUARIO/NOMBRE_DEL_REPO.git
   ```
2. Abrir la carpeta en IntelliJ IDEA.
3. Ejecutar la clase `LpfTorneoClausura`.

Por consola (desde la carpeta del proyecto):

```
javac -d out src/estructuras/*.java src/*.java
java -cp out LpfTorneoClausura
```

## Pruebas

```
javac -d out src/estructuras/*.java src/*.java
java -cp out PruebasEstructuras
```

Imprime OK o FALLO por cada verificación (listas, pilas, colas, recorridos, ABB, BFS/DFS contra Floyd-Warshall, torneo y persistencia con archivos dañados) y no toca la partida guardada.

## Autores

- Thomas Stagliano
- Bautista Zorrilla
