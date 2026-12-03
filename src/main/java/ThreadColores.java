package main.java;
import java.awt.*;
import java.util.*;
import javax.swing.SwingUtilities;


    public class ThreadColores extends Thread {

        private Lienzo lienzo;
        private ArrayList <Vertice> lista;
        private Color color = Color.GREEN; //color actual
        private Runnable terminar;

        public ThreadColores(Lienzo lienzo, ArrayList <Vertice> lista, Color color,Runnable terminar)
        {
            this.lienzo = lienzo;
            this.lista = lista;
            this.color = color;
            this.terminar = terminar;
        }
        @Override
        public void run(){
            //para cada vertice, cambia su color y lo dibuja
            for( Vertice v: lista)
            {
                v.setColor(color);
                if(!
                    
                    v.equals(lista.get(lista.size() -1))){ //establece nuevo color
                    try {
                        lienzo.repaint();
                        sleep(1000);
                    }catch (InterruptedException ex){
                        return;
                    }
                }
                if (terminar != null) {
                    SwingUtilities.invokeLater(terminar);
                }
            }
        }
    }

