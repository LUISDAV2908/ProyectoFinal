import java.awt.*;
import java.awt.event.*;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.net.URL;
import java.util.ArrayList;

public class GrafoVista extends JFrame{
    private JPanel pInformacion, Pletrero, PRecorridosAlgoritmo,pSuperior;
    private Lienzo lienzo;
    private JButton btLimpiar, btInfo, btDFS, btBFS, btEliminar, btPrim,btcambiarPeso, btDijkstra;
    private JLabel lbetiqueta;
    private TextField txtInfo;
    private Grafo grafo;
    private JCheckBox chkDirigido;
    ThreadColores hilo;


    public GrafoVista(Grafo grafo){
        super("Editor de Grafos");
        setLocation(100,100);
        setLayout(new BorderLayout(2,2));
        this.grafo= grafo;
        lienzo = new Lienzo(this.grafo,this);
        lienzo.setPreferredSize(new Dimension(600,500));
        initComponentes();
        pack();

        try {
            URL urlLocal = ClassLoader.getSystemResource("images.png");
            if (urlLocal != null) {
                Image imagenLocal = ImageIO.read(urlLocal);
                setIconImage(imagenLocal);
            } else {
                System.out.println("No se encontró el archivo de icono en la ruta especificada.");
            }
        } catch (Exception e) {
            System.out.println("Error al cargar el icono: " + e.getMessage());
        }
    }

