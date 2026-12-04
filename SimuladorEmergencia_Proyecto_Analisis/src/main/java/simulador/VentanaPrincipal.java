package simulador;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Random;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

public class VentanaPrincipal extends JFrame implements ActionListener {
    public Ciudad ciudad;
    public Emergencia[] emergencias = new Emergencia[3];
    public int activaciones = 0;

    private ListaCircularDoble historial = new ListaCircularDoble();
    private Random azar = new Random();

    private PanelCiudad panel;
    private JButton btnGenerar;
    private JButton btnNuevoMapa;
    private JButton btnPrimera;
    private JButton btnAnterior;
    private JButton btnSiguiente;
    private JButton btnUltima;
    private JLabel lblContador;
    private JLabel lblPosicion;
    private DefaultListModel<String> listModel;
    private JList<String> listaBitacora;
    private JTextArea areaHistorial;

    public VentanaPrincipal() {
        super("Simulador de atención de emergencias");
        ciudad = new Ciudad();
        panel = new PanelCiudad(this);
        crearInterfaz();

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);

        mostrarRegistro();
        escribir("Grafo creado (" + ciudad.nombreCiudad + ") con " + ciudad.grafo.contarVertices() + " vértices.");
        for (Sede s : ciudad.sedes) {
            escribir("   Sede " + s.nombre + " (" + Ciudad.NOMBRE_SERVICIO[s.tipo] + ") en nodo: " + s.ubicacion.nombre);
        }
    }

    private void crearInterfaz() {
        setLayout(new BorderLayout(5, 5));

        JPanel arriba = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnGenerar = new JButton("Generar emergencia");
        btnNuevoMapa = new JButton("Cambiar mapa");
        lblContador = new JLabel("   Emergencias generadas: 0 / 3");
        arriba.add(btnGenerar);
        arriba.add(btnNuevoMapa);
        arriba.add(lblContador);
        add(arriba, BorderLayout.NORTH);

        add(panel, BorderLayout.CENTER);

        // Derecha: Bitácora usando DefaultListModel
        listModel = new DefaultListModel<>();
        listaBitacora = new JList<>(listModel);
        listaBitacora.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scroll = new JScrollPane(listaBitacora);
        scroll.setPreferredSize(new Dimension(320, 100));
        scroll.setBorder(BorderFactory.createTitledBorder("Bitácora"));
        add(scroll, BorderLayout.EAST);

        // Abajo: Historial (lista circular doble)
        JPanel abajo = new JPanel(new BorderLayout());
        abajo.setBorder(BorderFactory.createTitledBorder("Historial de emergencias (lista circular doble)"));
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnPrimera = new JButton("Primera");
        btnAnterior = new JButton("Anterior");
        btnSiguiente = new JButton("Siguiente");
        btnUltima = new JButton("Última");
        lblPosicion = new JLabel();
        botones.add(btnPrimera);
        botones.add(btnAnterior);
        botones.add(btnSiguiente);
        botones.add(btnUltima);
        botones.add(lblPosicion);

        areaHistorial = new JTextArea(5, 40);
        areaHistorial.setEditable(false);
        areaHistorial.setFont(new Font("Monospaced", Font.PLAIN, 12));
        abajo.add(botones, BorderLayout.NORTH);
        abajo.add(areaHistorial, BorderLayout.CENTER);
        add(abajo, BorderLayout.SOUTH);

        btnGenerar.addActionListener(this);
        btnNuevoMapa.addActionListener(this);
        btnPrimera.addActionListener(this);
        btnAnterior.addActionListener(this);
        btnSiguiente.addActionListener(this);
        btnUltima.addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnGenerar) {
            generarEmergencia();
        } else if (e.getSource() == btnNuevoMapa) {
            cambiarMapa();
        } else if (e.getSource() == btnPrimera) {
            historial.primera();
            mostrarRegistro();
        } else if (e.getSource() == btnAnterior) {
            historial.anterior();
            mostrarRegistro();
        } else if (e.getSource() == btnSiguiente) {
            historial.siguiente();
            mostrarRegistro();
        } else if (e.getSource() == btnUltima) {
            historial.ultima();
            mostrarRegistro();
        }
    }

    private void cambiarMapa() {
        for (int i = 0; i < activaciones; i++) {
            if (emergencias[i] != null && !emergencias[i].terminada) {
                JOptionPane.showMessageDialog(this, "Espera a que terminen las emergencias activas para cambiar de mapa.");
                return;
            }
        }
        activaciones = 0;
        emergencias = new Emergencia[3];
        lblContador.setText("   Emergencias generadas: 0 / 3");

        ciudad.generarMapaEstiloGTA();
        listModel.clear();
        escribir("Nuevo grafo generado (" + ciudad.nombreCiudad + ") con " + ciudad.grafo.contarVertices() + " vértices.");
        for (Sede s : ciudad.sedes) {
            escribir("   Sede " + s.nombre + " (" + Ciudad.NOMBRE_SERVICIO[s.tipo] + ") en nodo: " + s.ubicacion.nombre);
        }
        panel.repaint();
    }

    private void generarEmergencia() {
        if (activaciones >= 3) {
            escribir("Límite alcanzado: solo se permiten 3 emergencias. No se creó otro incidente.");
            JOptionPane.showMessageDialog(this, "Ya se generaron las 3 emergencias permitidas.",
                    "Límite de emergencias", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int disponibles = 3 - activaciones;
        // Genera entre 2 y 3 incidentes simultáneos al presionar el botón (o los restantes hasta 3)
        int cantidadCrear = (disponibles >= 2) ? (2 + azar.nextInt(disponibles - 1)) : 1;

        for (int k = 0; k < cantidadCrear; k++) {
            int tipo = azar.nextInt(3);
            Vertice destino = elegirVerticeLibre();
            activaciones++;

            Emergencia emergencia = new Emergencia(activaciones, tipo, destino, ciudad, historial, this);
            emergencias[activaciones - 1] = emergencia;
            emergencia.start();
        }

        lblContador.setText("   Emergencias generadas: " + activaciones + " / 3");
        panel.repaint();
    }

    private Vertice elegirVerticeLibre() {
        Vertice v;
        boolean libre;
        do {
            v = ciudad.obtenerVerticeAlAzar();
            libre = !ciudad.esSede(v);
            for (int i = 0; i < activaciones; i++) {
                if (emergencias[i] != null && !emergencias[i].terminada && emergencias[i].ubicacion == v) {
                    libre = false;
                }
            }
        } while (!libre);
        return v;
    }

    public void mostrarRegistro() {
        NodoHistorial n = historial.actual;
        if (n == null) {
            areaHistorial.setText("El historial está vacío: todavía no hay emergencias registradas.");
            lblPosicion.setText("   Registro 0 de 0");
        } else {
            areaHistorial.setText(
                    "ID: E" + n.id + "      Tipo: " + Ciudad.NOMBRE_EMERGENCIA[n.tipo]
                    + "      Ubicación: nodo " + n.ubicacion + "\n"
                    + "Sede de salida: " + n.sedeSalida
                    + "      Sede de destino al regresar: " + n.sedeRegreso + "\n"
                    + "Resultado: " + n.resultado + "\n"
                    + "Enlaces -> anterior: E" + n.ant.id + "   siguiente: E" + n.sig.id);
            lblPosicion.setText("   Registro " + historial.posicionActual() + " de " + historial.cantidad);
        }
    }

    public void escribir(String texto) {
        SwingUtilities.invokeLater(() -> {
            listModel.addElement(texto);
            listaBitacora.ensureIndexIsVisible(listModel.getSize() - 1);
        });
    }

    public void repintar() {
        panel.repaint();
    }
}
