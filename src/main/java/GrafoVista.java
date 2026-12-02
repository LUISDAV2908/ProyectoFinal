
package main.java;

import java.awt.*;
import java.net.URL;
import java.util.ArrayList;
import javax.swing.*;

public class GrafoVista extends JFrame {

    private Lienzo lienzo;
    private Grafo grafo;
    private JButton btPedidoCurso;
    private boolean envioEnCurso = false;
    private final Color VERDE_OSCURO = new Color(0, 83, 48);
    private final Color VERDE = new Color(0, 120, 55);
    private final Color FONDO = new Color(248, 249, 247);
    private final Color BORDE = new Color(205, 220, 210);

    ThreadColores hilo;

    public GrafoVista(Grafo grafo) {

        super("Italian Delivery CU - System");

        this.grafo = grafo;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        lienzo = new Lienzo(this.grafo, this);

        initComponentes();

        setMinimumSize(new Dimension(1100, 750));
        setSize(1500, 900);
        setLocationRelativeTo(null);
    }

    private void initComponentes() {

        getContentPane().removeAll();
        getContentPane().setBackground(FONDO);

        // =====================================
        // ENCABEZADO
        // =====================================

        JPanel encabezado = new JPanel(new BorderLayout());

        encabezado.setBackground(VERDE_OSCURO);
        encabezado.setBorder(
                BorderFactory.createEmptyBorder(20, 25, 20, 25)
        );

        JLabel titulo = new JLabel(
                "PLANIFICADOR DE RUTAS DE ENTREGA"
        );

        titulo.setFont(
                new Font("Arial", Font.BOLD, 23)
        );

        titulo.setForeground(Color.WHITE);

        // Cargar imagen PNG
        URL urlLogo = GrafoVista.class.getResource("/images.png");
        JLabel etiquetaImagen = new JLabel();
        if (urlLogo != null) {
            Image img = new ImageIcon(urlLogo).getImage()
                    .getScaledInstance(-1, 72, Image.SCALE_SMOOTH);
            etiquetaImagen.setIcon(new ImageIcon(img));
        } else {
            System.out.println("No se encontró /images.png en el classpath");
        }

        // Panel para texto e imagen
        JPanel panelTitulo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelTitulo.setBackground(VERDE_OSCURO);
        panelTitulo.add(etiquetaImagen);
        panelTitulo.add(titulo);


        encabezado.add(panelTitulo, BorderLayout.WEST);


    // =====================================
        // BOTONES PRINCIPALES
        // =====================================

        JPanel panelBotones = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 15, 15)
        );

        panelBotones.setBackground(FONDO);

        JButton btGenerarEnvio = new JButton("Generar envío");
        btPedidoCurso = new JButton("Pedido en curso");

        estilizarBoton(
                btGenerarEnvio,
                Color.WHITE,
                VERDE_OSCURO
        );

        estilizarBoton(
                btPedidoCurso,
                Color.WHITE,
                VERDE_OSCURO
        );
        btPedidoCurso.setEnabled(false);

        if(envioEnCurso) {
            btPedidoCurso.setEnabled(true);
        }
        btGenerarEnvio.addActionListener(e -> {
            mostrarGenerarEnvio();
        });

        btPedidoCurso.addActionListener(e -> {
            mostrarPedidoCurso();
        });

        panelBotones.add(btGenerarEnvio);
        panelBotones.add(btPedidoCurso);

        // PANEL SUPERIOR

        JPanel superior = new JPanel(new BorderLayout());

        superior.setBackground(FONDO);

        superior.add(encabezado, BorderLayout.NORTH);
        superior.add(panelBotones, BorderLayout.SOUTH);

        // =====================================
        // PANEL DE VISUALIZACIÓN
        // =====================================

        JPanel panelVisualizacion = crearPanel("Visualización");

        JCheckBox chkMostrarCaminos =
                new JCheckBox("Mostrar caminos", true);

        JCheckBox chkMostrarNodos =
                new JCheckBox("Mostrar nodos", true);

        estilizarCheck(chkMostrarCaminos);
        estilizarCheck(chkMostrarNodos);

        chkMostrarCaminos.addActionListener(e -> {

            lienzo.setMostrarCaminos(
                    chkMostrarCaminos.isSelected()
            );

        });

        chkMostrarNodos.addActionListener(e -> {

            lienzo.setMostrarNodos(
                    chkMostrarNodos.isSelected()
            );

        });

        panelVisualizacion.add(chkMostrarCaminos);
        panelVisualizacion.add(chkMostrarNodos);

        // =====================================
        // PANEL DE LEYENDA
        // =====================================

        JPanel panelLeyenda = crearPanel("Leyenda");

        panelLeyenda.add(
                crearElementoLeyenda(
                        "●",
                        "Origen del envío",
                        new Color(0, 190, 35)
                )
        );

        panelLeyenda.add(
                crearElementoLeyenda(
                        "○",
                        "Nodo (vértice)",
                        VERDE_OSCURO
                )
        );

        panelLeyenda.add(
                crearElementoLeyenda(
                        "━",
                        "Camino (arista)",
                        VERDE
                )
        );

        panelLeyenda.add(
                crearElementoLeyenda(
                        "●",
                        "Destino del envío",
                        Color.RED
                )
        );

        // =====================================
        // PANEL LATERAL
        // =====================================

        JPanel lateral = new JPanel();

        lateral.setLayout(
                new BoxLayout(lateral, BoxLayout.Y_AXIS)
        );

        lateral.setBackground(FONDO);
        lateral.setPreferredSize(new Dimension(280, 0));

        lateral.add(panelVisualizacion);
        lateral.add(Box.createVerticalStrut(15));
        lateral.add(panelLeyenda);

        // =====================================
        // LIENZO PRINCIPAL
        // =====================================

        lienzo.setPreferredSize(
                new Dimension(1050, 680)
        );

        lienzo.setBorder(
                BorderFactory.createLineBorder(BORDE, 2)
        );

        JPanel centro = new JPanel(
                new BorderLayout(15, 0)
        );

        centro.setBackground(FONDO);

        centro.setBorder(
                BorderFactory.createEmptyBorder(0, 15, 15, 15)
        );

        centro.add(lienzo, BorderLayout.CENTER);
        centro.add(lateral, BorderLayout.EAST);

        // =====================================
        // AGREGAR COMPONENTES
        // =====================================

        add(superior, BorderLayout.NORTH);
        add(centro, BorderLayout.CENTER);

        revalidate();
        repaint();
    }

    // =====================================
    // CREAR PANEL
    // =====================================

    private JPanel crearPanel(String nombre) {

        JPanel panel = new JPanel();

        panel.setLayout(
                new BoxLayout(panel, BoxLayout.Y_AXIS)
        );

        panel.setBackground(Color.WHITE);

        panel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDE, 2),
                        BorderFactory.createEmptyBorder(15, 15, 15, 15)
                )
        );

        JLabel titulo = new JLabel(nombre);

        titulo.setFont(
                new Font("Arial", Font.BOLD, 19)
        );

        titulo.setForeground(VERDE_OSCURO);

        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(titulo);
        panel.add(Box.createVerticalStrut(15));

        return panel;
    }

    // =====================================
    // ELEMENTOS DE LEYENDA
    // =====================================

    private JPanel crearElementoLeyenda(
            String simbolo,
            String descripcion,
            Color color
    ) {

        JPanel elemento = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 5)
        );

        elemento.setBackground(Color.WHITE);

        JLabel icono = new JLabel(simbolo);

        icono.setFont(
                new Font("Arial", Font.BOLD, 23)
        );

        icono.setForeground(color);

        JLabel texto = new JLabel(descripcion);

        texto.setFont(
                new Font("Arial", Font.PLAIN, 14)
        );

        elemento.add(icono);
        elemento.add(texto);

        return elemento;
    }

    // =====================================
    // ESTILIZAR BOTONES
    // =====================================

    private void estilizarBoton(
            JButton boton,
            Color fondo,
            Color texto
    ) {

        boton.setFont(
                new Font("Arial", Font.BOLD, 16)
        );

        boton.setBackground(fondo);
        boton.setForeground(texto);

        boton.setFocusPainted(false);
        boton.setOpaque(true);

        boton.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDE, 2),
                        BorderFactory.createEmptyBorder(12, 25, 12, 25)
                )
        );

        boton.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );
    }

    // =====================================
    // ESTILIZAR CHECKBOX
    // =====================================

    private void estilizarCheck(JCheckBox check) {

        check.setFont(
                new Font("Arial", Font.PLAIN, 15)
        );

        check.setBackground(Color.WHITE);
        check.setForeground(Color.BLACK);
        check.setFocusPainted(false);

        check.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    // =====================================
    // POPUP GENERAR ENVÍO
    // =====================================

    private void mostrarGenerarEnvio() {
        envioEnCurso=true;
        btPedidoCurso.setEnabled(true);
        JDialog dialogo = new JDialog(
                this,
                "Generar envío",
                true
        );

        dialogo.setSize(420, 230);
        dialogo.setLocationRelativeTo(this);

        JPanel panel = new JPanel();

        panel.setLayout(
                new BoxLayout(panel, BoxLayout.Y_AXIS)
        );

        panel.setBackground(Color.WHITE);

        panel.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        JLabel titulo = new JLabel(
                "Configuración de nuevo envío"
        );

        titulo.setFont(
                new Font("Arial", Font.BOLD, 18)
        );

        panel.add(titulo);
        panel.add(Box.createVerticalStrut(20));

        panel.add(new JLabel(
                "Aquí se configurarán los lugares a visitar."
        ));

        panel.add(Box.createVerticalStrut(10));

        panel.add(new JLabel(
                "También se seleccionará el transporte."
        ));

        panel.add(Box.createVerticalStrut(20));

        JButton cerrar = new JButton("Cerrar");

        cerrar.addActionListener(e -> dialogo.dispose());

        panel.add(cerrar);

        dialogo.add(panel);
        dialogo.setVisible(true);
    }

    // =====================================
    // POPUP PEDIDO EN CURSO
    // =====================================

    private void mostrarPedidoCurso() {

        JDialog dialogo = new JDialog(
                this,
                "Pedido en curso",
                true
        );

        dialogo.setSize(420, 230);
        dialogo.setLocationRelativeTo(this);

        JPanel panel = new JPanel();

        panel.setLayout(
                new BoxLayout(panel, BoxLayout.Y_AXIS)
        );

        panel.setBackground(Color.WHITE);

        panel.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        JLabel titulo = new JLabel(
                "Información del pedido"
        );

        titulo.setFont(
                new Font("Arial", Font.BOLD, 18)
        );

        panel.add(titulo);
        panel.add(Box.createVerticalStrut(20));

        panel.add(new JLabel(
                "Aquí aparecerán los detalles del pedido actual."
        ));

        panel.add(Box.createVerticalStrut(20));

        JButton cerrar = new JButton("Cerrar");

        cerrar.addActionListener(e -> dialogo.dispose());

        panel.add(cerrar);

        dialogo.add(panel);
        dialogo.setVisible(true);
    }

    // =====================================
    // COLOREAR RECORRIDOS
    // =====================================

    public void colorear(
            ArrayList<Vertice> recorrido,
            Color colorNodo
    ) {

        if (recorrido == null || recorrido.isEmpty()) {
            return;
        }

        if (hilo != null && hilo.isAlive()) {
            hilo.interrupt();
        }

        for (Vertice v : grafo.getVertices()) {
            v.setColor(VERDE_OSCURO);
        }

        lienzo.repaint();

        hilo = new ThreadColores(
                lienzo,
                recorrido,
                colorNodo
        );

        hilo.start();
    }

    // =====================================
    // ACTUALIZAR ADYACENCIA
    // =====================================

    public void actualizarAdyacencia() {

        lienzo.actualizarLista();
    }

    // =====================================
    // OBTENER LIENZO
    // =====================================

    public Lienzo getLienzo() {

        return lienzo;
    }
}
