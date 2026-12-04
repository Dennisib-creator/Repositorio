package simulador;

import java.awt.Color;
import java.awt.Polygon;
import java.util.ArrayList;
import java.util.Random;

public class Ciudad {
    public static final String[] NOMBRE_EMERGENCIA = {"Accidente", "Incendio", "Asalto"};
    public static final String[] NOMBRE_SERVICIO = {"Hospital", "Bomberos", "Policía"};
    public static final String[] LETRA = {"H", "B", "P"};
    public static final Color[] COLOR = {
        new Color(46, 204, 113),   // Hospital: verde
        new Color(231, 76, 60),    // Bomberos: rojo
        new Color(52, 152, 219)    // Policía: azul
    };

    public static final int ANCHO = 820;
    public static final int ALTO = 520;

    public String nombreCiudad;
    public Grafo grafo;
    public ArrayList<Sede> sedes = new ArrayList<>();
    public ArrayList<Polygon> islas = new ArrayList<>();
    public ArrayList<Polygon> parques = new ArrayList<>();
    private Random azar = new Random();

    private static final String[][] ZONAS_GTA = {
        {"Grove St", "Idlewood", "Vinewood", "Santa Maria", "Downtown LS", "East Beach", "Mulholland", "Rodeo", "El Corona", "Pershing Sq", "Market", "Docks"},
        {"Ocean Beach", "Vice Point", "Little Havana", "Starfish Isl", "Downtown VC", "Washington Bch", "Leaf Links", "Escobar Int", "Prawn Island", "Little Haiti", "The Docks", "Mall"},
        {"Broker", "Dukes", "Bohan", "Algonquin", "Alderney", "Star Junction", "Hove Beach", "Cerveza Hts", "Francis Int", "Middle Park", "Battery Pt", "South Bohan"}
    };

    public Ciudad() {
        generarMapaEstiloGTA();
    }

    public void generarMapaEstiloGTA() {
        int estilo = azar.nextInt(3);
        if (estilo == 0) nombreCiudad = "Los Santos";
        else if (estilo == 1) nombreCiudad = "Vice City";
        else nombreCiudad = "Liberty City";

        do {
            grafo = new Grafo();
            islas.clear();
            parques.clear();
            sedes.clear();

            if (estilo == 0) crearMapaCostero(ZONAS_GTA[0]);
            else if (estilo == 1) crearMapaIslas(ZONAS_GTA[1]);
            else crearMapaBahia(ZONAS_GTA[2]);

        } while (!grafo.esFuertementeConexo());

        crearSedes();
    }

    private void crearMapaCostero(String[] nombres) {
        Polygon tierra = new Polygon();
        tierra.addPoint(130 + azar.nextInt(30), 25);
        tierra.addPoint(795, 25);
        tierra.addPoint(795, 495);
        tierra.addPoint(200 + azar.nextInt(40), 495);
        tierra.addPoint(160, 340);
        tierra.addPoint(95 + azar.nextInt(25), 180);
        islas.add(tierra);

        Polygon parque = new Polygon();
        parque.addPoint(430, 150);
        parque.addPoint(560, 150);
        parque.addPoint(550, 250);
        parque.addPoint(425, 240);
        parques.add(parque);

        int[][] coords = {
            {170, 110}, {320, 85},  {510, 80},  {700, 95},
            {150, 235}, {340, 210}, {620, 205}, {730, 250},
            {230, 380}, {410, 360}, {580, 370}, {710, 420}
        };

        Vertice[] v = crearNodosDesdeCoords(nombres, coords);
        conectar(v[0], v[1]); conectar(v[1], v[2]); conectar(v[2], v[3]);
        conectar(v[0], v[4]); conectar(v[1], v[5]); conectar(v[2], v[6]); conectar(v[3], v[7]);
        conectar(v[4], v[5]); conectar(v[5], v[6]); conectar(v[6], v[7]);
        conectar(v[4], v[8]); conectar(v[5], v[9]); conectar(v[6], v[10]); conectar(v[7], v[11]);
        conectar(v[8], v[9]); conectar(v[9], v[10]); conectar(v[10], v[11]);
        conectar(v[1], v[4]); conectar(v[6], v[9]);
    }

