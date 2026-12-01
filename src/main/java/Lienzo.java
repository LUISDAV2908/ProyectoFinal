package main.java;
import java.awt.*;
import java.awt.geom.*;
import javax.swing.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.net.URL;
import javax.imageio.ImageIO;



public class Lienzo extends JPanel{
    private Ellipse2D actual;
    private Vertice vo, vd;
    private Grafo grafo;
    private JLabel listaVertices;
    private GrafoVista vista;
    private BufferedImage fondo;
    private BufferedImage fondoEscalado;
    private int escaladoW = -1, escaladoH = -1;

    public Lienzo(Grafo g1, GrafoVista vista){
        grafo = g1;
        this.vista = vista;
        try {//Cargar el icono de la ventana
            URL urlLocal = Lienzo.class.getResource("/main/resources/images.png");
            if (urlLocal != null) {
                BufferedImage img = ImageIO.read(urlLocal);
                if (img != null) {
                    vista.setIconImage(img);
                }
            }
        }catch (Exception e) {
            System.out.println("Error al cargar el icono: " + e.getMessage());
        }
        
        try {//Carga el fondo del lienzo imagen de CU BUAP
            URL urlfondo = Lienzo.class.getResource("/main/resources/fondo.png");
            if (urlfondo != null) {
                this.fondo = ImageIO.read(urlfondo);
            } else {
                System.out.println("No se encontró /main/resources/fondo.png");
            }
        } catch (Exception e) {
            System.out.println("Error al cargar el fondo: " + e.getMessage());
        }
       
        
        vo = vd = null;
        setLayout(null);
        this.listaVertices = new JLabel();
        listaVertices.setFont(new Font("SansSerif", Font.PLAIN, 12));
        listaVertices.setVerticalAlignment(SwingConstants.BOTTOM);   // el texto se pega al borde inferior
        this.add(listaVertices);

        final int ANCHO = 250, ALTO = 160, MARGEN = 10;
        addComponentListener(new ComponentAdapter(){
            public void componentResized(ComponentEvent e){
                listaVertices.setBounds(getWidth() - ANCHO - MARGEN,
                        getHeight() - ALTO - MARGEN,
                        ANCHO, ALTO);
            }
        });
        actualizarLista();
        addComponentListener(new ComponentAdapter(){
            public void componentResized(ComponentEvent e){
                listaVertices.setBounds(getWidth() - ANCHO - MARGEN,
                        getHeight() - ALTO - MARGEN,
                        ANCHO, ALTO);
                repaint();   // repinta todo el lienzo con el tamaño nuevo
            }
        });
        addMouseListener(new MouseAdapter(){
            public void mouseClicked(MouseEvent evento){
                if(vista.hilo != null && vista.hilo.isAlive()){
                    return;
                }
                Point2D x = evento.getPoint();
                if(grafo.getVertice(x) == null){
                    String nombre = JOptionPane.showInputDialog(null, "Ingrese el nombre del vertice: ", "Nuevo Vertice", JOptionPane.QUESTION_MESSAGE);
                    if(nombre != null && !nombre.trim().isEmpty()){
                        grafo.agregarVertice(x, nombre.trim());
                    }else{
                        grafo.agregarVertice(x);
                    }
                    
                }
                actualizarLista();
                repaint();

            }

            public void mousePressed(MouseEvent evento){
                Point2D x = evento.getPoint();
                vo = grafo.getVertice(x);
            }

            public void mouseReleased(MouseEvent evento){
                if(vista.hilo != null && vista.hilo.isAlive()){
                    return;
                }
                Point2D x = evento.getPoint();
                vd = grafo.getVertice(x);
                if(vd!=null && vo!=null && !vo.equals(vd)){
                    String InPeso = JOptionPane.showInputDialog(null,"Costo de la arista (" + vo.getNombre() + " => " + vd.getNombre() + "):", "1");
                    int peso = 1;
                    if(InPeso != null && !InPeso.trim().isEmpty()){
                        try{
                            peso = Integer.parseInt(InPeso.trim());

                        }catch(NumberFormatException e){
                            peso = 1;
                        }
                    }
                    grafo.agregarAdyacente(vo,vd,peso);
                    grafo.ImprimirListAdyac();
                    vista.actualizarAdyacencia();
                }
                repaint();
            }
        });
        
        addMouseMotionListener(new MouseMotionAdapter(){

            public void mouseMoved(MouseEvent evento){
                if(grafo.getVertice(evento.getPoint())== null){
                    setCursor(Cursor.getDefaultCursor());
                }else {
                    setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                }
            }
        });
    }
    @Override
    public void paintComponent(Graphics g){
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D)g;

        prepararFondo();
        if(fondoEscalado != null){
            g2.drawImage(fondoEscalado, 0, 0, null);
        }

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        grafo.dibujar(g2, listaVertices);
    }
    private void prepararFondo(){//Intenta escalar el fondo para que cubra todo el lienzo y le pone un velo blanco
        int w = getWidth(), h = getHeight();
        if(fondo == null || w <= 0 || h <= 0) return;
        if(fondoEscalado != null && w == escaladoW && h == escaladoH) return;   // ya está listo

        double escala = Math.min(w / (double) fondo.getWidth(), h / (double) fondo.getHeight());
        int iw = (int) Math.ceil(fondo.getWidth() * escala);
        int ih = (int) Math.ceil(fondo.getHeight() * escala);

        BufferedImage esc = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D gi = esc.createGraphics();
        gi.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        gi.drawImage(fondo, (w - iw) / 2, (h - ih) / 2, iw, ih, null);   // cubre todo y recorta lo que sobre
        gi.setColor(new Color(255, 255, 255, 110));                      // velo blanco
        gi.fillRect(0, 0, w, h);
        gi.dispose();

        fondoEscalado = esc;
        escaladoW = w;
        escaladoH = h;
    }
    private Point2D calcularPuntoEnBorde(Point2D centro, Point2D destino, double radio) {
        double dx = destino.getX() - centro.getX();
        double dy = destino.getY() - centro.getY();
        double distancia = Math.sqrt(dx * dx + dy * dy);

        // Normalizar el vector y escalarlo al radio
        double escala = radio / distancia;
        double xBorde = centro.getX() + dx * escala;
        double yBorde = centro.getY() + dy * escala;

        return new Point2D.Double(xBorde, yBorde);
    }

    public void limpiar(){
        if(grafo != null){
            grafo.getVertices().clear();
        }
        actualizarLista();
        repaint();
        System.out.println(" -> GUI has been cleaned");
    }
    public void actualizarLista(){
        String texto = grafo.textoListaAdyacencia();
        texto = texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")   // por si un nombre trae símbolos
                .replace("\n", "<br>");                                            // JLabel necesita HTML para varias líneas
        listaVertices.setText("<html>" + texto + "</html>");
    }
}
