package main.java;

import java.util.ArrayList;
import java.util.List;

public class GrafoDTO {
    public boolean dirigido;
    public List<VerticeDTO> vertices = new ArrayList<>();
    public List<AristaDTO> aristas = new ArrayList<>();

    public static class VerticeDTO {
        public String nombre;
        public Double lat;
        public Double lon;
        public Double x;
        public Double y;
        public boolean esCalle;
        public String icono;

        public VerticeDTO() {}

        public VerticeDTO(String nombre, double x, double y) {
            this.nombre = nombre;
            this.x = x;
            this.y = y;
            this.esCalle = false;
        }
    }

    public static class AristaDTO {
        public String origen;
        public String destino;
        public int autoMin;
        public int biciMin;
        public int pieMin;
        public Integer peso;

        public AristaDTO() {}

        public AristaDTO(String origen, String destino, int peso) {
            this.origen = origen;
            this.destino = destino;
            this.peso = peso;
            this.biciMin = peso;
        }
    }
}