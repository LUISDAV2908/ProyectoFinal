
package main.java;

import java.awt.*;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import javax.swing.*;

public class GrafoVista extends JFrame {

        private Lienzo lienzo;
        private Grafo grafo;
        private JButton btPedidoCurso;
        private boolean envioEnCurso = false;
        private ArrayList<String> nodosAVisitar = new ArrayList<>();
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

        private void cargarNodos() {
                try {
                        GrafoJSONManager.cargar(grafo, "src/main/resources/mapa_cu.json");
                } catch (IOException e) {
                        System.out.println("Error al cargar el archivo JSON: " + e.getMessage());
                        e.printStackTrace();
                }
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
                                BorderFactory.createEmptyBorder(20, 25, 20, 25));

                JLabel titulo = new JLabel(
                                "PLANIFICADOR DE RUTAS DE ENTREGA");

                titulo.setFont(
                                new Font("Arial", Font.BOLD, 23));

                titulo.setForeground(Color.WHITE);

                // Cargar imagen PNG
                URL urlLogo = GrafoVista.class.getResource("src/main/resources/icons/images.png");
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
                                new FlowLayout(FlowLayout.LEFT, 15, 15));

                panelBotones.setBackground(FONDO);

                JButton btGenerarEnvio = new JButton("Generar envío");
                btPedidoCurso = new JButton("Pedido en curso");

                estilizarBoton(
                                btGenerarEnvio,
                                Color.WHITE,
                                VERDE_OSCURO);

                estilizarBoton(
                                btPedidoCurso,
                                Color.WHITE,
                                VERDE_OSCURO);
                btPedidoCurso.setEnabled(false);

                if (envioEnCurso) {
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

                JCheckBox chkMostrarCaminos = new JCheckBox("Mostrar caminos", true);

                JCheckBox chkMostrarNodos = new JCheckBox("Mostrar nodos", true);

                estilizarCheck(chkMostrarCaminos);
                estilizarCheck(chkMostrarNodos);

                chkMostrarCaminos.addActionListener(e -> {

                        lienzo.setMostrarCaminos(
                                        chkMostrarCaminos.isSelected());

                });

                chkMostrarNodos.addActionListener(e -> {

                        lienzo.setMostrarNodos(
                                        chkMostrarNodos.isSelected());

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
                                                new Color(0, 190, 35)));

                panelLeyenda.add(
                                crearElementoLeyenda(
                                                "○",
                                                "Nodo (vértice)",
                                                VERDE_OSCURO));

                panelLeyenda.add(
                                crearElementoLeyenda(
                                                "━",
                                                "Camino (arista)",
                                                VERDE));

                panelLeyenda.add(
                                crearElementoLeyenda(
                                                "●",
                                                "Destino del envío",
                                                Color.RED));

                // =====================================
                // PANEL LATERAL
                // =====================================

                JPanel lateral = new JPanel();

                lateral.setLayout(
                                new BoxLayout(lateral, BoxLayout.Y_AXIS));

                lateral.setBackground(FONDO);
                lateral.setPreferredSize(new Dimension(280, 0));

                lateral.add(panelVisualizacion);
                lateral.add(Box.createVerticalStrut(15));
                lateral.add(panelLeyenda);

                // =====================================
                // LIENZO PRINCIPAL
                // =====================================

                lienzo.setPreferredSize(
                                new Dimension(1050, 680));

                lienzo.setBorder(
                                BorderFactory.createLineBorder(BORDE, 2));

                JPanel centro = new JPanel(
                                new BorderLayout(15, 0));

                centro.setBackground(FONDO);

                centro.setBorder(
                                BorderFactory.createEmptyBorder(0, 15, 15, 15));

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
                                new BoxLayout(panel, BoxLayout.Y_AXIS));

                panel.setBackground(Color.WHITE);

                panel.setBorder(
                                BorderFactory.createCompoundBorder(
                                                BorderFactory.createLineBorder(BORDE, 2),
                                                BorderFactory.createEmptyBorder(15, 15, 15, 15)));

                JLabel titulo = new JLabel(nombre);

                titulo.setFont(
                                new Font("Arial", Font.BOLD, 19));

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
                        Color color) {

                JPanel elemento = new JPanel(
                                new FlowLayout(FlowLayout.LEFT, 10, 5));

                elemento.setBackground(Color.WHITE);

                JLabel icono = new JLabel(simbolo);

                icono.setFont(
                                new Font("Arial", Font.BOLD, 23));

                icono.setForeground(color);

                JLabel texto = new JLabel(descripcion);

                texto.setFont(
                                new Font("Arial", Font.PLAIN, 14));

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
                        Color texto) {

                boton.setFont(
                                new Font("Arial", Font.BOLD, 16));

                boton.setBackground(fondo);
                boton.setForeground(texto);

                boton.setFocusPainted(false);
                boton.setOpaque(true);

                boton.setBorder(
                                BorderFactory.createCompoundBorder(
                                                BorderFactory.createLineBorder(BORDE, 2),
                                                BorderFactory.createEmptyBorder(12, 25, 12, 25)));

                boton.setCursor(
                                new Cursor(Cursor.HAND_CURSOR));
        }

        // =====================================
        // ESTILIZAR CHECKBOX
        // =====================================

        private void estilizarCheck(JCheckBox check) {

                check.setFont(
                                new Font("Arial", Font.PLAIN, 15));

                check.setBackground(Color.WHITE);
                check.setForeground(Color.BLACK);
                check.setFocusPainted(false);

                check.setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        // =====================================
        // POPUP GENERAR ENVÍO
        // =====================================

        private void mostrarGenerarEnvio() {

                JDialog dialogo = new JDialog(
                                this,
                                "Generar envío",
                                true);

                dialogo.setSize(420, 560);
                dialogo.setLocationRelativeTo(this);

                cargarNodos();

                JPanel panel = new JPanel(new BorderLayout(0, 10));
                panel.setBackground(Color.WHITE);
                panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

                // ---------- Cabecera ----------
                JPanel cabecera = new JPanel();
                cabecera.setLayout(new BoxLayout(cabecera, BoxLayout.Y_AXIS));
                cabecera.setBackground(Color.WHITE);

                JLabel titulo = new JLabel("Configuración de nuevo envío");
                titulo.setFont(new Font("Arial", Font.BOLD, 18));
                titulo.setForeground(VERDE_OSCURO);
                titulo.setAlignmentX(Component.LEFT_ALIGNMENT);

                JLabel subtitulo = new JLabel("Selecciona los lugares a visitar:");
                subtitulo.setFont(new Font("Arial", Font.PLAIN, 14));
                subtitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

                cabecera.add(titulo);
                cabecera.add(Box.createVerticalStrut(8));
                cabecera.add(subtitulo);

                // ---------- Checklist: un JCheckBox por cada nodo del grafo ----------
                JPanel lista = new JPanel();
                lista.setLayout(new BoxLayout(lista, BoxLayout.Y_AXIS));
                lista.setBackground(Color.WHITE);
                lista.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

                ArrayList<JCheckBox> checks = new ArrayList<>();

                if (grafo.getVertices().isEmpty()) {
                        lista.add(new JLabel("No hay nodos cargados."));
                }

                for (Vertice v : grafo.getVertices()) { // "append" de cada nodo a la lista
                        if (v.getEsCalle() == true || v.getNombre().equals("Italian Coffee")) {
                                continue;
                        } // Ignora los nodos calle y el italian coffee
                        JCheckBox chk = new JCheckBox(v.getNombre());
                        estilizarCheck(chk);
                        chk.setSelected(nodosAVisitar.contains(v.getNombre())); // recuerda la selección previa
                        checks.add(chk);
                        lista.add(chk);
                }

                JScrollPane scroll = new JScrollPane(lista);
                scroll.setBorder(BorderFactory.createLineBorder(BORDE, 2));
                scroll.getVerticalScrollBar().setUnitIncrement(16);

                // ---------- Botones ----------
                JButton todos = new JButton("Seleccionar todos");
                todos.addActionListener(e -> checks.forEach(c -> c.setSelected(true)));

                JButton ninguno = new JButton("Limpiar");
                ninguno.addActionListener(e -> checks.forEach(c -> c.setSelected(false)));

                JButton generar = new JButton("Generar");
                generar.addActionListener(e -> {
                        ArrayList<String> seleccionados = new ArrayList<>();
                        for (JCheckBox c : checks) {
                                if (c.isSelected()) {
                                        seleccionados.add(c.getText());
                                }
                        }

                        if (seleccionados.isEmpty()) {
                                JOptionPane.showMessageDialog(
                                                dialogo,
                                                "Selecciona al menos un lugar a visitar.",
                                                "Sin lugares",
                                                JOptionPane.WARNING_MESSAGE);
                                return;
                        }
                        if (hilo != null && hilo.isAlive()) {
                                hilo.interrupt();
                        }

                        nodosAVisitar = seleccionados;
                        envioEnCurso = true;
                        btPedidoCurso.setEnabled(true);

                        for (Vertice v : grafo.getVertices()) {
                                v.setColor(VERDE_OSCURO);
                                for (NodoAdyac na : v.getNodosAdyacentes()) {
                                        na.setColor(new Color(140, 140, 140, 90));
                                }
                        }
                        // 2. Calcular ruta multi-parada con Dijkstra desde "Italian Coffee"
                        ArrayList<String> pendientes = new ArrayList<>(seleccionados);
                        ArrayList<Vertice> verticesDestinos = new ArrayList<>();
                        String actual = "Italian Coffee";
                        int distanciaTotal = 0;

                        Vertice vInicio = grafo.buscarNombre(actual);

                        if (vInicio != null) {
                                vInicio.setColor(new Color(0, 190, 35)); // Origen en verde brillante
                                verticesDestinos.add(vInicio);
                        }

                        while (!pendientes.isEmpty()) {
                                String mejorDestino = null;
                                int menorCosto = Integer.MAX_VALUE;
                                ArrayList<NodoAdyac> mejorTramo = null;

                                // Elegir la facultad pendiente más cercana usando Dijkstra
                                for (String candidato : pendientes) {
                                        ArrayList<NodoAdyac> tramo = grafo.Dijkstra(actual, candidato);
                                        int costo = grafo.getCostoCamino();
                                        if (tramo != null && !tramo.isEmpty() && costo >= 0 && costo < menorCosto) {
                                                menorCosto = costo;
                                                mejorDestino = candidato;
                                                mejorTramo = tramo;
                                        }
                                }

                                if (mejorDestino == null) {
                                        JOptionPane.showMessageDialog(dialogo,
                                                        "No se encontró ruta vial hacia: " + pendientes,
                                                        "Ruta incompleta", JOptionPane.WARNING_MESSAGE);
                                        break;
                                }

                                // Resaltar las aristas del tramo encontrado (ida y vuelta si no es dirigido)
                                for (NodoAdyac na : mejorTramo) {
                                        na.setColor(Color.GREEN);
                                        // Si es no dirigido, pintar también la arista inversa para que siempre se vea
                                        for (NodoAdyac inversa : na.getAdyacente().getNodosAdyacentes()) {
                                                if (inversa.getAdyacente() == na.getOrigen()) {
                                                        inversa.setColor(Color.GREEN);

                                                }
                                        }
                                        verticesDestinos.add(na.getAdyacente());
                                }

                                Vertice vDest = grafo.buscarNombre(mejorDestino);
                                if (vDest != null) {
                                        vDest.setColor(Color.RED); // Destino en rojo
                                }

                                distanciaTotal += menorCosto;
                                actual = mejorDestino;
                                pendientes.remove(mejorDestino);
                        }
                        colorear(verticesDestinos, new Color(0, 190, 35));

                        System.out.println("Ruta generada (" + distanciaTotal + " px): " +
                                        verticesDestinos.stream().map(Vertice::getNombre).toList());

                        lienzo.repaint();
                        dialogo.dispose();
                });

                JButton cancelar = new JButton("Cancelar");
                cancelar.addActionListener(e -> dialogo.dispose());

                JPanel filaSeleccion = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
                filaSeleccion.setBackground(Color.WHITE);
                filaSeleccion.add(todos);
                filaSeleccion.add(ninguno);

                JPanel filaAcciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
                filaAcciones.setBackground(Color.WHITE);
                filaAcciones.add(cancelar);
                filaAcciones.add(generar);

                JPanel inferior = new JPanel(new GridLayout(2, 1, 0, 8));
                inferior.setBackground(Color.WHITE);
                inferior.add(filaSeleccion);
                inferior.add(filaAcciones);

                panel.add(cabecera, BorderLayout.NORTH);
                panel.add(scroll, BorderLayout.CENTER);
                panel.add(inferior, BorderLayout.SOUTH);

                dialogo.add(panel);
                dialogo.setVisible(true);
        }

        public ArrayList<String> getNodosAVisitar() {
                return nodosAVisitar;
        }

        // =====================================
        // POPUP PEDIDO EN CURSO
        // =====================================

        private void mostrarPedidoCurso() {

                JDialog dialogo = new JDialog(
                                this,
                                "Pedido en curso",
                                true);

                dialogo.setSize(420, 230);
                dialogo.setLocationRelativeTo(this);

                JPanel panel = new JPanel();

                panel.setLayout(
                                new BoxLayout(panel, BoxLayout.Y_AXIS));

                panel.setBackground(Color.WHITE);

                panel.setBorder(
                                BorderFactory.createEmptyBorder(20, 20, 20, 20));

                JLabel titulo = new JLabel(
                                "Información del pedido");

                titulo.setFont(
                                new Font("Arial", Font.BOLD, 18));

                panel.add(titulo);
                panel.add(Box.createVerticalStrut(20));

                panel.add(new JLabel(
                                "Aquí aparecerán los detalles del pedido actual."));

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
                        Color colorNodo) {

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
                                colorNodo,
                                this::finalizarPedido);
                hilo.start();
        }

        public void finalizarPedido() {
                JOptionPane.showMessageDialog(
                                this,
                                "¡Todos los pedidos han sido entregados con éxito!",
                                "Pedidos completados",
                                JOptionPane.INFORMATION_MESSAGE);

                for (Vertice v : grafo.getVertices()) {
                        v.setColor(VERDE_OSCURO);
                        for (NodoAdyac na : v.getNodosAdyacentes()) {
                                na.setColor(new Color(140, 140, 140, 90));
                        }
                }
                nodosAVisitar.clear();
                envioEnCurso = false;
                btPedidoCurso.setEnabled(false);

                lienzo.repaint();
        }

        public void actualizarAdyacencia() {
                lienzo.repaint();
        }

        // =====================================
        // OBTENER LIENZO
        // =====================================

        public Lienzo getLienzo() {

                return lienzo;
        }
}
