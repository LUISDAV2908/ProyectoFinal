package main.java;

import java.awt.*;
import java.awt.geom.*;
import javax.swing.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.net.URL;
import javax.imageio.ImageIO;

public class Lienzo extends JPanel {
    private Ellipse2D actual;
    private Vertice vo, vd;
    private Grafo grafo;
    private JLabel listaVertices;
    private GrafoVista vista;
    private BufferedImage fondo;

    // Cámara: sincroniza la imagen original (1851x1395) con los nodos del JSON
    private double zoom = 1.0;
    private double camX = 0;
    private double camY = 0;
    private boolean vistaInicializada = false;
    private Point ultimoPuntoArrastre = null;

    private boolean mostrarCaminos = true;
    private boolean mostrarNodos = true;

    public Lienzo(Grafo g1, GrafoVista vista) {
        this.grafo = g1;
        this.vista = vista;

        try {
            URL urlLocal = Lienzo.class.getResource("/main/resources/images.png");
            if (urlLocal != null) {
                BufferedImage img = ImageIO.read(urlLocal);
                if (img != null) {
                    vista.setIconImage(img);
                }
            }
        } catch (Exception e) {
            System.out.println("Error al cargar el icono: " + e.getMessage());
        }

        try {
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
        setFocusable(true);
        setBackground(new Color(235, 240, 237));

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                if (!vistaInicializada) {
                    ajustarMapaAlLienzo();
                }
                repaint();
            }
        });

        // Tecla 'R' para centrar y ajustar el mapa completo
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_R) {
                    ajustarMapaAlLienzo();
                    repaint();
                }
            }
        });

        // Zoom con la rueda del mouse centrado en el cursor
        addMouseWheelListener(e -> {
            if (fondo == null) return;
            double factor = (e.getWheelRotation() < 0) ? 1.15 : (1.0 / 1.15);
            double zoomMinimo = Math.min(getWidth() / (double) fondo.getWidth(),
                                         getHeight() / (double) fondo.getHeight()) * 0.8;
            double nuevoZoom = Math.max(zoomMinimo, Math.min(zoom * factor, 5.0));

            double imgX = (e.getX() - camX) / zoom;
            double imgY = (e.getY() - camY) / zoom;

            zoom = nuevoZoom;
            camX = e.getX() - imgX * zoom;
            camY = e.getY() - imgY * zoom;
            repaint();
        });

        MouseAdapter mouseMapa = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                ultimoPuntoArrastre = e.getPoint();
                setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (ultimoPuntoArrastre != null) {
                    camX += e.getX() - ultimoPuntoArrastre.getX();
                    camY += e.getY() - ultimoPuntoArrastre.getY();
                    ultimoPuntoArrastre = e.getPoint();
                    repaint();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                ultimoPuntoArrastre = null;
                Point2D pImg = pantallaAImagen(e.getPoint());
                setCursor(grafo.getVertice(pImg) == null
                        ? Cursor.getDefaultCursor()
                        : Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }

            @Override
            public void mouseMoved(MouseEvent evento) {
                Point2D pImg = pantallaAImagen(evento.getPoint());
                if (grafo.getVertice(pImg) == null) {
                    setCursor(Cursor.getDefaultCursor());
                } else {
                    setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                }
            }
        };

        addMouseListener(mouseMapa);
        addMouseMotionListener(mouseMapa);
    }

    public void ajustarMapaAlLienzo() {
        if (fondo == null || getWidth() <= 0 || getHeight() <= 0) return;
        zoom = Math.min(getWidth() / (double) fondo.getWidth(),
                        getHeight() / (double) fondo.getHeight());
        camX = (getWidth() - fondo.getWidth() * zoom) / 2.0;
        camY = (getHeight() - fondo.getHeight() * zoom) / 2.0;
        vistaInicializada = true;
    }

    private Point2D pantallaAImagen(Point p) {
        return new Point2D.Double((p.getX() - camX) / zoom, (p.getY() - camY) / zoom);
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        if (!vistaInicializada && getWidth() > 0 && getHeight() > 0) {
            ajustarMapaAlLienzo();
        }

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        AffineTransform original = g2.getTransform();

        // Transformación compartida: la imagen y los nodos usan exactamente los mismos píxeles
        g2.translate(camX, camY);
        g2.scale(zoom, zoom);

        if (fondo != null) {
            g2.drawImage(fondo, 0, 0, null);
            g2.setColor(new Color(255, 255, 255, 50));
            g2.fillRect(0, 0, fondo.getWidth(), fondo.getHeight());
        }

        grafo.dibujar(g2, mostrarCaminos, mostrarNodos);

        g2.setTransform(original);
    }

    public void limpiar() {
        if (grafo != null) {
            grafo.getVertices().clear();
        }
        actualizarLista();
        repaint();
        System.out.println(" -> GUI has been cleaned");
    }

    public void actualizarLista() {
        if (listaVertices == null) return;
        String texto = grafo.textoListaAdyacencia();
        texto = texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                     .replace("\n", "<br>");
        listaVertices.setText("<html>" + texto + "</html>");
    }

    public void setMostrarCaminos(boolean mostrar) {
        mostrarCaminos = mostrar;
        repaint();
    }

    public void setMostrarNodos(boolean mostrar) {
        mostrarNodos = mostrar;
        repaint();
    }
}