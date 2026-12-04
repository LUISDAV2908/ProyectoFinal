package main.java;

import java.awt.*;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import javax.swing.*;

public class GrafoVista extends JFrame {

        private Lienzo lienzo;
        private Grafo grafo;
        private JPanel panelBotones;
        private JButton btPedidoCurso;
        private JButton btTerminarEnvio;
        private boolean envioEnCurso = false;
        private ArrayList<String> nodosAVisitar = new ArrayList<>();
        private final ArrayList<String> ordenVisita = new ArrayList<>(); // orden real de entrega
        private static final String ORIGEN_ENVIO = "Italian Coffee";
        private static final double METROS_POR_PIXEL = 1.0;
        private static final double VELOCIDAD_KMH = 30.0;
        private double distanciaTotalPx = 0; // longitud geométrica de la ruta, en píxeles del mapa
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
               
                URL urlLogo = GrafoVista.class.getResource("/main/resources/images.png");
                
                

                JLabel etiquetaImagen = new JLabel();
                if (urlLogo != null) {
                        Image img = new ImageIcon(urlLogo).getImage()
                        .getScaledInstance(-1, 72, Image.SCALE_SMOOTH);
                        etiquetaImagen.setIcon(new ImageIcon(img));
                } else {
                        System.out.println("No se encontró images.png en el classpath");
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

                panelBotones = new JPanel(new BorderLayout());
                panelBotones.setBackground(FONDO);
                panelBotones.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

                JPanel panelBotonesIzq = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
                panelBotonesIzq.setBackground(FONDO);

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

                panelBotonesIzq.add(btGenerarEnvio);
                panelBotonesIzq.add(btPedidoCurso);

                JPanel panelBotonesDer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
                panelBotonesDer.setBackground(FONDO);
                panelBotonesDer.setPreferredSize(new Dimension(280, btGenerarEnvio.getPreferredSize().height));

                btTerminarEnvio = new JButton("Terminar envio");
                estilizarBoton(
                                btTerminarEnvio,
                                Color.WHITE,
                                VERDE_OSCURO);
                btTerminarEnvio.setVisible(envioEnCurso);
                btTerminarEnvio.addActionListener(e -> {
                        terminarEnvio();
                });
                panelBotonesDer.add(btTerminarEnvio);

                panelBotones.add(panelBotonesIzq, BorderLayout.WEST);
                panelBotones.add(panelBotonesDer, BorderLayout.EAST);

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

                JCheckBox chkMostrarNodosCalle = new JCheckBox("Mostrar nodos calle", true);

                estilizarCheck(chkMostrarCaminos);
                estilizarCheck(chkMostrarNodos);
                estilizarCheck(chkMostrarNodosCalle);

                chkMostrarCaminos.addActionListener(e -> {

                        lienzo.setMostrarCaminos(
                                        chkMostrarCaminos.isSelected());

                });

                chkMostrarNodos.addActionListener(e -> {

                        lienzo.setMostrarNodos(
                                        chkMostrarNodos.isSelected());

                });

                chkMostrarNodosCalle.addActionListener(e -> {
                        lienzo.setMostrarNodosCalle(chkMostrarNodosCalle.isSelected());
                });

                panelVisualizacion.add(chkMostrarCaminos);
                panelVisualizacion.add(chkMostrarNodos);
                panelVisualizacion.add(chkMostrarNodosCalle);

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
                        btTerminarEnvio.setVisible(true);
                        panelBotones.revalidate();
                        panelBotones.repaint();

                        for (Vertice v : grafo.getVertices()) {
                                v.setColor(VERDE_OSCURO);
                                for (NodoAdyac na : v.getNodosAdyacentes()) {
                                        na.setColor(new Color(140, 140, 140, 90));
                                }
                        }
                        // 2. Calcular ruta multi-parada con Dijkstra desde "Italian Coffee"
                        ordenVisita.clear();
                        distanciaTotalPx = 0;
                        ArrayList<String> pendientes = new ArrayList<>(seleccionados);
                        ArrayList<Vertice> verticesDestinos = new ArrayList<>();
                        String actual = ORIGEN_ENVIO;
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
                                        distanciaTotalPx += na.getOrigen().getPosicion()
                                                        .distance(na.getAdyacente().getPosicion());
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
                                ordenVisita.add(mejorDestino);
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

        private String formatearTiempo(double minutos) {
                int totalSeg = (int) Math.round(minutos * 60);
                int h = totalSeg / 3600;
                int m = (totalSeg % 3600) / 60;
                int s = totalSeg % 60;
                if (h > 0) {
                        return h + " h " + m + " min";
                }
                if (m > 0) {
                        return m + " min " + s + " s";
                }
                return s + " s";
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

                dialogo.setSize(440, 560);
                dialogo.setLocationRelativeTo(this);

                JPanel panel = new JPanel(new BorderLayout(0, 10));
                panel.setBackground(Color.WHITE);
                panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

                // ---------- Cabecera ----------
                JPanel cabecera = new JPanel();
                cabecera.setLayout(new BoxLayout(cabecera, BoxLayout.Y_AXIS));
                cabecera.setBackground(Color.WHITE);

                JLabel titulo = new JLabel("Información del pedido");
                titulo.setFont(new Font("Arial", Font.BOLD, 18));
                titulo.setForeground(VERDE_OSCURO);
                titulo.setAlignmentX(Component.LEFT_ALIGNMENT);

                JLabel salida = new JLabel("Salida: " + ORIGEN_ENVIO);
                salida.setFont(new Font("Arial", Font.PLAIN, 14));
                salida.setAlignmentX(Component.LEFT_ALIGNMENT);

                double km = distanciaTotalPx * METROS_POR_PIXEL / 1000.0;
                String textoKm = (distanciaTotalPx > 0)
                                ? String.format("%.2f km", km)
                                : "—";
                JLabel total = new JLabel("Recorrido total: " + textoKm);
                total.setFont(new Font("Arial", Font.BOLD, 15));
                total.setForeground(VERDE);
                total.setAlignmentX(Component.LEFT_ALIGNMENT);

                // Tiempo = distancia / velocidad (a la velocidad máxima, es el tiempo mínimo)
                double minutos = (km / VELOCIDAD_KMH) * 60.0;
                String textoTiempo = (distanciaTotalPx > 0)
                                ? formatearTiempo(minutos)
                                : "—";
                JLabel tiempo = new JLabel("Tiempo estimado (a " + (int) VELOCIDAD_KMH + " km/h): " + textoTiempo);
                tiempo.setFont(new Font("Arial", Font.BOLD, 15));
                tiempo.setForeground(VERDE);
                tiempo.setAlignmentX(Component.LEFT_ALIGNMENT);

                JLabel subtitulo = new JLabel("Lugares a visitar (en orden de entrega):");
                subtitulo.setFont(new Font("Arial", Font.BOLD, 14));
                subtitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

                cabecera.add(titulo);
                cabecera.add(Box.createVerticalStrut(8));
                cabecera.add(salida);
                cabecera.add(Box.createVerticalStrut(4));
                cabecera.add(total);
                cabecera.add(Box.createVerticalStrut(4));
                cabecera.add(tiempo);
                cabecera.add(Box.createVerticalStrut(12));
                cabecera.add(subtitulo);

                // ---------- Lista de nodos a visitar ----------
                JPanel lista = new JPanel();
                lista.setLayout(new BoxLayout(lista, BoxLayout.Y_AXIS));
                lista.setBackground(Color.WHITE);
                lista.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

                // Si la ruta ya está calculada usa su orden; si no, la selección del checklist
                ArrayList<String> nodos = ordenVisita.isEmpty() ? nodosAVisitar : ordenVisita;

                if (nodos.isEmpty()) {
                        lista.add(new JLabel("No hay lugares en este pedido."));
                }

                int numero = 1;
                for (String nombre : nodos) { // "append" de cada lugar a la lista
                        JLabel fila = new JLabel(numero + ".  " + nombre);
                        fila.setFont(new Font("Arial", Font.PLAIN, 15));
                        fila.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
                        fila.setAlignmentX(Component.LEFT_ALIGNMENT);
                        lista.add(fila);
                        numero++;
                }

                JScrollPane scroll = new JScrollPane(lista);
                scroll.setBorder(BorderFactory.createLineBorder(BORDE, 2));
                scroll.getVerticalScrollBar().setUnitIncrement(16);

                // ---------- Pie ----------
                JButton cerrar = new JButton("Cerrar");
                cerrar.addActionListener(e -> dialogo.dispose());

                JPanel inferior = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
                inferior.setBackground(Color.WHITE);
                inferior.add(cerrar);

                panel.add(cabecera, BorderLayout.NORTH);
                panel.add(scroll, BorderLayout.CENTER);
                panel.add(inferior, BorderLayout.SOUTH);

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
                                "¡Todos los pedidos han sido entregados con exito!",
                                "Pedidos completados",
                                JOptionPane.INFORMATION_MESSAGE);

                reiniciarPedido();
        }

        private void terminarEnvio() {
                int opcion = JOptionPane.showConfirmDialog(
                                this,
                                "¿Deseas terminar el envio actual?",
                                "Terminar envio",
                                JOptionPane.YES_NO_OPTION);

                if (opcion != JOptionPane.YES_OPTION || !envioEnCurso) {
                        return;
                }

                if (hilo != null && hilo.isAlive()) {
                        hilo.interrupt();
                }

                reiniciarPedido();
        }

        private void reiniciarPedido() {
                for (Vertice v : grafo.getVertices()) {
                        v.setColor(VERDE_OSCURO);
                        for (NodoAdyac na : v.getNodosAdyacentes()) {
                                na.setColor(new Color(140, 140, 140, 90));
                        }
                }
                nodosAVisitar.clear();
                ordenVisita.clear();
                distanciaTotalPx = 0;
                envioEnCurso = false;
                btPedidoCurso.setEnabled(false);
                btTerminarEnvio.setVisible(false);
                panelBotones.revalidate();
                panelBotones.repaint();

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