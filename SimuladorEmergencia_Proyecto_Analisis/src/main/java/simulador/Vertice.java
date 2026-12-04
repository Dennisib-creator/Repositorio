package simulador;

public class Vertice {
    public String nombre;
    public int x, y;
    public boolean marca;
    public Vertice sig, ant;
    public Arco sigA;

    public Vertice(String nombre, int x, int y) {
        this.nombre = nombre;
        this.x = x;
        this.y = y;
        this.marca = false;
        this.sig = null;
        this.ant = null;
        this.sigA = null;
    }
}
