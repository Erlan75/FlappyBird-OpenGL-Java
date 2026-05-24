package com.graphics;

import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import org.lwjgl.BufferUtils;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
/** 
 *  CONCEPTOS CLAVE:
 *   - OpenGL: conjunto de funciones para dibujar en la pantalla usando la GPU.
 *   - GLFW: biblioteca que crea la ventana y maneja teclado/ratón. OpenGL solo dibuja;
 *     no crea ventanas, por eso usamos GLFW.
 *   - GPU: tarjeta gráfica. Los "shaders" son pequeños programas que se ejecutan ahí.
 *   - Shader: código que dice cómo transformar vértices (vertex shader) y qué color
 *     dar a cada píxel (fragment shader). Se escriben en un lenguaje parecido a C (GLSL).
 *   - vertex shader: se ejecuta por cada vértice (punto) del triángulo. Su trabajo es decir "dónde"
 *     va ese vértice en la pantalla (posición en 2D/3D).
 *   - fragment shader: se ejecuta por cada píxel que ocupa el triángulo (cientos o miles).
 *     Su trabajo es decir "de qué color" se pinta ese píxel
 *   - Vértice: un punto en 3D (x, y, z). Un triángulo tiene 3 vértices.
 *   - VAO/VBO: formas de guardar en la GPU los datos de los vértices (posiciones, etc.).
*/
public class AppFlappyBird {
    private static final int ANCHO = 900;
    private static final int ALTO = 700;
    private static final float GAP_MIN_CENTRO = -0.45f; 
    private static final float GAP_MAX_CENTRO = 0.45f; 

    private long window; // ID de la ventana creada por GLFW
    private Shader shader; //como trnsformar vértices y de qué color pintar cada pixel
    private int vaoQuad, vaoTriangulo, vaoCirculo, numVerticesCirculo; // VAOs para dibujar un cuadrado, un triángulo y un círculo (usamos el mismo shader pero con diferentes transformaciones para crear distintas figuras)
    private int uCentroPosLocation, uOffsetLocation, uScaleLocation, uRotacionLocation, uColorLocation; // Ubicaciones de los "uniforms" en el shader para poder modificarlos desde Java
    // los uniforms son variables globales en el shader que podemos modificar desde Java para cambiar la posición, escala, rotación y color de las figuras que dibujamos sin tener que crear un shader nuevo cada vez
    private Pajaro jugador1;
    private Pajaro jugador2;
    private Pajaro jugador3;
    private Escenario escenario;
    private final List<Tuberia> tuberias = new ArrayList<>(); // Lista de tuberías en pantalla, se van agregando nuevas y eliminando las que quedan fuera de pantalla

    private float timerSpawn; // Temporizador para controlar cuándo generar una nueva tubería
    private float velocidadTuberias; // Velocidad a la que se mueven las tuberías hacia la izquierda (se va incrementando para aumentar la dificultad)
    private float tiempoEntreTuberias; // Cada cuánto tiempo generar una nueva tubería (se va reduciendo para aumentar la dificultad)
    private int nivelActual;

    // --- MÁQUINA DE ESTADOS ---
    // 0 = Menú Inicial, 1 = Jugando, 2 = Game Over
    private int estadoJuego = 0; 
    private int cantidadJugadores = 1;

    private boolean prev1, prev2,prev3, prevSpace, prevW,prevM, prevR; // que teclas estaban presionadas en el frame anterior para detectar pulsaciones nuevas (en el menú y durante el juego)
    private final Random random = new Random(); 

    public void run() {
        init(); // Configura GLFW, OpenGL, shaders y figuras base
        resetGame(false); // Configura el estado inicial del juego sin empezar a jugar (estadoJuego = 0, esperando selección de jugadores)
        loop(); // Bucle principal del juego: procesa input, actualiza estado y renderiza cada frame
        cleanup(); // Libera recursos de OpenGL y cierra la ventana al salir del bucle
    }