    private void crearMapaIslas(String[] nombres) {
        Polygon islaOeste = new Polygon();
        islaOeste.addPoint(55, 40);
        islaOeste.addPoint(350, 45);
        islaOeste.addPoint(365, 475);
        islaOeste.addPoint(60, 470);
        islas.add(islaOeste);

        Polygon islaEste = new Polygon();
        islaEste.addPoint(455, 40);
        islaEste.addPoint(765, 45);
        islaEste.addPoint(755, 475);
        islaEste.addPoint(445, 470);
        islas.add(islaEste);

        Polygon parque = new Polygon();
        parque.addPoint(520, 180);
        parque.addPoint(670, 180);
        parque.addPoint(670, 290);
        parque.addPoint(520, 290);
        parques.add(parque);

        int[][] coords = {
            {120, 95},  {275, 95},  {525, 95},  {695, 95},
            {115, 255}, {285, 255}, {515, 255}, {700, 255},
            {125, 415}, {280, 415}, {525, 415}, {690, 415}
        };

        Vertice[] v = crearNodosDesdeCoords(nombres, coords);
        conectar(v[0], v[1]); conectar(v[0], v[4]); conectar(v[1], v[5]);
        conectar(v[4], v[5]); conectar(v[4], v[8]); conectar(v[5], v[9]); conectar(v[8], v[9]);
        conectar(v[2], v[3]); conectar(v[2], v[6]); conectar(v[3], v[7]);
        conectar(v[6], v[7]); conectar(v[6], v[10]); conectar(v[7], v[11]); conectar(v[10], v[11]);
        conectar(v[1], v[2]);
        conectar(v[5], v[6]);
        conectar(v[9], v[10]);
    }

    private void crearMapaBahia(String[] nombres) {
        Polygon oeste = new Polygon();
        oeste.addPoint(40, 50); oeste.addPoint(245, 50); oeste.addPoint(235, 465); oeste.addPoint(45, 465);
        islas.add(oeste);

        Polygon centro = new Polygon();
        centro.addPoint(310, 35); centro.addPoint(510, 35); centro.addPoint(505, 480); centro.addPoint(315, 480);
        islas.add(centro);

        Polygon este = new Polygon();
        este.addPoint(575, 55); este.addPoint(780, 55); este.addPoint(775, 465); este.addPoint(580, 465);
        islas.add(este);

        Polygon parque = new Polygon();
        parque.addPoint(365, 195); parque.addPoint(455, 195); parque.addPoint(455, 305); parque.addPoint(365, 305);
        parques.add(parque);

        int[][] coords = {
            {100, 110}, {180, 250}, {105, 400}, {200, 390},
            {360, 95},  {460, 130}, {360, 360}, {460, 390},
            {635, 110}, {720, 230}, {630, 385}, {725, 405}
        };

        Vertice[] v = crearNodosDesdeCoords(nombres, coords);
        conectar(v[0], v[1]); conectar(v[1], v[2]); conectar(v[2], v[3]); conectar(v[1], v[3]);
        conectar(v[4], v[5]); conectar(v[4], v[6]); conectar(v[5], v[7]); conectar(v[6], v[7]);
        conectar(v[8], v[9]); conectar(v[9], v[10]); conectar(v[10], v[11]); conectar(v[8], v[10]);
        conectar(v[0], v[4]); conectar(v[3], v[6]);
        conectar(v[5], v[8]); conectar(v[7], v[10]);
    }

    private Vertice[] crearNodosDesdeCoords(String[] nombres, int[][] coords) {
        Vertice[] lista = new Vertice[coords.length];
        for (int i = 0; i < coords.length; i++) {
            int jitterX = azar.nextInt(25) - 12;
            int jitterY = azar.nextInt(25) - 12;
            int x = coords[i][0] + jitterX;
            int y = coords[i][1] + jitterY;
            grafo.insertarVertice(nombres[i], x, y);
            lista[i] = grafo.buscarVertice(nombres[i]);
        }
        return lista;
    }

    private void conectar(Vertice a, Vertice b) {
        int dx = a.x - b.x;
        int dy = a.y - b.y;
        int dist = (int) Math.sqrt(dx * dx + dy * dy);
        int peso = Math.max(20, dist / 2 + azar.nextInt(30));

        int sorteo = azar.nextInt(100);
        if (sorteo < 30) {
            grafo.agregarCalle(a, b, peso, true);   // 30% doble vía
        } else if (sorteo < 65) {
            grafo.agregarCalle(a, b, peso, false);  // 35% un sentido (a -> b)
        } else {
            grafo.agregarCalle(b, a, peso, false);  // 35% un sentido (b -> a)
        }
    }

    private void crearSedes() {
        ArrayList<Vertice> todos = new ArrayList<>();
        Vertice aux = grafo.inicio;
        while (aux != null) {
            todos.add(aux);
            aux = aux.sig;
        }

        // Siempre crea 2 sedes por cada servicio (H1, H2, B1, B2, P1, P2)
        // para que si ocurren 2 emergencias del mismo tipo salgan unidades distintas
        for (int tipo = 0; tipo < 3; tipo++) {
            for (int k = 1; k <= 2; k++) {
                Vertice elegido;
                do {
                    elegido = todos.get(azar.nextInt(todos.size()));
                } while (esSede(elegido));
                sedes.add(new Sede(LETRA[tipo] + k, tipo, elegido));
            }
        }
    }

    public boolean esSede(Vertice v) {
        for (Sede s : sedes) {
            if (s.ubicacion == v) return true;
        }
        return false;
    }

    public Vertice obtenerVerticeAlAzar() {
        ArrayList<Vertice> todos = new ArrayList<>();
        Vertice aux = grafo.inicio;
        while (aux != null) {
            todos.add(aux);
            aux = aux.sig;
        }
        return todos.get(azar.nextInt(todos.size()));
    }
}
