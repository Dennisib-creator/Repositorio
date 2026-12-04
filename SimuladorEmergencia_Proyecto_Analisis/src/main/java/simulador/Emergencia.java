package simulador;

import java.util.ArrayList;
import javax.swing.SwingUtilities;

public class Emergencia extends Thread {
    public int id;
    public int tipo;
    public Vertice ubicacion;
    public String estado = "Esperando";
    public int unidadX, unidadY;
    public boolean unidadVisible = false;
    public ArrayList<Vertice> ruta = null;
    public boolean atendida = false;
    public boolean terminada = false;

    private Ciudad ciudad;
    private Grafo grafo;
    private ListaCircularDoble historial;
    private VentanaPrincipal ventana;

    public Emergencia(int id, int tipo, Vertice ubicacion, Ciudad ciudad,
                      ListaCircularDoble historial, VentanaPrincipal ventana) {
        this.id = id;
        this.tipo = tipo;
        this.ubicacion = ubicacion;
        this.ciudad = ciudad;
        this.grafo = ciudad.grafo;
        this.historial = historial;
        this.ventana = ventana;
    }

    @Override
    public void run() {
        String nombre = "E" + id;
        String sedeSalida = "-";
        String sedeRegreso = "-";
        String resultado;

        estado = "Buscando sede";
        ventana.escribir(nombre + ": " + Ciudad.NOMBRE_EMERGENCIA[tipo] + " en el nodo " + ubicacion.nombre
                + ". Buscando sede de " + Ciudad.NOMBRE_SERVICIO[tipo] + " con menor costo:");

        // 1) Seleccionar y reservar sede disponible con menor costo
        Sede elegida = null;
        ArrayList<Vertice> mejorRutaIda = null;
        int mejorCosto = Grafo.INFINITO;

        synchronized (ciudad.sedes) {
            // Primero busca entre las sedes disponibles del mismo tipo
            for (Sede s : ciudad.sedes) {
                if (s.tipo == tipo && s.disponible) {
                    int[] costo = new int[1];
                    ArrayList<Vertice> camino = grafo.calcularRuta(s.ubicacion, ubicacion, costo);
                    if (camino != null) {
                        ventana.escribir("   " + s.nombre + " (disponible) -> incidente: costo " + costo[0]);
                        if (costo[0] < mejorCosto) {
                            mejorCosto = costo[0];
                            elegida = s;
                            mejorRutaIda = camino;
                        }
                    }
                }
            }
            // Si todas estuvieran ocupadas (ej. 3 del mismo tipo), usa la más cercana de ese tipo
            if (elegida == null) {
                for (Sede s : ciudad.sedes) {
                    if (s.tipo == tipo) {
                        int[] costo = new int[1];
                        ArrayList<Vertice> camino = grafo.calcularRuta(s.ubicacion, ubicacion, costo);
                        if (camino != null && costo[0] < mejorCosto) {
                            mejorCosto = costo[0];
                            elegida = s;
                            mejorRutaIda = camino;
                        }
                    }
                }
            }
            if (elegida != null) {
                elegida.disponible = false;
            }
        }

        if (elegida == null) {
            estado = "SIN RUTA DE IDA";
            resultado = "No atendida: sin ruta de ida";
            ventana.escribir(nombre + ": ninguna sede puede llegar al incidente.");
            esperar(2500);
        } else {
            sedeSalida = elegida.nombre;
            ventana.escribir(nombre + ": sale " + sedeSalida + " -> ruta: " + textoRuta(mejorRutaIda)
                    + " (costo " + mejorCosto + ")");

            // 2) Ida y atención
            estado = "En camino";
            recorrer(mejorRutaIda);
            ruta = null;
            estado = "Atendiendo";
            ventana.escribir(nombre + ": atendiendo en el nodo " + ubicacion.nombre + "...");
            ventana.repintar();
            esperar(2200);
            atendida = true;

            // Libera la sede de salida para futuras emergencias
            synchronized (ciudad.sedes) {
                elegida.disponible = true;
            }

            // 3) Regreso a sede más cercana
            estado = "Calculando regreso";
            Sede destino = null;
            ArrayList<Vertice> mejorRutaVuelta = null;
            int mejorCostoVuelta = Grafo.INFINITO;
            ventana.escribir(nombre + ": calculando regreso desde el nodo " + ubicacion.nombre + ":");

            for (Sede s : ciudad.sedes) {
                if (s.tipo == tipo) {
                    int[] costo = new int[1];
                    ArrayList<Vertice> camino = grafo.calcularRuta(ubicacion, s.ubicacion, costo);
                    if (camino == null) {
                        ventana.escribir("   incidente -> " + s.nombre + ": SIN RUTA");
                    } else {
                        ventana.escribir("   incidente -> " + s.nombre + ": costo " + costo[0]);
                        if (costo[0] < mejorCostoVuelta) {
                            mejorCostoVuelta = costo[0];
                            destino = s;
                            mejorRutaVuelta = camino;
                        }
                    }
                }
            }

            if (destino == null) {
                estado = "SIN RUTA DE REGRESO";
                resultado = "Atendida, sin ruta de regreso";
                ventana.escribir(nombre + ": no hay ruta de regreso a ninguna sede.");
                esperar(2000);
            } else {
                sedeRegreso = destino.nombre;
                ventana.escribir(nombre + ": regresa a " + sedeRegreso + " -> ruta: "
                        + textoRuta(mejorRutaVuelta) + " (costo " + mejorCostoVuelta + ")");
                estado = "Regresando";
                recorrer(mejorRutaVuelta);
                resultado = "Atendida";
            }
        }

        // 4) Guardar en lista circular doble
        unidadVisible = false;
        ruta = null;
        atendida = true;
        estado = "Finalizada";

        final String sSal = sedeSalida;
        final String sReg = sedeRegreso;
        final String resFinal = resultado;

        SwingUtilities.invokeLater(() -> {
            historial.insertarFinal(id, tipo, ubicacion.nombre, sSal, sReg, resFinal);
            ventana.mostrarRegistro();
        });

        ventana.escribir(nombre + ": registrada en lista circular doble -> " + resultado);
        ventana.repintar();
        terminada = true;
    }

    private void recorrer(ArrayList<Vertice> camino) {
        ruta = camino;
        unidadX = camino.get(0).x;
        unidadY = camino.get(0).y;
        unidadVisible = true;
        ventana.repintar();

        int pasos = 45;
        for (int k = 0; k < camino.size() - 1; k++) {
            int x1 = camino.get(k).x;
            int y1 = camino.get(k).y;
            int x2 = camino.get(k + 1).x;
            int y2 = camino.get(k + 1).y;
            for (int p = 1; p <= pasos; p++) {
                unidadX = x1 + (x2 - x1) * p / pasos;
                unidadY = y1 + (y2 - y1) * p / pasos;
                ventana.repintar();
                esperar(22);
            }
        }
    }

    private void esperar(int ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
        }
    }

    private String textoRuta(ArrayList<Vertice> camino) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < camino.size(); i++) {
            if (i > 0) sb.append(" > ");
            sb.append(camino.get(i).nombre);
        }
        return sb.toString();
    }
}
