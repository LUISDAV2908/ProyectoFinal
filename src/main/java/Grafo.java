package main.java;
import java.awt.*;
import java.awt.geom.*;
import javax.swing.*;
import java.util.*;
import java.util.Queue;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.*;
import java.util.List;

public class Grafo {
    private boolean dirigido;
    private int[] distancias = new int[0];
    private int costoCamino;
    public ArrayList<Vertice> vertices;

    public Grafo(){
        this(true);
        
    }

    public Grafo(boolean dirigido){
        vertices = new ArrayList<>();
        this.dirigido=dirigido;

    }

    public boolean getDirigido(){
        return dirigido;
    }

    public void setDirigido(boolean dirigido){
        this.dirigido = dirigido;

        if(!dirigido){
            convertirANoDirigido();
        }
    }

    private void convertirANoDirigido(){//este sera necesario juan??
        for(int i = 0; i<vertices.size();i++){
            Vertice origen = vertices.get(i);
            LinkedList<NodoAdyac> copynodos = new LinkedList<>(origen.getNodosAdyacentes());

            for(NodoAdyac na : copynodos){
                Vertice Destino = na.getAdyacente();
                int peso = na.getPeso();


                boolean regreso = false;
                for(NodoAdyac nadest : Destino.getNodosAdyacentes()){
                    if(nadest.getAdyacente() == origen){
                        regreso = true;
                        break;

                    }
                }
                if(!regreso){
                    Destino.agregarAdyacente(origen, peso);
                }
            }
        }
    }


    public void agregarVertice(Point2D p) {
        Vertice vertice = new Vertice(p);
        vertices.add(vertice);
        vertice.setNombre(vertices.indexOf(vertice) + "");
    }

    public Vertice getVertice(Point2D p){
        for(Vertice v: vertices){
            if(v.getCirculo().contains(p))return v;
        }
        return null;
    }
    public ArrayList<Vertice> getVertices(){
        return vertices;
    }

    public void agregarVertice(Point2D p, String nombre){
        Vertice vertice = new Vertice(p, nombre);
        vertices.add(vertice);
        vertice.setNombre(nombre);
    }
    public void eliminarVertice(String v){
        Vertice Ex = buscarNombre(v);
        if(Ex == null) return;
        for(Vertice t : vertices){
            LinkedList<NodoAdyac> listaNodos = t.getNodosAdyacentes();
            LinkedList<NodoAdyac> PEliminar = new LinkedList<>();

            for(NodoAdyac na : listaNodos){
                if(na.getAdyacente() != null && na.getAdyacente().equals(Ex)){
                    PEliminar.add(na);
                }
            }
            listaNodos.removeAll(PEliminar);

        }
        vertices.remove(Ex);
    }
    public Vertice buscarNombre(String nombre){
        for(Vertice v : vertices){
            if(v.getNombre().equals(nombre)){
                return v;
            }
        }
        return null;
    }

    public void agregarAdyacente(Vertice vo, Vertice vd){
        vo.agregarAdyacente(vd,1);
    }

    public void agregarAdyacente(Vertice vo, Vertice vd, int costo){
        if(dirigido == true){
            vo.agregarAdyacente(vd, costo);
        }else{
            vo.agregarAdyacente(vd, costo);
            vd.agregarAdyacente(vo, costo);
        }
    }

    public String verAdyacencia(String nombre){
        Vertice temp = buscarNombre(nombre);
        if(temp == null) return "";
        String adyacentes = "";
        for(Vertice vecino : temp.getAdyacentes()){
            adyacentes += vecino.getNombre() + " ";
        }
        return adyacentes;
    }


    public void reiniciarVisitados(){
        for(Vertice v : vertices){
            v.setVisitado(false);
        }
    }

    public void dibujar(Graphics2D g2, boolean mostrarCaminos, boolean mostrarNodos){
        dibujar(g2,mostrarCaminos,mostrarNodos,false);
    }

    public void dibujar(Graphics2D g2, boolean mostrarCaminos, boolean mostrarNodos, boolean mostrarNodosCalle) {
        if(mostrarCaminos) {
            for(Vertice v : vertices){
                for(NodoAdyac na : v.getNodosAdyacentes()){
                    na.Dibujar(g2, dirigido);
                }
            }
        }
        if(mostrarNodos){
            for(Vertice v: vertices){
                v.dibujar(g2, dirigido, false, true,mostrarNodosCalle);
            }
        }
        
    }
    
    public ArrayList<NodoAdyac> Dijkstra(String vo, String vd){
        reiniciarVisitados();
        Vertice inicio = buscarNombre(vo);
        Vertice fin = buscarNombre(vd);
        if(inicio == null || fin == null) return null;

        int n = vertices.size();
        int iFin = vertices.indexOf(fin);
        int[] dist = new int[n];
        NodoAdyac[] previo = new NodoAdyac[n];
        Arrays.fill(dist, Integer.MAX_VALUE);
        dist[vertices.indexOf(inicio)] = 0;

        for(int i = 0; i < n; i++){
            int u = -1;
            for(int j = 0; j < n; j++){
                if(!vertices.get(j).getVisitado() && dist[j] != Integer.MAX_VALUE
                        && (u == -1 || dist[j] < dist[u])){
                    u = j;
                }
            }
            if(u == -1) break;

            Vertice vu = vertices.get(u);
            vu.setVisitado(true);
            if(u == iFin) break;

            for(NodoAdyac na : vu.getNodosAdyacentes()){
                Vertice w = na.getAdyacente();
                if(w.getVisitado()) continue;
                int iw = vertices.indexOf(w);
                int nueva = dist[u] + na.getPeso();
                if(nueva < dist[iw]){
                    dist[iw] = nueva;
                    previo[iw] = na;
                }
            }
        }

        ArrayList<NodoAdyac> camino = new ArrayList<>();
        if(dist[iFin] == Integer.MAX_VALUE){
            costoCamino = -1;
            return camino;
        }
        costoCamino = dist[iFin];

        Vertice actual = fin;
        while(actual != inicio){    
            NodoAdyac na = previo[vertices.indexOf(actual)];
            if(na == null){
                costoCamino = -1; return new ArrayList<>();
            }
            camino.add(0, na);
            actual = na.getOrigen();
        }
        return camino;
    }
    public int getCostoCamino(){
        return costoCamino;
    }
    public int getDistancia(Vertice v){
        int i = vertices.indexOf(v);
        if(i < 0 || i >= distancias.length || distancias[i] == Integer.MAX_VALUE) return -1;
        return distancias[i];
    }
}