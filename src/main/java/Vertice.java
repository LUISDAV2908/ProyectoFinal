package main.java;
import java.util.*;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;

public class Vertice {
    private String nombre;
    private LinkedList<NodoAdyac> adyacentes;
    private boolean esCalle;
    private Point2D origen;
    private Ellipse2D circulo;
    private Color color;
    private final static int diametro = 7;
    private final static int tamanoIcono = 30;
    private BufferedImage icono;
    private boolean visitado = false;

    public Vertice(){
        this(new Point2D.Double(0,0));
    }

    public Vertice(Point2D p){
        this(p, "");
    }

    public void setVisitado(boolean visitado) {
        this.visitado = visitado;
    }

    public boolean isVisitado() {
        return visitado;
    }
    public boolean getVisitado() {
        return visitado;
    }

    public Vertice(Point2D p, String nombre){
        double x = p.getX();
        double y = p.getY();
        origen = p;
        this.color = new Color(41,128,185);
        circulo = new Ellipse2D.Double(x-diametro/2, y-diametro/2, diametro, diametro);
        this.nombre = nombre;
        this.adyacentes = new LinkedList<>();
        
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setColor(Color color) {
        this.color = color;
    }
    public Color getColor() {
        return color;
    }
    public String getNombre() {
        return nombre;
    }

    public Ellipse2D getCirculo() {
        return circulo;
    }

    public void setEsCalle(boolean esCalle) {
        this.esCalle = esCalle;
    }

    public boolean getEsCalle() {
        return esCalle;
    }

    public void setCirculo(Ellipse2D circulo) {
        this.circulo = circulo;
    }

    public Point2D getOrigen(){
        return origen;
    }

    public void setOrigen(Point2D origen){
        this.origen = origen;
    }
    public int getRadio() {return diametro/2;}

    public Point2D getPosicion(){return origen;}

    public void setIcono(BufferedImage icono) {
        this.icono = icono;
    }

    public BufferedImage getIcono() {
        return icono;
    }

    public LinkedList<Vertice> getAdyacentes() {
        LinkedList<Vertice> vecinos = new LinkedList<>();
        for(NodoAdyac na : adyacentes){
            vecinos.add(na.getAdyacente());
        }
        return vecinos;
    }

    public LinkedList<NodoAdyac> getNodosAdyacentes(){
        return adyacentes;
    }

    public void dibujar(Graphics2D g2, boolean getDirigido, boolean mostrarCaminos, boolean mostrarNodos,boolean mostrarNodosCalle) {
        if (mostrarCaminos) {
            for (NodoAdyac na : adyacentes) {
                na.Dibujar(g2, getDirigido);
            }
        }
        if (!mostrarNodos) {
            return;
        }

        if(esCalle){
            if(!mostrarNodosCalle){
                return;
            }
        }

        int cx = (int) origen.getX();
        int cy = (int) origen.getY();

        if (icono != null) {
            int half = tamanoIcono / 2;

            // Si está seleccionado como Origen (verde) o Destino (rojo), dibuja un aro indicador detrás del icono
            if (color.equals(Color.RED) || color.equals(new Color(0, 190, 35))) {
                g2.setColor(color);
                g2.fillOval(cx - half - 4, cy - half - 4, tamanoIcono + 8, tamanoIcono + 8);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2f));
                g2.drawOval(cx - half - 4, cy - half - 4, tamanoIcono + 8, tamanoIcono + 8);
            }

            g2.drawImage(icono, cx - half, cy - half, tamanoIcono, tamanoIcono, null);

            if (nombre != null && !nombre.isEmpty()) {
                g2.setFont(new Font("SansSerif", Font.BOLD, 13));
                g2.setColor(Color.BLACK);
                g2.drawString(nombre, cx - half, cy + half + 14);
            }
        } else {
            // Respaldo: círculo tradicional si la facultad aún no tiene archivo de icono
            g2.setColor(color);
            g2.fill(circulo);
            g2.setPaint(Color.BLACK);
            g2.draw(circulo);
            if (nombre != null && !nombre.isEmpty()) {
                g2.setFont(new Font("SansSerif", Font.BOLD, 13));
                g2.drawString(nombre, cx - 5, cy + 5);
            }
        }
    }
    

    public void agregarAdyacente(Vertice vd){
        agregarAdyacente(vd, 1);
    }

    public void agregarAdyacente(Vertice vd, int peso){
        NodoAdyac na = new NodoAdyac(this, vd, peso);
        adyacentes.add(na);
    }
    
    
}
