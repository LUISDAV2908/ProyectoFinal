import java.awt.*;
import java.awt.geom.*;
import javax.swing.*;
import java.awt.event.*;
public class Lienzo extends JPanel{
    private Ellipse2D actual;
    private Vertice vo, vd;
    private Grafo grafo;
    private JLabel listaVertices;
    private GrafoVista vista;

    public Lienzo(Grafo g1, GrafoVista vista){
        grafo = g1;
        this.vista = vista;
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

    public void paintComponent(Graphics g){
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D)g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        setBackground(Color.WHITE);
        grafo.dibujar(g2, listaVertices);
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
