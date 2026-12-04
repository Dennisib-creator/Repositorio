package simulador;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.util.ArrayList;
import javax.swing.JPanel;

public class PanelCiudad extends JPanel {
    private VentanaPrincipal ventana;

    private static final Color COLOR_AGUA = new Color(116, 179, 206);
    private static final Color COLOR_TIERRA = new Color(224, 220, 208);
    private static final Color COLOR_BORDE_COSTA = new Color(185, 178, 160);
    private static final Color COLOR_PARQUE = new Color(152, 198, 138);
    private static final Color COLOR_CALLE_BORDE = new Color(90, 90, 95);
    private static final Color COLOR_CALLE_DOBLE = new Color(255, 255, 255);
    private static final Color COLOR_CALLE_UNA_VIA = new Color(255, 214, 102);

    public PanelCiudad(VentanaPrincipal ventana) {
        this.ventana = ventana;
        setPreferredSize(new Dimension(Ciudad.ANCHO, Ciudad.ALTO));
        setBackground(COLOR_AGUA);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        dibujarTerrenoGTA(g2);
        dibujarCalles(g2);
        dibujarRutas(g2);
        dibujarVertices(g2);
        dibujarSedes(g2);
        dibujarEmergencias(g2);
        dibujarHUD(g2);
    }

    private void dibujarTerrenoGTA(Graphics2D g) {
        for (Polygon isla : ventana.ciudad.islas) {
            g.setColor(COLOR_TIERRA);
            g.fillPolygon(isla);
            g.setColor(COLOR_BORDE_COSTA);
            g.setStroke(new BasicStroke(4));
            g.drawPolygon(isla);
        }
        g.setStroke(new BasicStroke(1));
        for (Polygon parque : ventana.ciudad.parques) {
            g.setColor(COLOR_PARQUE);
            g.fillPolygon(parque);
        }
    }

