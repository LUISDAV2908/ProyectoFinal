package main.java;

import java.awt.*;
import java.util.*;
import javax.swing.SwingUtilities;

public class ThreadColores extends Thread {

    private Lienzo lienzo;
    private ArrayList<Vertice> lista;
    private Color color = Color.GREEN; // color actual
    private Runnable terminar;

    public ThreadColores(Lienzo lienzo, ArrayList<Vertice> lista, Color color, Runnable terminar) {
        this.lienzo = lienzo;
        this.lista = lista;
        this.color = color;
        this.terminar = terminar;
    }

    @Override
    public void run() {

        for (Vertice v : lista) { // Recorre los vértices de la ruta en orden
            // Cambia el color del vértice actual
            v.setColor(color);
            // Vuelve a dibujar el lienzo para mostrar el cambio
            lienzo.repaint();
            try {
                sleep(1000);// Espera 1 segundo para que se vea la animación
            } catch (InterruptedException ex) { // Si se interrumpe el recorrido, sale sin finalizar el pedido
                return;
            }
        }
        // Al terminar todo el recorrido, ejecuta la acción final una sola vez
        if (terminar != null) {
            // La ejecuta en el hilo de la interfaz gráfica de Swing
            SwingUtilities.invokeLater(terminar);
        }
    }
}
