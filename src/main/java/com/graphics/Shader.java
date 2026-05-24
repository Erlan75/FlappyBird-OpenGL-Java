package com.graphics;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

public class Shader {
    private final int programaId;

    public Shader(String vertexSrc, String fragmentSrc) {
        // vertex shader es el que se encarga de decirle a cada vértice dónde va en la pantalla, se ejecuta por cada vértice del triángulo
        int vertexShader = GL20.glCreateShader(GL20.GL_VERTEX_SHADER); // creamos un shader vacío y obtenemos su ID
        GL20.glShaderSource(vertexShader, vertexSrc); // a el ID del shader le pasamos los vertices y atributos que queremos usar
        GL20.glCompileShader(vertexShader); // compilamos el shader para que el GPU lo pueda entender
        comprobarShader(vertexShader, "Vertex"); // verificamos que se compiló correctamente, si no lanzamos una excepción con el error

        //fragment shader es el que se encarga de decirle a cada pixel que color debe tener, se ejecuta por cada pixel que ocupa el triangulo
        int fragmentShader = GL20.glCreateShader(GL20.GL_FRAGMENT_SHADER); // creamos un shader vacío y obtenemos su ID
        GL20.glShaderSource(fragmentShader, fragmentSrc); // a el ID del shader le pasamos el código que dice de qué color pintar cada pixel    
        GL20.glCompileShader(fragmentShader); // compilamos el shader para que el GPU lo pueda entender
        comprobarShader(fragmentShader, "Fragment");

        // Crear el programa (vertex + fragment unidos) y enlazarlos.
        this.programaId = GL20.glCreateProgram(); // creamos un programa vacío que va a contener ambos shaders (vertex y fragment)
        GL20.glAttachShader(programaId, vertexShader); // le decimos al programa que use el vertex shader que creamos
        GL20.glAttachShader(programaId, fragmentShader); // le decimos al programa que use el fragment shader que creamos
        GL20.glLinkProgram(programaId); // compilamos el programa para que el GPU lo pueda entender y usar con los shaders que le asignamos

        // Verificar que el programa se enlazó correctamente, si no lanzamos una excepción con el error
        if (GL20.glGetProgrami(programaId, GL20.GL_LINK_STATUS) == GL11.GL_FALSE) {
            throw new RuntimeException("Error al enlazar programa: " + GL20.glGetProgramInfoLog(programaId));
        }

        // Una vez que el programa está creado y enlazado, ya no necesitamos los shaders individuales,
        // así que los eliminamos para liberar memoria
        GL20.glDeleteShader(vertexShader);
        GL20.glDeleteShader(fragmentShader);
    }

    // Activa este shader para que se use en las siguientes llamadas de dibujo
    public void activar() {
        GL20.glUseProgram(programaId);
    }

    // Devuelve la ubicación de un uniform (variable global en el shader) para poder modificar su valor desde Java
    public int obtenerUniformLocation(String nombre) {
        return GL20.glGetUniformLocation(programaId, nombre); 
    }

    // Verifica si un shader se compiló correctamente, y si no lanza una excepción con el error
    private void comprobarShader(int shader, String tipo) {
        if (GL20.glGetShaderi(shader, GL20.GL_COMPILE_STATUS) == GL11.GL_FALSE) {
            throw new RuntimeException(tipo + " shader: " + GL20.glGetShaderInfoLog(shader));
        }
    }

    // Elimina el programa de la GPU para liberar recursos
    public void eliminar() {
        GL20.glDeleteProgram(programaId);
    }
}
