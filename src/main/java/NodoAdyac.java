package main.java;
import java.awt.*;
import java.awt.geom.*;

public class NodoAdyac {
    private Vertice origen;
    private Vertice adyacente;
    private int peso;
    private Line2D arista;
    private Color color;
    private boolean EsPunteada = false;

    public NodoAdyac(Vertice Vo, Vertice Vd, int peso){
        this.origen=Vo;
        this.adyacente = Vd;
        this.peso = peso;
        this.color = Color.BLACK;
        this.arista = new Line2D.Double(Vo.getOrigen(), Vd.getOrigen());
    }

    public NodoAdyac(Vertice Vo, Vertice Vd){
        this(Vo, Vd, 1);
    }
    private Line2D calcularArista(){
        Point2D c1 = origen.getOrigen();
        Point2D c2 = adyacente.getOrigen();

        double dx = c2.getX() - c1.getX();
        double dy = c2.getY() - c1.getY();
        double distancia = Math.hypot(dx, dy);

        if(distancia == 0){
            return new Line2D.Double(c1, c2);
        }

        double ux = dx / distancia;
        double uy = dy / distancia;

        return new Line2D.Double(
                c1.getX() + ux * origen.getRadio(),
                c1.getY() + uy * origen.getRadio(),
                c2.getX() - ux * adyacente.getRadio(),
                c2.getY() - uy * adyacente.getRadio()
        );
    }
    private void dibujarFlecha(Graphics2D g2, Line2D linea){
        double tamano = 8; // largo de la flecha
        double abertura = Math.toRadians(25); // como las alas digamos

        double x1 = linea.getX1(), y1 = linea.getY1();
        double x2 = linea.getX2(), y2 = linea.getY2();

        // angulo de la línea (de origen a destino)
        double angulo = Math.atan2(y2 - y1, x2 - x1);

        // Dos puntos hacia atras desde la punta
        double xa = x2 - tamano * Math.cos(angulo - abertura);
        double ya = y2 - tamano * Math.sin(angulo - abertura);
        double xb = x2 - tamano * Math.cos(angulo + abertura);
        double yb = y2 - tamano * Math.sin(angulo + abertura);

        Path2D flecha = new Path2D.Double();
        flecha.moveTo(x2, y2);   // punta, en el borde del círculo destino
        flecha.lineTo(xa, ya);
        flecha.lineTo(xb, yb);
        flecha.closePath();
        g2.fill(flecha);
    }
    public Vertice getAdyacente(){
        return adyacente;
    }

    public void setOrigen(Vertice origen){
        this.origen = origen;
    }

    public Vertice getOrigen(){
        return origen;
    }
    
    public int getPeso(){
        return peso;
    }

    public void setPeso(int peso){
        this.peso = peso;
    }

    public Color getColor(){
        return color;
    }

    public void setColor(Color color){
        this.color = color;
    }

    public void setEsPunteada(boolean EsPunteada){
        this.EsPunteada = EsPunteada;
    }

    public boolean getEsPunteada(){
        return EsPunteada;
    }

    public void Dibujar(Graphics2D g2, boolean getDirigido){
        Line2D arista = calcularArista();
        Paint antiguoPincel = g2.getPaint();
        Stroke antiguoTrazo = g2.getStroke();
        g2.setPaint(color);
        g2.setStroke(new BasicStroke(2.0f));
        if(getEsPunteada()){
            g2.setPaint(Color.RED);
            float[] punteado = {5.0f, 5.0f};
            g2.setStroke(new BasicStroke(1.0f, BasicStroke.CAP_BUTT,BasicStroke.JOIN_MITER,10.0f,punteado,0.0f));
        }else {
            g2.setPaint(color);
            g2.setStroke(new BasicStroke(2.0f));
        }
        g2.draw(arista);
        
        if(getDirigido){
            dibujarFlecha(g2, arista);
        }
        g2.setPaint(Color.BLACK);

        double xMedio = (arista.getX1() + arista.getX2()) / 2.0;
        double yMedio = (arista.getY1() + arista.getY2()) / 2.0;

        /*g2.setPaint(Color.RED);
        g2.drawString(String.valueOf(peso), (int)xMedio, (int)yMedio);*/
        g2.setPaint(antiguoPincel);
        g2.setStroke(antiguoTrazo);
    }

    public void Dibujar(Graphics2D g2){
        Dibujar(g2,true);
    }
}
