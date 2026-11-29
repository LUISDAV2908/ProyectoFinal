package main.java;
import java.awt.*;
import java.awt.geom.*;
import javax.swing.*;
import java.util.*;
import java.util.Queue;

public class Grafo {
    private boolean dirigido;
    private int PesoAEM;
    private int[] distancias = new int[0];
    private int costoCamino;
    public ArrayList<Vertice> vertices;
    public LinkedList<Vertice> BFS;
    public LinkedList<Vertice> DFS;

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

    public void setPesoAEM(int p){
        this.PesoAEM = p;
    }

    public int getPesoAEM(){
        return PesoAEM;
    }

    public void setDirigido(boolean dirigido){
        this.dirigido = dirigido;

        if(!dirigido){
            convertirANoDirigido();
        }
    }

    private void convertirANoDirigido(){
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
    public String textoListaAdyacencia(){
        StringBuilder sb = new StringBuilder();
        for(Vertice v : vertices){
            sb.append("[").append(v.getNombre()).append("] -->");
            for(NodoAdyac n : v.getNodosAdyacentes()){
                sb.append(" ").append(n.getAdyacente().getNombre())
                        .append("(").append(n.getPeso()).append(")");   // el número entre paréntesis es el peso
            }
            sb.append("\n");
        }
        return sb.toString();
    }
    public String mostrarVertices(){
        String cad = " ";
        for(Vertice v: vertices){
            cad += v.getNombre()+ ", ";
        }
        return cad;
    }

    public void reiniciarVisitados(){
        for(Vertice v : vertices){
            v.resetVisitado();
        }
    }

    public void dibujar(Graphics2D g2, JLabel l){
        for(Vertice v: vertices ){
            v.dibujar(g2,this.dirigido);
            
        }

    }

    public void ImprimirListAdyac(){//Imprime en consola
        System.out.println("-------Lista de adyacencia------");
        for(Vertice v: vertices){
            System.out.print("[" + v.getNombre() + "] -->");
            for(NodoAdyac n: v.getNodosAdyacentes()){
                System.out.print(n.getAdyacente().getNombre() + "(peso: " + n.getPeso() + ") ");
            }
            System.out.println();

        }
        System.out.println("--------\n");
    }
    public ArrayList<Vertice> DFS(String vi) {
        reiniciarVisitados();
        Vertice origen = buscarNombre(vi);
        if (origen == null) return null;

        ArrayList<Vertice> recorrido = new ArrayList<>();
        Stack<Vertice> pila = new Stack<>();
        pila.push(origen);

        while (!pila.isEmpty()) {
            Vertice actual = pila.pop();
            if (!actual.getVisitado()) {
                actual.setVisitado();
                recorrido.add(actual);

                // Se meten al revés para que el primer vecino sea el primero en salir
                Iterator<Vertice> it = actual.getAdyacentes().descendingIterator();
                while (it.hasNext()) {
                    Vertice vecino = it.next();
                    if (!vecino.getVisitado()) {
                        pila.push(vecino);
                    }
                }
            }
        }
        return recorrido;
    }

    public ArrayList<Vertice> BFS(String vi) {
        reiniciarVisitados();
        Vertice origen = buscarNombre(vi);
        if (origen == null) return null;

        ArrayList<Vertice> recorrido = new ArrayList<>();
        Queue<Vertice> cola = new ArrayDeque<>();
        origen.setVisitado();
        cola.add(origen);

        while (!cola.isEmpty()) {
            Vertice actual = cola.poll();
            recorrido.add(actual);

            for (Vertice vecino : actual.getAdyacentes()) {
                if (!vecino.getVisitado()) {
                    vecino.setVisitado();   // se marca al encolar para no duplicar
                    cola.add(vecino);
                }
            }
        }
        return recorrido;
    }

    public ArrayList<NodoAdyac> Prim(String vo){
        reiniciarVisitados();

        ArrayList<Vertice> visitados = new ArrayList<>();
        ArrayList<NodoAdyac> Adyacentes = new ArrayList<>();
        int costo_Final = 0;

        if(dirigido == false){
            Vertice inicio = buscarNombre(vo);
            if(inicio == null)return null;
            inicio.setVisitado();
            visitados.add(inicio);
            while(visitados.size()<vertices.size()){
                NodoAdyac AristaMejor = null;
                int menorPeso = Integer.MAX_VALUE;
                for(Vertice v : visitados){
                    for(NodoAdyac nodo : v.getNodosAdyacentes()){
                        if(!nodo.getAdyacente().getVisitado() && nodo.getPeso() < menorPeso){
                            menorPeso = nodo.getPeso();
                            AristaMejor = nodo;
                        }
                    }
                }
                if(AristaMejor == null)break;
                Vertice Destino = AristaMejor.getAdyacente();
                Destino.setVisitado();
                visitados.add(Destino);
                Adyacentes.add(AristaMejor);
                costo_Final += menorPeso;
            }
            setPesoAEM(costo_Final);
            return Adyacentes;
        }else{
            return null;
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
            vu.setVisitado();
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