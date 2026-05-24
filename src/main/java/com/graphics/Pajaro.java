package com.graphics;

public class Pajaro {
    public float x;
    public float y;
    public float velY;
    public boolean vivo;
    public int puntaje;

    private static final float GRAVEDAD = -1.9f;
    private static final float IMPULSO_SALTO = 0.85f;
    private static final float VELOCIDAD_MAX_CAIDA = -1.8f;
    
    public static final float ANCHO = 0.10f;
    public static final float ALTO = 0.10f;
    private float timerAla = 0.0f;

    // --- NUEVO: Cronómetro para la desaparición ---
    private float tiempoMuerto = 0.0f; 

    public Pajaro(float inicioX) {
        this.x = inicioX;
        this.y = 0.0f;
        this.velY = 0.0f;
        this.vivo = true;
        this.puntaje = 0;
        this.tiempoMuerto = 0.0f; // Inicializa en 0
    }

    public void saltar() {
        if (vivo) this.velY = IMPULSO_SALTO;
    }

    public void actualizar(float dt) {
        // Si está muerto, acumulamos el tiempo que lleva en ese estado
        if (!vivo) {
            tiempoMuerto += dt; 
            return;
        }

        // Gravedad Invertida tras N puntos ---
        float gravedadAplicada = GRAVEDAD; // Empieza con la gravedad normal (-1.9f)
        
        if (this.puntaje >= 3) {
            // Se vuelve positiva (hacia arriba) y aumenta drásticamente con cada punto extra
            gravedadAplicada = 4.0f ; 
        }

        velY += gravedadAplicada * dt; // Aplicamos la gravedad calculada

        // Solo limitamos la velocidad si está cayendo hacia abajo (normal).
        // Si la gravedad es hacia arriba, dejamos que acelere hasta morir.
        if (gravedadAplicada < 0 && velY < VELOCIDAD_MAX_CAIDA) {
            velY = VELOCIDAD_MAX_CAIDA;
        }
        
        y += velY * dt;
        // -----------------------------------------------------------
        if (velY > 0) timerAla += dt * 25.0f;
        else timerAla += dt * 10.0f;
    }

    public void dibujar(AppFlappyBird app, float r, float g, float b) {
       
        if (!vivo) {
            if (tiempoMuerto > 1.5f) return; // Si lleva más de 1.5 segundos muerto, DESAPARECE por completo
            if (System.currentTimeMillis() % 300 > 150) return; // Efecto de parpadeo normal
        }

        float angulo = velY * 0.4f; 

        // Dibujo de las 6 partes del cuerpo
        app.dibujarFigura(0, x, y, 0.0f, 0.0f, ANCHO, ALTO, r, g, b, angulo);
        app.dibujarFigura(1, x, y, -0.06f, 0.0f, -0.04f, 0.04f, 0.8f, 0.2f, 0.2f, angulo);
        app.dibujarFigura(1, x, y, 0.06f, -0.01f, 0.04f, 0.03f, 0.9f, 0.5f, 0.1f, angulo);
        app.dibujarFigura(2, x, y, 0.02f, 0.02f, 0.03f, 0.03f, 1.0f, 1.0f, 1.0f, angulo);
        app.dibujarFigura(2, x, y, 0.03f, 0.02f, 0.01f, 0.01f, 0.0f, 0.0f, 0.0f, angulo);

        float offsetYAla = (float)Math.sin(timerAla) * 0.015f;
        app.dibujarFigura(0, x, y, -0.01f, -0.01f + offsetYAla, 0.06f, 0.04f, 1.0f, 1.0f, 1.0f, angulo);
    }
}