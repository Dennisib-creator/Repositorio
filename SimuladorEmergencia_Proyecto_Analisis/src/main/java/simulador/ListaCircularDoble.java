package simulador;

public class ListaCircularDoble {
    public NodoHistorial inicio, fin, actual;
    public int cantidad = 0;

    public String insertarFinal(int id, int tipo, String ubicacion, String sedeSalida, String sedeRegreso, String resultado) {
        NodoHistorial nuevo = new NodoHistorial(id, tipo, ubicacion, sedeSalida, sedeRegreso, resultado);
        if (inicio == null) {
            fin = inicio = nuevo;
            inicio.sig = inicio;
            inicio.ant = inicio;
            actual = nuevo;
            cantidad++;
            return "Insertado";
        }

        nuevo.sig = inicio;
        inicio.ant = nuevo;
        fin.sig = nuevo;
        nuevo.ant = fin;
        fin = nuevo;
        cantidad++;
        return "Insertado";
    }

    public NodoHistorial buscarId(int id) {
        if (inicio == null) {
            return null;
        }
        NodoHistorial aux = inicio;
        while (aux != fin) {
            if (aux.id == id) {
                return aux;
            }
            aux = aux.sig;
        }
        if (aux.id == id) {
            return aux;
        }
        return null;
    }

    public void primera() {
        actual = inicio;
    }

    public void ultima() {
        actual = fin;
    }

    public void siguiente() {
        if (actual != null) {
            actual = actual.sig;
        }
    }

    public void anterior() {
        if (actual != null) {
            actual = actual.ant;
        }
    }

    public int posicionActual() {
        if (actual == null) return 0;
        int pos = 1;
        NodoHistorial aux = inicio;
        while (aux != actual) {
            aux = aux.sig;
            pos++;
        }
        return pos;
    }
}
