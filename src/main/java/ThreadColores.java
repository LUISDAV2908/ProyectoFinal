package main.java;
import java.awt.*;
import java.util.*;
import javax.swing.SwingUtilities;


    public class ThreadColores extends Thread {

        private Lienzo lienzo;
        private ArrayList <Vertice> lista;
        private Color color = Color.GREEN; //color actual
        private Runnable terminar;

        public ThreadColores(Lienzo lienzo, ArrayList <Vertice> lista, Color color,Runnable terminar) {
            this.lienzo = lienzo;
            this.lista = lista;
            this.color = color;
            this.terminar = terminar;
        }
        public ThreadColores(Lienzo lienzo, ArrayList<Vertice> lista, Color color) {
            this(lienzo, lista, color, null);
        }
        @Override
        public void run() {
        for (int i = 0; i < lista.size(); i++) {//pinta los nodos de la lista en un color determinado
            lista.get(i).setColor(color);
            lienzo.repaint();

            if (i < lista.size() - 1) { 
                try {//Pinta los nodos destino en 4 segundos
                    sleep(4000);
                } catch (InterruptedException ex) {
                    return;
                }
            }
        }

        if (terminar != null) {//
            SwingUtilities.invokeLater(terminar);
        }
    }
}

