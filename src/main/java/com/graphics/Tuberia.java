package com.graphics;

public class Tuberia {
    public float x;
    public float gapCentroY;
    public boolean puntuadaJ1;
    public boolean puntuadaJ2;
    public boolean puntuadaJ3; // NUEVO: Bandera para el tercer jugador

    public static final float ANCHO = 0.16f;
    public static final float GAP_ALTO = 0.48f;

    public Tuberia(float x, float gapCentroY) {
        this.x = x;
        this.gapCentroY = gapCentroY;
        this.puntuadaJ1 = false;
        this.puntuadaJ2 = false;
        this.puntuadaJ3 = false; // NUEVO
    }

    public void actualizar(float dt, float velocidadTuberias) {
        this.x -= velocidadTuberias * dt;
    }

    public void dibujar(AppFlappyBird app) {
        float gapTop = gapCentroY + (GAP_ALTO * 0.5f);
        float gapBottom = gapCentroY - (GAP_ALTO * 0.5f);
        
        float altoCap = 0.08f;
        float anchoCap = ANCHO + 0.06f;

        // --- TRAMO SUPERIOR ---
        float altoSuperior = 1.0f - gapTop;
        if (altoSuperior > 0.0f) {
            float centroYSup = gapTop + (altoSuperior * 0.5f);
            app.dibujarFigura(0, x, centroYSup, 0, 0, ANCHO, altoSuperior, 0.4f, 0.8f, 0.3f, 0.0f);
            app.dibujarFigura(0, x + 0.04f, centroYSup, 0, 0, ANCHO * 0.3f, altoSuperior, 0.2f, 0.6f, 0.2f, 0.0f);
            app.dibujarFigura(0, x, gapTop + (altoCap * 0.5f), 0, 0, anchoCap, altoCap, 0.4f, 0.8f, 0.3f, 0.0f);
            app.dibujarFigura(0, x + 0.05f, gapTop + (altoCap * 0.5f), 0, 0, anchoCap * 0.2f, altoCap, 0.2f, 0.6f, 0.2f, 0.0f);
        }

        // --- TRAMO INFERIOR ---
        float altoInferior = gapBottom + 1.0f;
        if (altoInferior > 0.0f) {
            float centroYInf = -1.0f + (altoInferior * 0.5f);
            app.dibujarFigura(0, x, centroYInf, 0, 0, ANCHO, altoInferior, 0.4f, 0.8f, 0.3f, 0.0f);
            app.dibujarFigura(0, x + 0.04f, centroYInf, 0, 0, ANCHO * 0.3f, altoInferior, 0.2f, 0.6f, 0.2f, 0.0f);
            app.dibujarFigura(0, x, gapBottom - (altoCap * 0.5f), 0, 0, anchoCap, altoCap, 0.4f, 0.8f, 0.3f, 0.0f);
            app.dibujarFigura(0, x + 0.05f, gapBottom - (altoCap * 0.5f), 0, 0, anchoCap * 0.2f, altoCap, 0.2f, 0.6f, 0.2f, 0.0f);
        }
    }
}