    private void dibujarCalles(Graphics2D g) {
        Grafo grafo = ventana.ciudad.grafo;
        g.setFont(new Font("SansSerif", Font.BOLD, 10));

        Vertice a = grafo.inicio;
        while (a != null) {
            Arco arco = a.sigA;
            while (arco != null) {
                Vertice b = arco.destino;
                boolean doble = grafo.hayCalle(b, a);

                if (!doble || a.nombre.compareTo(b.nombre) < 0) {
                    g.setColor(COLOR_CALLE_BORDE);
                    g.setStroke(new BasicStroke(8, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g.drawLine(a.x, a.y, b.x, b.y);

                    g.setColor(doble ? COLOR_CALLE_DOBLE : COLOR_CALLE_UNA_VIA);
                    g.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g.drawLine(a.x, a.y, b.x, b.y);

                    if (!doble) {
                        g.setColor(new Color(180, 90, 0));
                        dibujarFlecha(g, a.x, a.y, b.x, b.y, 0.55);
                    }
                    dibujarPeso(g, a, b, arco.peso);
                }
                arco = arco.sig;
            }
            a = a.sig;
        }
        g.setStroke(new BasicStroke(1));
    }

    private void dibujarFlecha(Graphics2D g, int x1, int y1, int x2, int y2, double t) {
        double angulo = Math.atan2(y2 - y1, x2 - x1);
        double px = x1 + (x2 - x1) * t;
        double py = y1 + (y2 - y1) * t;
        int[] xs = {
            (int) (px + 7 * Math.cos(angulo)),
            (int) (px + 6 * Math.cos(angulo + 2.5)),
            (int) (px + 6 * Math.cos(angulo - 2.5))
        };
        int[] ys = {
            (int) (py + 7 * Math.sin(angulo)),
            (int) (py + 6 * Math.sin(angulo + 2.5)),
            (int) (py + 6 * Math.sin(angulo - 2.5))
        };
        g.fillPolygon(xs, ys, 3);
    }

    private void dibujarPeso(Graphics2D g, Vertice a, Vertice b, int peso) {
        int cx = (a.x + b.x) / 2;
        int cy = (a.y + b.y) / 2;
        String texto = String.valueOf(peso);
        g.setColor(new Color(40, 40, 45, 200));
        g.fillRoundRect(cx - 11, cy - 7, 22, 14, 6, 6);
        g.setColor(Color.WHITE);
        g.drawString(texto, cx - 3 * texto.length(), cy + 4);
    }

    private void dibujarRutas(Graphics2D g) {
        g.setStroke(new BasicStroke(6, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 0; i < ventana.activaciones; i++) {
            Emergencia e = ventana.emergencias[i];
            if (e != null && !e.terminada) {
                ArrayList<Vertice> rutaActual = e.ruta;
                if (rutaActual != null) {
                    Color c = Ciudad.COLOR[e.tipo];
                    g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 170));
                    int off = (i - 1) * 3;
                    for (int k = 0; k < rutaActual.size() - 1; k++) {
                        Vertice v1 = rutaActual.get(k);
                        Vertice v2 = rutaActual.get(k + 1);
                        g.drawLine(v1.x + off, v1.y + off, v2.x + off, v2.y + off);
                    }
                }
            }
        }
        g.setStroke(new BasicStroke(1));
    }

    private void dibujarVertices(Graphics2D g) {
        Vertice v = ventana.ciudad.grafo.inicio;
        g.setFont(new Font("SansSerif", Font.BOLD, 10));
        while (v != null) {
            g.setColor(new Color(50, 50, 55));
            g.fillOval(v.x - 6, v.y - 6, 12, 12);
            g.setColor(Color.WHITE);
            g.drawOval(v.x - 6, v.y - 6, 12, 12);

            g.setColor(new Color(30, 30, 30));
            g.drawString(v.nombre, v.x - (v.nombre.length() * 3), v.y - 10);
            v = v.sig;
        }
    }

    private void dibujarSedes(Graphics2D g) {
        g.setFont(new Font("SansSerif", Font.BOLD, 11));
        for (Sede s : ventana.ciudad.sedes) {
            int x = s.ubicacion.x;
            int y = s.ubicacion.y;
            g.setColor(Ciudad.COLOR[s.tipo]);
            g.fillRoundRect(x - 15, y - 11, 30, 22, 8, 8);
            g.setColor(Color.WHITE);
            g.setStroke(new BasicStroke(2));
            g.drawRoundRect(x - 15, y - 11, 30, 22, 8, 8);
            g.setStroke(new BasicStroke(1));
            g.drawString(s.nombre, x - 8, y + 4);
        }
    }

    private void dibujarEmergencias(Graphics2D g) {
        for (int i = 0; i < ventana.activaciones; i++) {
            Emergencia e = ventana.emergencias[i];
            if (e == null || e.terminada) continue;

            int x = e.ubicacion.x;
            int y = e.ubicacion.y;
            Color color = Ciudad.COLOR[e.tipo];

            if (!e.atendida) {
                int[] xs = {x, x - 14, x + 14};
                int[] ys = {y - 22, y + 6, y + 6};
                g.setColor(color);
                g.fillPolygon(xs, ys, 3);
                g.setColor(Color.WHITE);
                g.drawPolygon(xs, ys, 3);
                g.setFont(new Font("SansSerif", Font.BOLD, 13));
                g.drawString("!", x - 2, y - 1);
            }

            String texto = "E" + e.id + " " + Ciudad.NOMBRE_EMERGENCIA[e.tipo] + " - " + e.estado;
            g.setFont(new Font("SansSerif", Font.BOLD, 11));
            int ancho = texto.length() * 6 + 6;
            int yLabel = y + 12 + (i * 17);
            g.setColor(new Color(30, 30, 30, 215));
            g.fillRoundRect(x - ancho / 2, yLabel, ancho, 16, 6, 6);
            g.setColor(Color.WHITE);
            g.drawString(texto, x - ancho / 2 + 4, yLabel + 12);
        }

        for (int i = 0; i < ventana.activaciones; i++) {
            Emergencia e = ventana.emergencias[i];
            if (e != null && !e.terminada && e.unidadVisible) {
                int offX = (i - 1) * 7;
                int offY = (i - 1) * 5;
                int ux = e.unidadX + offX;
                int uy = e.unidadY + offY;

                g.setColor(Ciudad.COLOR[e.tipo]);
                g.fillOval(ux - 10, uy - 10, 20, 20);
                g.setColor(Color.WHITE);
                g.setStroke(new BasicStroke(2));
                g.drawOval(ux - 10, uy - 10, 20, 20);
                g.setStroke(new BasicStroke(1));
                g.setFont(new Font("SansSerif", Font.BOLD, 9));
                g.drawString("E" + e.id, ux - 6, uy + 3);
            }
        }
    }

    private void dibujarHUD(Graphics2D g) {
        g.setColor(new Color(20, 20, 20, 190));
        g.fillRoundRect(12, 12, 190, 32, 8, 8);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 15));
        g.drawString("MAPA: " + ventana.ciudad.nombreCiudad.toUpperCase(), 22, 33);

        int x = 15;
        int y = getHeight() - 12;
        g.setFont(new Font("SansSerif", Font.BOLD, 11));
        g.setColor(new Color(20, 20, 20, 180));
        g.fillRoundRect(10, y - 14, 540, 20, 8, 8);

        g.setColor(COLOR_CALLE_DOBLE);
        g.fillRect(x, y - 7, 18, 4);
        g.setColor(Color.WHITE);
        g.drawString("Doble vía", x + 23, y);
        x += 90;

        g.setColor(COLOR_CALLE_UNA_VIA);
        g.fillRect(x, y - 7, 18, 4);
        g.setColor(Color.WHITE);
        g.drawString("Un sentido", x + 23, y);
        x += 100;

        for (int t = 0; t < 3; t++) {
            g.setColor(Ciudad.COLOR[t]);
            g.fillRoundRect(x, y - 10, 12, 12, 4, 4);
            g.setColor(Color.WHITE);
            g.drawString(Ciudad.NOMBRE_SERVICIO[t], x + 16, y);
            x += 85;
        }
    }
}
