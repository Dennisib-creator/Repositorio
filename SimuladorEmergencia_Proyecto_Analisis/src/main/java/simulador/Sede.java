package simulador;

public class Sede {
    public String nombre;
    public int tipo;          // 0 = Hospital, 1 = Bomberos, 2 = Policía
    public Vertice ubicacion;
    public boolean disponible = true;

    public Sede(String nombre, int tipo, Vertice ubicacion) {
        this.nombre = nombre;
        this.tipo = tipo;
        this.ubicacion = ubicacion;
        this.disponible = true;
    }
}
