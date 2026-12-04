package simulador;

import java.util.ArrayList;
import javax.swing.DefaultListModel;

public class Grafo {
    public static final int INFINITO = 999999;
    public Vertice inicio;

    public boolean insertarVertice(String nombre, int x, int y) {
        if (inicio == null) {
            Vertice nuevo = new Vertice(nombre, x, y);
            inicio = nuevo;
            return true;
        }
        if (buscarVertice(nombre) == null) {
            Vertice nuevo = new Vertice(nombre, x, y);
            nuevo.sig = inicio;
            inicio.ant = nuevo;
            inicio = nuevo;
            return true;
        }
        return false;
    }

    public Vertice buscarVertice(String nombre) {
        Vertice aux = inicio;
        while (aux != null) {
            if (aux.nombre.equals(nombre)) {
                return aux;
            }
            aux = aux.sig;
        }
        return null;
    }

    public boolean insertarArco(Vertice origen, Vertice destino, int peso) {
        if (origen == null || destino == null) return false;
        if (origen.sigA == null) {
            Arco nuevo = new Arco(peso, destino);
            origen.sigA = nuevo;
            return true;
        }
        if (buscarArco(origen, destino) == null) {
            Arco nuevo = new Arco(peso, destino);
            nuevo.sig = origen.sigA;
            origen.sigA.ant = nuevo;
            origen.sigA = nuevo;
            return true;
        }
        return false;
    }

    public Arco buscarArco(Vertice origen, Vertice destino) {
        Arco aux = origen.sigA;
        while (aux != null) {
            if (aux.destino == destino) {
                return aux;
            }
            aux = aux.sig;
        }
        return null;
    }

    public void agregarCalle(Vertice a, Vertice b, int peso, boolean dobleVia) {
        insertarArco(a, b, peso);
        if (dobleVia) {
            insertarArco(b, a, peso);
        }
    }

    public boolean hayCalle(Vertice a, Vertice b) {
        return buscarArco(a, b) != null;
    }

    public int contarVertices() {
        int c = 0;
        Vertice aux = inicio;
        while (aux != null) {
            c++;
            aux = aux.sig;
        }
        return c;
    }

    public void limpiarMarcas() {
        Vertice aux = inicio;
        while (aux != null) {
            aux.marca = false;
            aux = aux.sig;
        }
    }

    public void profundidad(Vertice v, DefaultListModel<String> listModel) {
        if (v == null || v.marca) {
            return;
        }
        v.marca = true;
        Arco aux = v.sigA;
        while (aux != null) {
            if (listModel != null) {
                listModel.addElement("Origen: " + v.nombre + " -> Destino: " + aux.destino.nombre + " (Peso: " + aux.peso + ")");
            }
            profundidad(aux.destino, listModel);
            aux = aux.sig;
        }
    }

    public void amplitud(DefaultListModel<String> listModel) {
        if (inicio == null) {
            return;
        }
        Vertice temp = inicio;
        while (temp != null) {
            listModel.addElement("Vértice: " + temp.nombre);
            Arco aux = temp.sigA;
            while (aux != null) {
                listModel.addElement("   Destino: " + aux.destino.nombre + " (Peso: " + aux.peso + ")");
                aux = aux.sig;
            }
            listModel.addElement("-----------");
            temp = temp.sig;
        }
    }

    public synchronized ArrayList<Vertice> calcularRuta(Vertice origen, Vertice destino, int[] costoTotal) {
        ArrayList<Vertice> nodos = new ArrayList<>();
        Vertice aux = inicio;
        while (aux != null) {
            nodos.add(aux);
            aux = aux.sig;
        }

        int n = nodos.size();
        int[] dist = new int[n];
        int[] ant = new int[n];
        boolean[] visitado = new boolean[n];

        for (int i = 0; i < n; i++) {
            dist[i] = INFINITO;
            ant[i] = -1;
        }

        int idxOrigen = nodos.indexOf(origen);
        int idxDestino = nodos.indexOf(destino);
        if (idxOrigen == -1 || idxDestino == -1) return null;

        dist[idxOrigen] = 0;

        for (int paso = 0; paso < n; paso++) {
            int u = -1;
            for (int i = 0; i < n; i++) {
                if (!visitado[i] && (u == -1 || dist[i] < dist[u])) {
                    u = i;
                }
            }
            if (u == -1 || dist[u] == INFINITO) break;
            visitado[u] = true;

            Vertice vActual = nodos.get(u);
            Arco arco = vActual.sigA;
            while (arco != null) {
                int vIdx = nodos.indexOf(arco.destino);
                if (vIdx != -1 && dist[u] + arco.peso < dist[vIdx]) {
                    dist[vIdx] = dist[u] + arco.peso;
                    ant[vIdx] = u;
                }
                arco = arco.sig;
            }
        }

        if (dist[idxDestino] == INFINITO) {
            costoTotal[0] = INFINITO;
            return null;
        }

        costoTotal[0] = dist[idxDestino];
        ArrayList<Vertice> camino = new ArrayList<>();
        int actual = idxDestino;
        while (actual != -1) {
            camino.add(0, nodos.get(actual));
            actual = ant[actual];
        }
        return camino;
    }

    public boolean esConexo() {
        limpiarMarcas();
        if (inicio == null) return true;
        profundidad(inicio, null);
        Vertice aux = inicio;
        while (aux != null) {
            if (!aux.marca) return false;
            aux = aux.sig;
        }
        return true;
    }

    public boolean esFuertementeConexo() {
        Vertice v = inicio;
        while (v != null) {
            limpiarMarcas();
            profundidad(v, null);
            Vertice check = inicio;
            while (check != null) {
                if (!check.marca) return false;
                check = check.sig;
            }
            v = v.sig;
        }
        return true;
    }
}
