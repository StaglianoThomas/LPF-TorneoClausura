# Devolución — Game Jam Java II

Programación II · Tecnicatura Universitaria en Programación · UTN FRRe

## Equipo Fútbol (LPF Torneo Clausura)

- **Integrantes:** Stagliano, Thomas; Zorrilla, Bautista
- **Compila:** Sí, de cero con javac (revisado tras la actualización del 30/11)
- **Requisitos de aprobación (sección 4):** no cumplidos
- **Nota sin defensa:** 0,53 (escala 0 a 1) · 49 de 92 puntos

_La nota final se completa con la defensa oral individual (8 puntos). Revisión hecha sobre el código del repositorio, compilado de cero con javac._

## Calificación por criterio

| Criterio | Puntaje | Escala 0–1 | Comentario |
|---|:-:|:-:|---|
| Árboles | 11 / 15 | 0,73 | ArbolBinario<T> genérico y recursivo (altura, nodos, hojas) con los cuatro recorridos devolviendo Lista, y ABB con eliminación usado para los equipos en carrera. Falta el in-orden iterativo con Pila. |
| Grafos | 6 / 12 | 0,50 | Grafo de pases con BFS (camino con menos pases), DFS iterativo y chequeo de conexidad; el grafo decide los pases posibles. Falta un grafo ponderado con Dijkstra y el DFS recursivo. |
| Markov y tokens | 0 / 13 | 0,00 | No hay modelo de Markov ni Trie. |
| Persistencia | 9 / 12 | 0,75 | El árbol del torneo se guarda en pre-orden y se reconstruye recursivamente, con validación y tolerancia a archivos vacíos o dañados documentada. Faltan más archivos (al menos cuatro) y la copia de seguridad. |
| POO y diseño | 6 / 10 | 0,60 | Interfaz Coleccion y clase abstracta EstructuraLineal; falta dividir el juego en paquetes por responsabilidad y agregar excepciones propias. |
| Lista, Pila y Cola | 5 / 5 | 1,00 | Lista, Pila y Cola propias con función real (la Pila de la jugada, la Cola del BFS). |
| Juego | 7 / 8 | 0,88 | Juego jugable y entretenido. |
| Informe y pruebas | 5 / 7 | 0,71 | Batería de 102 comprobaciones; Big-O en el README y en la presentación de docs/. Falta un informe técnico con formatos de archivo. |
| Descuentos | 0 | 0,00 | Sin descuentos. |
| **Subtotal sin defensa** | **49 / 92** | **0,53** | Suma de los ocho criterios menos los descuentos. |
| Defensa oral individual | __ / 8 | | A completar en la defensa. |

## Lo que está bien

- Reemplazaron todas las colecciones de java.util por estructuras propias.
- Árbol del torneo guardado y reconstruido desde archivo con validación.
- Batería de pruebas amplia.

## Lo que hay que mejorar

- Implementar un modelo de Markov de orden k entrenado con un corpus (por ejemplo, para relatos o nombres de jugadas) y un Trie con coincidencia más larga.
- Ponderar el grafo de pases y calcular el camino mínimo con Dijkstra.
- Organizar el código en paquetes por responsabilidad y llegar a cuatro archivos de datos con copia de seguridad.

## Preguntas posibles en la defensa

- ¿Por qué el BFS alcanza como camino mínimo en tu grafo? ¿Qué cambia si los pases tienen peso?
- ¿Cuál es el caso base de la reconstrucción del árbol desde el archivo?
- ¿Qué hace el juego si el archivo del torneo tiene una línea rota?

---

Prof. Ing. Juan Manuel Goya