    private void  initComponentes(){
        pInformacion = new JPanel();
	    Pletrero = new JPanel();
        PRecorridosAlgoritmo = new JPanel();
            lbetiqueta = new JLabel ("Agrega vertices dando clic en cualquier punto para iniciar el grafo");
            btLimpiar = new JButton("Limpiar");
            btLimpiar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                    grafo.getVertices().clear();
                    lienzo.limpiar();
                    actualizarAdyacencia();
                    txtInfo.setText(" ");
            }});

            btInfo = new JButton("Lista vertices");
            btInfo.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                txtInfo.setText(grafo.mostrarVertices());
            }});

            btDFS = new JButton("DFS");
            btDFS.addActionListener(new ActionListener() {

            public void actionPerformed(ActionEvent e) {
                if(grafo.getVertices().isEmpty()){
                JOptionPane.showMessageDialog(null,"DFS: El grafo se encuentra vacio.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
                }
                for(Vertice v : grafo.getVertices()){ // Regresar las lineas por default
                    for(NodoAdyac na : v.getNodosAdyacentes()){
                        na.setEsPunteada(false);
                        na.setColor(Color.BLACK);
                    }

                }
                lienzo.repaint();
                String Vi = JOptionPane.showInputDialog(null,"Ingresa el nodo con el que quieres iniciar: ","DFS",JOptionPane.QUESTION_MESSAGE);
                if(Vi != null && !Vi.trim().isEmpty()){
                    String nombreVi = Vi.trim();

                    if(grafo.buscarNombre(nombreVi) == null){
                        JOptionPane.showMessageDialog(null, "El nodo no existe","AVISO",JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    ArrayList<Vertice> resultDFS = grafo.DFS(nombreVi);
                    if(resultDFS != null && !resultDFS.isEmpty()){
                        colorear(resultDFS, Color.GREEN);
                        StringBuilder recorrido = new StringBuilder();
                        for(int i = 0; i<resultDFS.size(); i++){
                            recorrido.append(resultDFS.get(i).getNombre());
                            if(i < resultDFS.size()-1){
                                recorrido.append(" ->");
                            }
                        }
                        String msg = "Recorrido DFS \n\n" + recorrido; 
                        JOptionPane.showMessageDialog(null, recorrido, "DFS",JOptionPane.INFORMATION_MESSAGE);
                    }
                }
                    
                
                
            }});

            btBFS = new JButton("BFS");
            btBFS.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if(grafo.getVertices().isEmpty()){
                    JOptionPane.showMessageDialog(null,"BFS: El grafo se encuentra vacio.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                for(Vertice v : grafo.getVertices()){ // Regresar las lineas por default
                    for(NodoAdyac na : v.getNodosAdyacentes()){
                        na.setEsPunteada(false);
                        na.setColor(Color.BLACK);
                    }

                }
                lienzo.repaint();
                String Vi = JOptionPane.showInputDialog(null,"Ingresa el nodo con el que quieres iniciar: ","DFS",JOptionPane.QUESTION_MESSAGE);
                if(Vi != null && !Vi.trim().isEmpty()){
                    String nombreVi = Vi.trim();

                    if(grafo.buscarNombre(nombreVi) == null){
                        JOptionPane.showMessageDialog(null, "El nodo no existe","AVISO",JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    ArrayList<Vertice> resultBFS = grafo.BFS(nombreVi);
                    if(resultBFS != null && !resultBFS.isEmpty()){
                        colorear(resultBFS, Color.GREEN);
                        StringBuilder recorrido = new StringBuilder();
                        for(int i = 0; i<resultBFS.size(); i++){
                            recorrido.append(resultBFS.get(i).getNombre());
                            if(i < resultBFS.size()-1){
                                recorrido.append(" ->");
                            }
                        }
                        String msg = "Recorrido BFS \n\n" + recorrido; 
                        JOptionPane.showMessageDialog(null, recorrido, "BFS",JOptionPane.INFORMATION_MESSAGE);
                    }
                }
                
            }});

            btEliminar = new JButton("Eliminar Vertice");
            btEliminar.addActionListener(new ActionListener(){
                public void actionPerformed(ActionEvent e) {
                    String nombre = JOptionPane.showInputDialog(null,"Ingrese el nombre del vertice a eliminar:","Eliminar Vertice", JOptionPane.QUESTION_MESSAGE);
                if(nombre != null && !nombre.trim().equals("")){
                    Vertice v = grafo.buscarNombre(nombre.trim());
                    if(v != null){
                        if(hilo != null && hilo.isAlive()){
                            hilo.interrupt();
                        }
                        grafo.eliminarVertice(nombre.trim());
                        grafo.ImprimirListAdyac();
                        txtInfo.setText("Vertice " + nombre + " eliminado");
                        actualizarAdyacencia();
                        lienzo.repaint();
                    } else {
                        JOptionPane.showMessageDialog(null, "El vertice '" + nombre + "' no existe.");
                    }
                }
            }});

            chkDirigido = new JCheckBox("Dirigido", true);
            chkDirigido.addActionListener(new ActionListener(){
                public void actionPerformed(ActionEvent e){
                    if(!grafo.getVertices().isEmpty()){
                        int opcion = JOptionPane.showConfirmDialog(null, "Para cambiar el tipo de grafo se deben limpiar las aristas y vertices actuales. \n¿Deseas limpiar el lienzo?", "Cambiar Tipo grafo", JOptionPane.YES_NO_CANCEL_OPTION,JOptionPane.WARNING_MESSAGE);
                        boolean res = (opcion == JOptionPane.YES_OPTION);
                        if(res){
                            boolean IsDirigido = chkDirigido.isSelected();
                            grafo.getVertices().clear();
                            grafo.setDirigido(IsDirigido);
                            if(hilo != null && hilo.isAlive()){
                                hilo.interrupt();
                            }
                            lienzo.limpiar();
                            txtInfo.setText("Grafo Reiniciado como " + (IsDirigido ? "Dirigido" : "No dirigido"));

                        }else{
                            chkDirigido.setSelected(grafo.getDirigido());
                        }
                    }else{
                        grafo.setDirigido(chkDirigido.isSelected());
                    }
                }
            });

            btPrim = new JButton("AEM por Prim");
            btPrim.addActionListener(new ActionListener(){
                public void actionPerformed(ActionEvent e){
                    if(grafo.getVertices().isEmpty()){
                        JOptionPane.showMessageDialog(null,"EL GRAFO ESTA VACIO", "Aviso",JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    String getName = grafo.getVertices().getFirst().getNombre();
                    String Vo = JOptionPane.showInputDialog(null, "Ingresa el vertice con el que quieres iniciar: ", getName);
                    if(Vo!=null && !Vo.trim().isEmpty()){
                        if(grafo.getDirigido()){
                            JOptionPane.showMessageDialog(null,"El algortimo de prim solo funciona cuando el grafo es no dirigido.", "Error", JOptionPane.ERROR_MESSAGE);
                            
                        }else{
                            for(Vertice v : grafo.getVertices()){
                                for(NodoAdyac na : v.getNodosAdyacentes()){
                                    na.setEsPunteada(true);
                                    na.setColor(Color.RED);
                                }

                            }

                            ArrayList <NodoAdyac> AEM = grafo.Prim(Vo.trim());
                            if(AEM == null){
                                JOptionPane.showMessageDialog(null, "El vertice '" + Vo + "' no existe.", "Aviso", JOptionPane.ERROR_MESSAGE);

                            } else {
                                ArrayList<Vertice> verticesAEM = new ArrayList<>();
                                for (NodoAdyac na : AEM) {  
                                    if (!verticesAEM.contains(na.getOrigen())) verticesAEM.add(na.getOrigen());
                                    if (!verticesAEM.contains(na.getAdyacente())) verticesAEM.add(na.getAdyacente());
                            }
                                StringBuilder ListAdyac = new StringBuilder();
                                for(NodoAdyac v : AEM){
                                    v.setEsPunteada(false);
                                    v.setColor(Color.YELLOW);
                                    Vertice Origen = v.getOrigen();
                                    Vertice destino = v.getAdyacente();

                                    ListAdyac.append("{").append(Origen.getNombre()).append(",")
                                    .append(destino.getNombre()).append("}").append(" ,");

                                    for(NodoAdyac nodo : destino.getNodosAdyacentes()){
                                        if(nodo.getAdyacente() == Origen){
                                            nodo.setEsPunteada(false);
                                            nodo.setColor(Color.YELLOW);
                                        }
                                    }
                                }
                                if(ListAdyac.length() > 2){
                                    ListAdyac.setLength(ListAdyac.length()-2);
                                }
                                colorear(verticesAEM, Color.ORANGE);
                                lienzo.repaint();

                                String msg = "Arbol de Expansion Minima \n\n" + "Aristas seleccionadas: " + ListAdyac.toString() + 
                                "\n Costo total AEM: " + grafo.getPesoAEM();
                                JOptionPane.showMessageDialog(null, msg, "AEM PRIM", JOptionPane.INFORMATION_MESSAGE);
                            }

                            
                        }
                    }else{
                        JOptionPane.showMessageDialog(null,"EL NODO NO EXISTE","ERROR",JOptionPane.ERROR_MESSAGE);
                    }

                }
            });

            btcambiarPeso = new JButton("Cambiar Arista");
            btcambiarPeso.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e){
                    String vo = JOptionPane.showInputDialog(null, "Ingresa el vertice origen: ", "Vertice Origen",JOptionPane.QUESTION_MESSAGE);
                    String vd = JOptionPane.showInputDialog(null, "Ingresa el vertice destino: ", "Vertice Destino", JOptionPane.QUESTION_MESSAGE);
                    if(vo != null && vd != null && !vo.trim().isEmpty() && !vd.trim().isEmpty()){
                        String PesoStr = JOptionPane.showInputDialog(null, "Ingresa el nuevo peso de la arista que conecta '" + vo + "' con '" + vd + "':","Cambiar Peso Arista", JOptionPane.QUESTION_MESSAGE);
                        if(PesoStr != null && !PesoStr.trim().isEmpty()){
                            try {
                                int PesoNuevo = Integer.parseInt(PesoStr);
                                if(PesoNuevo <= 0){
                                    JOptionPane.showMessageDialog(null, "El peso debe ser positivo.","ERROR",JOptionPane.ERROR_MESSAGE);
                                    return;
                                }
                                if(grafo.buscarNombre(vo.trim()) != null && grafo.buscarNombre(vd.trim()) != null){
                                    boolean AristaEncontrada = false;
                                    for(NodoAdyac n : grafo.buscarNombre(vo.trim()).getNodosAdyacentes()){
                                        if(n.getAdyacente() == grafo.buscarNombre(vd.trim())){
                                            n.setPeso(PesoNuevo);
                                            AristaEncontrada = true;
                                            break;
                                        }
                                    }

                                    if(!grafo.getDirigido() && AristaEncontrada){
                                        for(NodoAdyac na : grafo.buscarNombre(vd.trim()).getNodosAdyacentes()){
                                            if(na.getAdyacente() == grafo.buscarNombre(vo.trim())){
                                                na.setPeso(PesoNuevo);
                                                break;
                                            }
                                        }
                                    }

                                    if(AristaEncontrada){
                                        lienzo.repaint();
                                        JOptionPane.showMessageDialog(null, "Peso actualizado correctamente", "EDICION EXITOSA", JOptionPane.INFORMATION_MESSAGE);
                                    } else {
                                        JOptionPane.showMessageDialog(null, "No existe una arista entre '" + vo + "' y '" + vd + "'.","Error", JOptionPane.ERROR_MESSAGE);
                                    }
                                }else {
                                    JOptionPane.showMessageDialog(null, "Uno o ambos vertices no existen. ","Error", JOptionPane.ERROR_MESSAGE);
                                }
                            } catch (NumberFormatException ex){
                                JOptionPane.showMessageDialog(null, "El peso debe ser un numero entero valido.", "ERROR",JOptionPane.ERROR_MESSAGE);
                            }
                        }
                    }
                }
            });

        btDijkstra = new JButton("Dijkstra");
        btDijkstra.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e){
                if(grafo.getVertices().isEmpty()){
                    JOptionPane.showMessageDialog(null, "El grafo esta vacio", "Aviso", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                String primero = grafo.getVertices().get(0).getNombre();
                String ultimo = grafo.getVertices().get(grafo.getVertices().size() - 1).getNombre();

                String Vo = JOptionPane.showInputDialog(null, "Ingresa el vertice origen: ", primero);
                if(Vo == null || Vo.trim().isEmpty()) return;
                String Vd = JOptionPane.showInputDialog(null, "Ingresa el vertice destino: ", ultimo);
                if(Vd == null || Vd.trim().isEmpty()) return;
                Vo = Vo.trim();
                Vd = Vd.trim();

                ArrayList<NodoAdyac> camino = grafo.Dijkstra(Vo, Vd);
                if(camino == null){
                    JOptionPane.showMessageDialog(null, "El vertice origen o destino no existe.", "Aviso", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                if(Vo.equals(Vd)){
                    JOptionPane.showMessageDialog(null, "El origen y el destino son el mismo vertice.", "Aviso", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }
                if(camino.isEmpty()){
                    JOptionPane.showMessageDialog(null, "No existe un camino de '" + Vo + "' a '" + Vd + "'.", "DIJKSTRA", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }

                for(Vertice v : grafo.getVertices()){
                    for(NodoAdyac na : v.getNodosAdyacentes()){
                        na.setEsPunteada(true);
                        na.setColor(Color.RED);
                    }
                }

                ArrayList<Vertice> verticesRuta = new ArrayList<>();
                verticesRuta.add(grafo.buscarNombre(Vo));
                StringBuilder ruta = new StringBuilder(Vo);

                for(NodoAdyac na : camino){
                    na.setEsPunteada(false);
                    na.setColor(Color.YELLOW);
                    verticesRuta.add(na.getAdyacente());
                    ruta.append(" -> ").append(na.getAdyacente().getNombre());

                    if(!grafo.getDirigido()){
                        for(NodoAdyac nodo : na.getAdyacente().getNodosAdyacentes()){
                            if(nodo.getAdyacente() == na.getOrigen()){
                                nodo.setEsPunteada(false);
                                nodo.setColor(Color.YELLOW);
                            }
                        }
                    }
                }

                colorear(verticesRuta, Color.ORANGE);
                lienzo.repaint();

                String msg = "Camino minimo de '" + Vo + "' a '" + Vd + "'\n\n"
                        + "Ruta: " + ruta + "\n"
                        + "Costo total: " + grafo.getCostoCamino();
                JOptionPane.showMessageDialog(null, msg, "DIJKSTRA", JOptionPane.INFORMATION_MESSAGE);
            }
        });


            txtInfo = new TextField("", 50);
            pInformacion.add(btcambiarPeso);         
            pInformacion.add(btLimpiar);
            pInformacion.add(btInfo);
            pInformacion.add(txtInfo);
            Pletrero.add(lbetiqueta);
            pInformacion.add(btEliminar);
            pInformacion.add(chkDirigido);
            PRecorridosAlgoritmo.add(btDFS);
            PRecorridosAlgoritmo.add(btBFS);
            PRecorridosAlgoritmo.add(btPrim);
            PRecorridosAlgoritmo.add(btDijkstra);
            pSuperior = new JPanel();
            pSuperior.setLayout(new BoxLayout(pSuperior, BoxLayout.Y_AXIS));
            Pletrero.setAlignmentX(Component.CENTER_ALIGNMENT);
            PRecorridosAlgoritmo.setAlignmentX(Component.CENTER_ALIGNMENT);
            pSuperior.add(Pletrero);
            pSuperior.add(PRecorridosAlgoritmo);
            add(pSuperior, BorderLayout.NORTH);
            add(lienzo,BorderLayout.CENTER );
            add(pInformacion, BorderLayout.SOUTH);
    }

    public void colorear(ArrayList<Vertice> algo, Color colorNodo){
        if(algo == null || algo.isEmpty()) return;

        if(hilo != null && hilo.isAlive()) hilo.interrupt();// detiene el recorrido anterior

        for(Vertice v : grafo.getVertices()){ // regresa todos a azul
            v.setColor(Color.BLUE);
        }
        lienzo.repaint();

        hilo = new ThreadColores(lienzo, algo, colorNodo);
        hilo.start();
    }
    public void actualizarAdyacencia(){
        lienzo.actualizarLista();
    }
}