    private void init() {
        if (!GLFW.glfwInit()) throw new IllegalStateException("No se pudo iniciar GLFW");
        // Configuramos GLFW para crear una ventana con OpenGL 3.3 y otras opciones
        GLFW.glfwDefaultWindowHints();
        GLFW.glfwWindowHint(GLFW.GLFW_VISIBLE, GLFW.GLFW_FALSE); // La ventana se crea oculta y luego la mostramos después de configurar OpenGL
        GLFW.glfwWindowHint(GLFW.GLFW_RESIZABLE, GLFW.GLFW_TRUE); // Permitir redimensionar la ventana
        GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MAJOR, 3);
        GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MINOR, 3);
        GLFW.glfwWindowHint(GLFW.GLFW_OPENGL_PROFILE, GLFW.GLFW_OPENGL_CORE_PROFILE); 
        GLFW.glfwWindowHint(GLFW.GLFW_OPENGL_FORWARD_COMPAT, GLFW.GLFW_TRUE);

        // Creamos la ventana y su contexto OpenGL, y la hacemos visible
        window = GLFW.glfwCreateWindow(ANCHO, ALTO, "Flappy Bird", 0, 0);
        if (window == 0) throw new RuntimeException("No se pudo crear la ventana");

        
        GLFW.glfwMakeContextCurrent(window); // Hacemos que el contexto OpenGL de esta ventana sea el actual para que las llamadas a OpenGL afecten a esta ventana
        GLFW.glfwSwapInterval(1); // Habilitar V-Sync para limitar a 60 FPS y evitar usar 100% CPU/GPU
        GLFW.glfwShowWindow(window); // Ahora que la ventana está configurada, la hacemos visible
        GL.createCapabilities(); // Inicializamos las capacidades de OpenGL para esta ventana/contexto, ahora podemos usar funciones de OpenGL

        inicializarShaders(); // Creamos el shader y obtenemos las ubicaciones de los uniforms para poder modificarlos desde Java
        crearFigurasBase(); // Creamos los VAOs para un cuadrado, un triángulo y un círculo que usaremos para dibujar todas las figuras del juego con diferentes transformaciones
        escenario = new Escenario();
    }

    private void inicializarShaders() {
        //GLSL
        // verterSrc es el código del vertex shader, que transforma los vértices de las figuras.
        // y varios uniforms para transformar esa posición (trasladar, escalar, rotar)
        // y calcular la posición final en pantalla (gl_Position).
        String vertexSrc = """
            #version 330 core
            layout (location = 0) in vec3 aPos;
            uniform vec2 uCentroPos; uniform vec2 uOffset; uniform vec2 uScale; uniform float uRotacion;
            void main() {
                vec2 scaled = aPos.xy * uScale;
                vec2 partPos = scaled + uOffset;
                float c = cos(uRotacion); float s = sin(uRotacion);
                vec2 rotated = vec2(partPos.x * c - partPos.y * s, partPos.x * s + partPos.y * c);
                gl_Position = vec4(rotated + uCentroPos, aPos.z, 1.0);
            }
            """;
        
        // fragmentSrc es el código del fragment shader, que determina el color de cada píxel de las figuras.
        String fragmentSrc = """
            #version 330 core
            uniform vec3 uColor; out vec4 fragColor;
            void main() { fragColor = vec4(uColor, 1.0); }
            """;

        shader = new Shader(vertexSrc, fragmentSrc); 
        uCentroPosLocation = shader.obtenerUniformLocation("uCentroPos"); // ubicacon del centro de la figura que queremos dibujar (pajaro, tuberia, etc.)
        uOffsetLocation = shader.obtenerUniformLocation("uOffset"); // ubicacion del offset(desplazamiento) para dibujar partes de la figura (ala, pico, etc.) con respecto al centro.
        uScaleLocation = shader.obtenerUniformLocation("uScale"); // ubicacion de la escala para dibujar figuras más grandes o más chicas usando el mismo shader.
        uRotacionLocation = shader.obtenerUniformLocation("uRotacion"); // ubicacion de la rotacion para dibujar figuras rotadas usando el mismo shader (como el pajaro al subir o bajar)
        uColorLocation = shader.obtenerUniformLocation("uColor"); // ubicacion del color para dibujar figuras de diferentes colores usando el mismo shader (pajaro, tuberia, fondo, etc.)
    }

    private void crearFigurasBase() {
        // vaoQuad es un cuadrado centrado en el origen (0,0) con tamaño 1x1, que luego escalamos y transformamos para dibujar tuberías, fondo, etc.
        // vaoTriangulo es un triángulo apuntando hacia la derecha, centrado en
        vaoQuad = crearVAO(new float[]{-0.5f,-0.5f,0, 0.5f,-0.5f,0, 0.5f,0.5f,0, -0.5f,-0.5f,0, 0.5f,0.5f,0, -0.5f,0.5f,0});
        vaoTriangulo = crearVAO(new float[]{0.5f,0,0, -0.5f,0.5f,0, -0.5f,-0.5f,0});

        
        int segmentos = 20;
        numVerticesCirculo = segmentos + 2;
        float[] verticesCirculo = new float[numVerticesCirculo * 3];
        for(int i = 0; i <= segmentos; i++) {
            float angulo = (float)i / (float)segmentos * 2.0f * (float)Math.PI;
            verticesCirculo[3 + i*3] = (float)Math.cos(angulo) * 0.5f; 
            verticesCirculo[3 + i*3 + 1] = (float)Math.sin(angulo) * 0.5f;
        }
        vaoCirculo = crearVAO(verticesCirculo);
    }

    private int crearVAO(float[] vertices) {
        int vao = GL30.glGenVertexArrays(); GL30.glBindVertexArray(vao); // Creamos un VAO y lo vinculamos para configurar sus atributos (vértices, etc.)
        int vbo = GL15.glGenBuffers(); GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, vbo); // Subimos los vértices al VBO
        // OpenGL espera los datos en un FloatBuffer, no en un float[] de Java.
        // Copiamos el array al buffer y "flip()" para dejarlo listo para lectura.
        FloatBuffer buffer = BufferUtils.createFloatBuffer(vertices.length).put(vertices).flip();
        // GL_STATIC_DRAW indica que los datos no van a cambiar, lo que permite optimizaciones en la GPU.
        GL15.glBufferData(GL15.GL_ARRAY_BUFFER, buffer, GL15.GL_STATIC_DRAW);
        // Configuramos el atributo 0 del VAO para que lea 3 floats por vértice (x, y, z) desde el VBO.
        GL20.glVertexAttribPointer(0, 3, GL11.GL_FLOAT, false, 0, 0);
        // Habilitamos el atributo 0 para que se use al dibujar.
        GL20.glEnableVertexAttribArray(0);
        // Desvinculamos el VBO y el VAO para evitar modificaciones accidentales desde otras partes del código
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, 0);
        GL30.glBindVertexArray(0);
        return vao;
    }

    private void resetGame(boolean jugarInmediato) {
        // Soporte dinámico para separar 1, 2 o 3 jugadores en el mapa
        if (cantidadJugadores == 1) {
            jugador1 = new Pajaro(-0.35f);
            jugador2 = new Pajaro(-10.0f); jugador2.vivo = false;
            jugador3 = new Pajaro(-10.0f); jugador3.vivo = false;
        } else if (cantidadJugadores == 2) {
            jugador1 = new Pajaro(-0.45f);
            jugador2 = new Pajaro(-0.25f);
            jugador3 = new Pajaro(-10.0f); jugador3.vivo = false;
        } else {
            jugador1 = new Pajaro(-0.55f);
            jugador2 = new Pajaro(-0.35f);
            jugador3 = new Pajaro(-0.15f);
        }

        escenario.reset();
        tuberias.clear();
        timerSpawn = 0.0f;
        velocidadTuberias = 0.62f; tiempoEntreTuberias = 1.5f; nivelActual = 1;
        
        if (jugarInmediato) {
            estadoJuego = 1; jugador1.saltar();
            if (cantidadJugadores >= 2) jugador2.saltar();
            if (cantidadJugadores == 3) jugador3.saltar();
        } else {
            estadoJuego = 0;
        }
    }
    
    private void procesarInput() {
        // Cerrar la ventana si se presiona Escape
        if (GLFW.glfwGetKey(window, GLFW.GLFW_KEY_ESCAPE) == GLFW.GLFW_PRESS) GLFW.glfwSetWindowShouldClose(window, true);

        // Lógica del Menú Inicial
        // En el menú, solo detectamos la selección de cantidad de jugadores (1 o 2) y luego iniciamos el juego. Ignoramos otras teclas.
        if (estadoJuego == 0) {
            boolean p1 = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_1) == GLFW.GLFW_PRESS;
            if (p1 && !prev1) { cantidadJugadores = 1; resetGame(true); }
            prev1 = p1;

            boolean p2 = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_2) == GLFW.GLFW_PRESS;
            if (p2 && !prev2) { cantidadJugadores = 2; resetGame(true); }
            prev2 = p2;
            // NUEVO: Escuchar la tecla '3' para tres jugadores
            boolean p3 = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_3) == GLFW.GLFW_PRESS;
            if (p3 && !prev3) { cantidadJugadores = 3; resetGame(true); }
            prev3 = p3;
            return;        }

        // Lógica durante el Juego y Game Over

        boolean spaceAhora = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_SPACE) == GLFW.GLFW_PRESS;
        if (spaceAhora && !prevSpace) {
            if (estadoJuego == 2) estadoJuego = 0;
            else if (estadoJuego == 1) jugador1.saltar();
        }
        prevSpace = spaceAhora;

        boolean wAhora = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_W) == GLFW.GLFW_PRESS || GLFW.glfwGetKey(window, GLFW.GLFW_KEY_UP) == GLFW.GLFW_PRESS;
        if (wAhora && !prevW && estadoJuego == 1 && cantidadJugadores >= 2) jugador2.saltar();
        prevW = wAhora;

        // NUEVO: Jugador 3 salta con la tecla M
        boolean mAhora = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_M) == GLFW.GLFW_PRESS;
        if (mAhora && !prevM && estadoJuego == 1 && cantidadJugadores == 3) jugador3.saltar();
        prevM = mAhora;

        boolean rAhora = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_R) == GLFW.GLFW_PRESS;
        if (rAhora && !prevR && estadoJuego == 2) estadoJuego = 0;
        prevR = rAhora;
    }

    private void actualizar(float dt) {
        if (estadoJuego == 0) { escenario.actualizar(dt, true); return; }
        if (estadoJuego == 2) return;

        escenario.actualizar(dt, true);
        jugador1.actualizar(dt); 
        if (cantidadJugadores >= 2) jugador2.actualizar(dt);
        if (cantidadJugadores == 3) jugador3.actualizar(dt); // NUEVO
        
        verificarLimites(jugador1); 
        if (cantidadJugadores >= 2) verificarLimites(jugador2);
        if (cantidadJugadores == 3) verificarLimites(jugador3); // NUEVO

        // Cálculo del nivel usando el puntaje del líder actual de entre los 3
        int maxPuntos = jugador1.puntaje;
        if (cantidadJugadores >= 2) maxPuntos = Math.max(maxPuntos, jugador2.puntaje);
        if (cantidadJugadores == 3) maxPuntos = Math.max(maxPuntos, jugador3.puntaje); // NUEVO
        
        nivelActual = 1 + (maxPuntos / 3);
        if (nivelActual > 10) nivelActual = 10;
        velocidadTuberias = 0.62f + ((nivelActual - 1) * 0.08f);
        tiempoEntreTuberias = 1.5f - ((nivelActual - 1) * 0.07f);

        boolean perdedorJ1 = !jugador1.vivo;
        boolean perdedorJ2 = cantidadJugadores == 1 ? true : !jugador2.vivo;
        boolean perdedorJ3 = cantidadJugadores <= 2 ? true : !jugador3.vivo; // NUEVO

        if (perdedorJ1 && perdedorJ2 && perdedorJ3) { estadoJuego = 2; return; }

        timerSpawn += dt;
        if (timerSpawn >= tiempoEntreTuberias) { timerSpawn = 0.0f; spawnTuberia(); }

        Iterator<Tuberia> it = tuberias.iterator();
        while (it.hasNext()) {
            Tuberia t = it.next();
            t.actualizar(dt, velocidadTuberias);

            if (jugador1.vivo && t.x + (Tuberia.ANCHO * 0.5f) < jugador1.x && !t.puntuadaJ1) { t.puntuadaJ1 = true; jugador1.puntaje++; }
            if (cantidadJugadores >= 2 && jugador2.vivo && t.x + (Tuberia.ANCHO * 0.5f) < jugador2.x && !t.puntuadaJ2) { t.puntuadaJ2 = true; jugador2.puntaje++; }
            if (cantidadJugadores == 3 && jugador3.vivo && t.x + (Tuberia.ANCHO * 0.5f) < jugador3.x && !t.puntuadaJ3) { t.puntuadaJ3 = true; jugador3.puntaje++; } // NUEVO
            
            if (jugador1.vivo && colisionaConTuberia(t, jugador1)) jugador1.vivo = false;
            if (cantidadJugadores >= 2 && jugador2.vivo && colisionaConTuberia(t, jugador2)) jugador2.vivo = false;
            if (cantidadJugadores == 3 && jugador3.vivo && colisionaConTuberia(t, jugador3)) jugador3.vivo = false; // NUEVO
            
            if (t.x + (Tuberia.ANCHO * 0.5f) < -1.3f) it.remove();
        }
    }

    // Verificamos si el pájaro se salió por arriba o por abajo de la pantalla, lo que lo mata instantáneamente.
    private void verificarLimites(Pajaro p) {
        if (!p.vivo) return;
        if (p.y + (Pajaro.ALTO * 0.5f) >= 1.0f || p.y - (Pajaro.ALTO * 0.5f) <= -1.0f) p.vivo = false;
    }

    private void spawnTuberia() {
        tuberias.add(new Tuberia(1.2f, GAP_MIN_CENTRO + random.nextFloat() * (GAP_MAX_CENTRO - GAP_MIN_CENTRO)));
    }

    private boolean colisionaConTuberia(Tuberia t, Pajaro p) {
        boolean overlapX = (p.x + Pajaro.ANCHO*0.5f) > (t.x - Tuberia.ANCHO*0.5f) && (p.x - Pajaro.ANCHO*0.5f) < (t.x + Tuberia.ANCHO*0.5f); 
        if (!overlapX) return false;
        return (p.y + Pajaro.ALTO*0.5f) > (t.gapCentroY + Tuberia.GAP_ALTO*0.5f) || (p.y - Pajaro.ALTO*0.5f) < (t.gapCentroY - Tuberia.GAP_ALTO*0.5f);
    }

    private void render() {
        // Limpiamos la pantalla con un color celeste claro para el fondo del juego
        GL11.glClearColor(0.40f, 0.75f, 0.95f, 1.0f);
        GL11.glClear(GL11.GL_COLOR_BUFFER_BIT);
        shader.activar();

        // Dibujamos el escenario y las tuberías. 
        // El escenario se dibuja siempre, incluso en el menú y en Game Over, 
        // para que el fondo no quede vacío. Las tuberías solo se dibujan durante el juego, 
        // pero no en el menú ni en Game Over.   
        escenario.dibujar(this);
        for (Tuberia t : tuberias) t.dibujar(this);

        // Solo dibujamos los jugadores si NO estamos en el menú
        if (estadoJuego != 0) {
            jugador1.dibujar(this, 0.98f, 0.85f, 0.20f);
            if (cantidadJugadores >= 2) jugador2.dibujar(this, 0.98f, 0.45f, 0.10f);
            if (cantidadJugadores == 3) jugador3.dibujar(this, 0.40f, 0.70f, 0.90f); // NUEVO: Celeste/Azul
        }


        if (estadoJuego == 0) {
            // PANTALLA DE INICIO (MENÚ)
            dibujarFigura(0, 0.0f, 0.0f, 0, 0, 2.0f, 2.0f, 0.1f, 0.1f, 0.15f, 0.6f); 
            
            dibujarFigura(0, -0.15f, 0.0f, 0, 0, 0.08f, 0.08f, 0.98f, 0.85f, 0.20f, 0.0f); 
            dibujarFigura(0,  0.0f, 0.0f, 0, 0, 0.08f, 0.08f, 0.98f, 0.45f, 0.10f, 0.0f); 
            dibujarFigura(0,  0.15f, 0.0f, 0, 0, 0.08f, 0.08f, 0.40f, 0.70f, 0.90f, 0.0f); // NUEVO Cuadro J3



            GLFW.glfwSetWindowTitle(window, "MENU PRINCIPAL | Presiona '1' para UN JUGADOR o '2' para DOS JUGADORES");
        } 
        else if (estadoJuego == 2) {
            // PANTALLA DE GAME OVER 
            dibujarFigura(0, 0.0f, 0.0f, 0, 0, 2.0f, 2.0f, 0.1f, 0.1f, 0.15f, 0.7f); // Fondo oscuro
            dibujarFigura(0, 0.0f, 0.0f, 0, 0, 2.0f, 0.3f, 0.8f, 0.2f, 0.2f, 0.0f); // Franja roja central
            
            String tituloGO = "GAME OVER | NIVEL " + nivelActual + " | ";
            if (cantidadJugadores == 1) {
                tituloGO += "Puntos P1: " + jugador1.puntaje;
            } else if (cantidadJugadores == 2) {
                String ganador = "EMPATE";
                if (jugador1.puntaje > jugador2.puntaje) ganador = "GANA P1";
                else if (jugador2.puntaje > jugador1.puntaje) ganador = "GANA P2";
                tituloGO += ganador + " | P1: " + jugador1.puntaje + " - P2: " + jugador2.puntaje;
            } else {
                // NUEVO: HUD Fin de partida de 3 jugadores
                tituloGO += "P1: " + jugador1.puntaje + " | P2: " + jugador2.puntaje + " | P3: " + jugador3.puntaje;
            }
            tituloGO += " | Presiona ESPACIO para volver al Menu";
            GLFW.glfwSetWindowTitle(window, tituloGO);
        } 
        else {
            String tituloBase = "NIVEL " + nivelActual + " | P1: " + jugador1.puntaje;
            if (cantidadJugadores >= 2) tituloBase += " | P2: " + jugador2.puntaje;
            if (cantidadJugadores == 3) tituloBase += " | P3: " + jugador3.puntaje; // NUEVO
            GLFW.glfwSetWindowTitle(window, tituloBase);
        }
    }

    public void dibujarFigura(int tipo, float cx, float cy, float ox, float oy, float w, float h, float r, float g, float b, float rot) {
        GL20.glUniform2f(uCentroPosLocation, cx, cy); GL20.glUniform2f(uOffsetLocation, ox, oy);
        GL20.glUniform2f(uScaleLocation, w, h); GL20.glUniform3f(uColorLocation, r, g, b);
        GL20.glUniform1f(uRotacionLocation, rot);

        if (tipo == 0) GL30.glBindVertexArray(vaoQuad);
        else if (tipo == 1) GL30.glBindVertexArray(vaoTriangulo);
        else GL30.glBindVertexArray(vaoCirculo);

        GL11.glDrawArrays(tipo == 2 ? GL11.GL_TRIANGLE_FAN : GL11.GL_TRIANGLES, 0, tipo == 2 ? numVerticesCirculo : (tipo == 0 ? 6 : 3));
    }

    
    private void loop() {
        float ultimoTiempo = (float) GLFW.glfwGetTime(); // es el tiempo en segundos desde que se inició GLFW
        while (!GLFW.glfwWindowShouldClose(window)) { 
            float dt = (float) GLFW.glfwGetTime() - ultimoTiempo; // Tiempo transcurrido desde el último frame
            ultimoTiempo = (float) GLFW.glfwGetTime();  // Limitar dt para evitar saltos gigantes si el juego se congela momentáneamente
            if (dt > 0.033f) dt = 0.033f; // Máximo ~30 FPS para evitar problemas de física si el juego se congela
            procesarInput(); actualizar(dt); render(); // Intercambia buffers y procesa eventos de ventana/teclado
            GLFW.glfwSwapBuffers(window); // Intercambia el buffer de dibujo con el de pantalla para mostrar lo que acabamos de dibujar
            GLFW.glfwPollEvents(); // Procesa eventos de ventana/teclado (como cerrar la ventana o presionar teclas)
        }
    }

    private void cleanup() {
        GL30.glDeleteVertexArrays(vaoQuad); GL30.glDeleteVertexArrays(vaoTriangulo); GL30.glDeleteVertexArrays(vaoCirculo);
        shader.eliminar(); GLFW.glfwDestroyWindow(window); GLFW.glfwTerminate();
    }

    public static void main(String[] args) { new AppFlappyBird().run(); }
}