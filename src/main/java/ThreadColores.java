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
        public void run(){
        // Recorre los vértices de la ruta en orden
            for(Vertice v : lista){
            v.setColor(color);// Cambia el color del vértice actual
            lienzo.repaint(); // Vuelve a dibujar el lienzo para mostrar el cambio
         try {
            sleep(1000);
        }catch (InterruptedException ex){
            // Si se interrumpe el recorrido, sale sin finalizar el pedido
            return;
        }
      }
            // Al terminar todo el recorrido, ejecuta la acción final una sola vez
            if (terminar != null) {
        SwingUtilities.invokeLater(terminar);  // La ejecuta en el hilo de la interfaz gráfica de Swing
    }
}
        if (terminar != null) {//
            SwingUtilities.invokeLater(terminar);
        }
    }
}

