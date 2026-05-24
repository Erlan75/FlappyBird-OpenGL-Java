package com.graphics;

public class Escenario {
    private float timerEscenario = 0.0f;

    public void reset() {
        timerEscenario = 0.0f;
    }

    //  Actualiza el timer del escenario para controlar la animación de fondo (montañas y nubes). Este timer se incrementa solo durante el juego activo, no en el menú ni en Game Over, para que la animación se detenga en esos momentos.
    public void actualizar(float dt, boolean juegoActivo) {
        if (juegoActivo) {
            timerEscenario += dt;
        }
    }

    public void dibujar(AppFlappyBird app) {
        float offsetMontanas = (timerEscenario * 0.05f) % 2.0f; // Controlamos el desplazamiento horizontal de las montañas para crear un efecto de movimiento. El valor se multiplica por una velocidad (0.05f) y se usa el módulo para que vuelva a empezar el ciclo de animación cada cierto tiempo.
        float rotMont = 1.5708f; // 90 grados en radianes

        // Montaña 1 (Fondo, grande) y su pico nevado
        app.dibujarFigura(1, 0.3f - offsetMontanas, -0.6f, 0, 0, 0.8f, 1.2f, 0.2f, 0.5f, 0.4f, rotMont);
        app.dibujarFigura(1, 0.3f - offsetMontanas, -0.3f, 0, 0, 0.2f, 0.3f, 0.9f, 0.9f, 0.95f, rotMont);
        app.dibujarFigura(1, 2.3f - offsetMontanas, -0.6f, 0, 0, 0.8f, 1.2f, 0.2f, 0.5f, 0.4f, rotMont);
        app.dibujarFigura(1, 2.3f - offsetMontanas, -0.3f, 0, 0, 0.2f, 0.3f, 0.9f, 0.9f, 0.95f, rotMont);

        // Montaña 2 (Frente, mediana) y su pico nevado
        app.dibujarFigura(1, 0.8f - offsetMontanas, -0.7f, 0, 0, 0.6f, 0.9f, 0.15f, 0.4f, 0.25f, rotMont);
        app.dibujarFigura(1, 0.8f - offsetMontanas, -0.47f, 0, 0, 0.15f, 0.22f, 0.9f, 0.9f, 0.95f, rotMont);
        app.dibujarFigura(1, 2.8f - offsetMontanas, -0.7f, 0, 0, 0.6f, 0.9f, 0.15f, 0.4f, 0.25f, rotMont);
        app.dibujarFigura(1, 2.8f - offsetMontanas, -0.47f, 0, 0, 0.15f, 0.22f, 0.9f, 0.9f, 0.95f, rotMont);

        // Nubes compuestas (3 círculos)
        float offsetNubes = (timerEscenario * 0.15f) % 2.5f;
        float nx = 1.0f - offsetNubes; 
        app.dibujarFigura(2, nx, 0.6f, 0, 0, 0.3f, 0.2f, 1.0f, 1.0f, 1.0f, 0.0f); 
        app.dibujarFigura(2, nx - 0.1f, 0.55f, 0, 0, 0.2f, 0.15f, 1.0f, 1.0f, 1.0f, 0.0f); 
        app.dibujarFigura(2, nx + 0.1f, 0.55f, 0, 0, 0.2f, 0.15f, 1.0f, 1.0f, 1.0f, 0.0f); 

        // Suelo estático inferior (Césped y Tierra)
        app.dibujarFigura(0, 0.0f, -0.9f, 0, 0, 2.0f, 0.2f, 0.4f, 0.8f, 0.2f, 0.0f);
        app.dibujarFigura(0, 0.0f, -0.98f, 0, 0, 2.0f, 0.04f, 0.6f, 0.4f, 0.2f, 0.0f);
    }
}