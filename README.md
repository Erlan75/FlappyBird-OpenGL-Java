# Primer Parcial: Flappy Bird OpenGL (2 Jugadores)

Este proyecto es una evolución del motor base de Flappy Bird desarrollado en Java utilizando la biblioteca **LWJGL 3** y **OpenGL 3.3 Core Profile**. Se han implementado mejoras gráficas, mecánicas de dos jugadores y un sistema de dificultad progresiva.

## 👤 Integrante
* **Estudiante:** Erlan Gaston Garcia Mamani
* **Asignatura:** Programación Gráfica - UAGRM

## 🎮 Controles

| Jugador | Tecla | Acción |
| :--- | :--- | :--- |
| **Jugador 1 (Amarillo)** | `ESPACIO` | Saltar / Iniciar Juego |
| **Jugador 2 (Naranja)** | `W` | Saltar |
| **General** | `R` | Reiniciar (en Game Over) |
| **General** | `ESC` | Salir de la aplicación |

## 🛠️ Instrucciones de Compilación y Ejecución

### Requisitos
* **Java:** Versión 25 (último LTS) o superior.
* **Maven:** Versión 3.9+ (Maven 4.0+ recomendado para plena compatibilidad con Java 25).
* **Sistema Operativo:** Windows / macOS (compatible mediante perfiles de Maven).

### Comandos
Para compilar y ejecutar el proyecto desde la carpeta raíz (donde se encuentra el `pom.xml`):

```bash
mvn clean compile exec:exec

## 📝 Descripción de Cambios Realizados

Se han cumplido los cuatro requerimientos obligatorios detallados en el examen parcial:

### 1. Pájaro Geométrico y Animación (Req. 2.1)
* Se reemplazó el rectángulo base por un personaje compuesto por: **Cuerpo** (rectángulo), **Pico** (triángulo), **Ojo** (círculo fan), **Pupila** (círculo) y **Ala** (rectángulo).
* **Animación de Aleteo:** Se implementó una oscilación senoidal en el ala sincronizada con el salto.
* **Rotación Dinámica:** Mediante el uso de un **Vertex Shader**, el pájaro completo se inclina (rota) según su velocidad vertical para dar mayor realismo sin sobrecargar la CPU.

### 2. Modo de Dos Jugadores (Req. 2.2)
* Se implementó una clase `Pajaro` que permite instanciar múltiples jugadores con físicas independientes.
* El juego cuenta con gestión de estados individuales: la partida continúa mientras al menos uno de los pájaros siga vivo.
* Los puntajes se calculan y muestran de forma independiente en la barra de título.

### 3. Incremento Progresivo de Dificultad (Req. 2.3)
* **Sistema de niveles:** Cada 3 puntos alcanzados por el jugador líder, la dificultad aumenta.
* Se escala de manera gradual la velocidad de las tuberías y se reduce el tiempo de aparición entre ellas hasta llegar a un Nivel 10, manteniendo el juego desafiante pero humanamente posible.

### 4. Mejora de la Interfaz (Req. 2.4)
* **Efecto Parallax:** Se diseñó un fondo dinámico con nubes y montañas nevadas que se mueven a distintas velocidades relativas para generar una ilusión de profundidad.
* **Escenario con Primitivas:** Todo el escenario (suelo, cielo, montañas y nubes) está dibujado íntegramente con primitivas de OpenGL optimizadas mediante VAOs, evitando el uso de texturas pesadas.
* **HUD Informativo:** Seguimiento en tiempo real de niveles y puntajes en la barra de título de la ventana. Overlay visual oscurecido para la pantalla de Game Over.