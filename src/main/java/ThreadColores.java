package main.java;
import java.awt.*;
import java.util.*;


    public class ThreadColores extends Thread {

        private Lienzo lienzo;
        private ArrayList <Vertice> lista;
        private Color color = Color.GREEN; //color actual

        public ThreadColores(Lienzo lienzo, ArrayList <Vertice> lista, Color color)
        {
            this.lienzo = lienzo;
            this.lista = lista;
            this.color = color;
        }

        public void run(){
            //para cada vertice, cambia su color y lo dibuja
            for( Vertice v: lista)
            {
                v.setColor(color); //establece nuevo color
                try {
                    /* Repinta los vertices del lienzo
                     * uno a uno cambiando el color
                     * a intervalos de 1 segundos. El metodo
                     * repaint() llama automaticamente
                     * al m�todo paintComponent del lienzo
                     * el cual est� sobreescrito
                     */
                    lienzo.repaint();
                    sleep(1000);
                }catch (InterruptedException ex){
                    return;
                }
            }
        }
    }

