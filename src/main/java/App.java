package main.java;

import javax.swing.*;
import javax.swing.event.MouseInputListener;

public class App {
    

 
    public static void main(String[] args) {
        try{
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        }catch(Exception ignored){}
        Grafo g = new Grafo();
        GrafoVista frame = new GrafoVista(g);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }

}

