package main.java;
import java.awt.*;
import java.awt.geom.*;

public class NodoAdyac {
    private Vertice origen;
    private Vertice adyacente;
    private int peso;
    private Line2D arista;
    private Color color = new Color(140, 140, 140, 90);

    public NodoAdyac(Vertice Vo, Vertice Vd, int peso){
        this.origen=Vo;
        this.adyacente = Vd;
        this.peso = peso;
        this.color = new Color(140, 140, 140, 90);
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


    public void Dibujar(Graphics2D g2, boolean getDirigido){
        Line2D arista = calcularArista();
        Paint antiguoPincel = g2.getPaint();
        Stroke antiguoTrazo = g2.getStroke();
        g2.setPaint(color);
        g2.setStroke(new BasicStroke(2.0f));
        g2.draw(arista);
        
        g2.setPaint(Color.BLACK);
        g2.setPaint(antiguoPincel);
        g2.setStroke(antiguoTrazo);
    }

    public void Dibujar(Graphics2D g2){
        Dibujar(g2,true);
    }
}
