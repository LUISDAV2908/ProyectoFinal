package main.java;

import javax.swing.*;
import javax.swing.event.MouseInputListener;
import java.io.IOException;

public class App {
    

 
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        // 1. Instanciar el grafo vacío
        Grafo g = new Grafo();

        // 2. Llenarlo usando clase GrafoJSONManager
        try {
            // Reemplazar la ruta por la ubicación real de tu archivo .json
            GrafoJSONManager.cargar(g, "src/main/resources/mapa_cu.json");

            // Para especificar ("auto", "bici" o "pie"):
            // GrafoJSONManager.cargar(g, "src/main/resources/mapa_cu.json", "auto");
        } catch (IOException e) {
            System.out.println("Error al cargar el archivo JSON: " + e.getMessage());
            e.printStackTrace();
        }

        // 3. Crear la vista pasándole el grafo ya cargado
        GrafoVista frame = new GrafoVista(g);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);

        frame.actualizarAdyacencia();
    }
    }



