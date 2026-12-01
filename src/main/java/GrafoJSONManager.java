package main.java;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.awt.geom.Point2D;
import java.io.*;

public class GrafoJSONManager {
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    // Convierte coordenadas reales de CU (Google Maps) a píxeles del Lienzo (600x500)
    private static Point2D geoAPixel(double lat, double lon) {
        double latNorte = 19.0072, latSur = 18.9975;
        double lonOeste = -98.2095, lonEste = -98.1915;

        double x = ((lon - lonOeste) / (lonEste - lonOeste)) * 600.0;
        double y = ((latNorte - lat) / (latNorte - latSur)) * 500.0;
        return new Point2D.Double(x, y);
    }

    // Carga por defecto en modo "bici" 
    public static void cargar(Grafo grafo, String rutaArchivo) throws IOException {
        cargar(grafo, rutaArchivo, "bici");
    }

    // modoTransporte: "auto", "bici" o "pie"
    public static void cargar(Grafo grafo, String rutaArchivo, String modoTransporte) throws IOException {
        try (Reader reader = new FileReader(rutaArchivo)) {
            GrafoDTO dto = gson.fromJson(reader, GrafoDTO.class);
            if (dto == null) return;

            grafo.getVertices().clear();
            grafo.setDirigido(true); // Temporal para evitar duplicar aristas al insertar

            for (GrafoDTO.VerticeDTO vDto : dto.vertices) {
                Point2D pos;
                if (vDto.lat != null && vDto.lon != null) {
                    pos = geoAPixel(vDto.lat, vDto.lon);
                } else {
                    pos = new Point2D.Double(vDto.x != null ? vDto.x : 50, vDto.y != null ? vDto.y : 50);
                }
                grafo.agregarVertice(pos, vDto.nombre);
            }

            for (GrafoDTO.AristaDTO aDto : dto.aristas) {
                Vertice vo = grafo.buscarNombre(aDto.origen);
                Vertice vd = grafo.buscarNombre(aDto.destino);
                if (vo != null && vd != null) {
                    int costo = switch (modoTransporte.toLowerCase()) {
                        case "auto" -> aDto.autoMin;
                        case "pie"  -> aDto.pieMin;
                        default     -> (aDto.biciMin > 0) ? aDto.biciMin : (aDto.peso != null ? aDto.peso : 1);
                    };
                    grafo.agregarAdyacente(vo, vd, costo);
                }
            }

            grafo.setDirigido(dto.dirigido);
        }
    }

    // Guarda el estado actual del grafo
    public static void guardar(Grafo grafo, String rutaArchivo) throws IOException {
        GrafoDTO dto = new GrafoDTO();
        dto.dirigido = grafo.getDirigido();

        for (Vertice v : grafo.getVertices()) {
            Point2D pos = v.getPosicion();
            dto.vertices.add(new GrafoDTO.VerticeDTO(v.getNombre(), pos.getX(), pos.getY()));

            for (NodoAdyac na : v.getNodosAdyacentes()) {
                dto.aristas.add(new GrafoDTO.AristaDTO(
                    v.getNombre(),
                    na.getAdyacente().getNombre(),
                    na.getPeso()
                ));
            }
        }

        try (Writer writer = new FileWriter(rutaArchivo)) {
            gson.toJson(dto, writer);
        }
    }
}