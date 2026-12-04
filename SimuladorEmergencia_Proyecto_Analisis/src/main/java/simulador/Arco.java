package simulador;

public class Arco {
    public int peso;
    public Arco sig, ant;
    public Vertice destino;

    public Arco(int peso, Vertice destino) {
        this.peso = peso;
        this.destino = destino;
        this.sig = null;
        this.ant = null;
    }
}
