package simulador;

public class NodoHistorial {
    public int id;
    public int tipo;
    public String ubicacion;
    public String sedeSalida;
    public String sedeRegreso;
    public String resultado;

    public NodoHistorial sig, ant;

    public NodoHistorial(int id, int tipo, String ubicacion, String sedeSalida, String sedeRegreso, String resultado) {
        this.id = id;
        this.tipo = tipo;
        this.ubicacion = ubicacion;
        this.sedeSalida = sedeSalida;
        this.sedeRegreso = sedeRegreso;
        this.resultado = resultado;
        this.sig = null;
        this.ant = null;
    }
}
