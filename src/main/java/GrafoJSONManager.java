package main.java;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.awt.geom.Point2D;
import java.io.*;

public class GrafoJSONManager {
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();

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
                double x = (vDto.x != null) ? vDto.x : 50.0;
                double y = (vDto.y != null) ? vDto.y : 50.0;
                grafo.agregarVertice(new Point2D.Double(x, y), vDto.nombre);
                Vertice c = grafo.buscarNombre(vDto.nombre);
                if(c!=null){
                    c.setEsCalle(vDto.esCalle);
                }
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
                }else{
                    System.out.println("Arista ignorada (nombre de vértice no encontrado): " + aDto.origen + " -> " + aDto.destino);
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