import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.time.*;

public class InterfazReservas extends JFrame {

    // --- Infraestructura de negocio ---
    private final CanchaList cList;
    private final ReservaList rList;
    private final PoliticaReserva pol;
    private final ReservaService service;
    private final ControladorReservas ctrl;

    // --- Componentes UI ---
    private JTextField tfId, tfResponsable, tfNombreEvento, tfFecha, tfHoraIni, tfHoraFin, tfParticipantes;
    private JComboBox<TipoEvento> cbTipoEvento;
    private JCheckBox chkDeposito;
    private JButton btnCrear;

    private JTextField tfCancelarId;
    private JButton btnCancelar;

    private JButton btnReasignar;

    private JComboBox<Integer> cbCanchaConsulta;
    private JButton btnConsultar;
    private DefaultListModel<String> reservasModel;
    private JList<String> reservasList;

    public InterfazReservas() {
        super("Sistema de Reservas de Canchas - GUI");
        // --- Bootstrap del modelo/servicio (igual que en Principal) ---
        cList = new CanchaList(20);
        cList.agregar(new Cancha(1, TipoCancha.FUTBOL, 22, 150.0, 100));
        cList.agregar(new Cancha(2, TipoCancha.BALONCESTO, 10, 100.0, 100));
        cList.agregar(new Cancha(3, TipoCancha.TENIS, 4, 80.0, 100));
        cList.agregar(new Cancha(4, TipoCancha.FUTBOL, 22, 160.0, 100));

        rList = new ReservaList(1000);
        pol = new PoliticaReserva(LocalTime.of(7,0), LocalTime.of(22,0), 50.0, 4);
        service = new ReservaService(cList, rList, pol, 200);
        ctrl = new ControladorReservas(service);

        // --- UI ---
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 640);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Nueva reserva", crearPanelNuevaReserva());
        tabs.addTab("Cancelar / Reasignar", crearPanelCancelarReasignar());
        tabs.addTab("Ver por cancha", crearPanelConsulta());

        setContentPane(tabs);
    }

    // Panel para crear reserva
    private JPanel crearPanelNuevaReserva() {
        JPanel p = new JPanel(new BorderLayout(10,10));
        p.setBorder(new EmptyBorder(12,12,12,12));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6,6,6,6);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.gridx = 0; gc.gridy = 0;

        tfId = new JTextField();
        tfResponsable = new JTextField();
        tfNombreEvento = new JTextField();
        cbTipoEvento = new JComboBox<>(TipoEvento.values());
        tfFecha = new JTextField("2025-08-21");
        tfHoraIni = new JTextField("09:00");
        tfHoraFin = new JTextField("11:00");
        tfParticipantes = new JTextField("10");
        chkDeposito = new JCheckBox("Depósito pagado", true);
        btnCrear = new JButton("Crear reserva");

        addRow(form, gc, "ID (int):", tfId);
        addRow(form, gc, "Responsable:", tfResponsable);
        addRow(form, gc, "Nombre del evento:", tfNombreEvento);
        addRow(form, gc, "Tipo de evento:", cbTipoEvento);
        addRow(form, gc, "Fecha (YYYY-MM-DD):", tfFecha);
        addRow(form, gc, "Hora inicio (HH:MM):", tfHoraIni);
        addRow(form, gc, "Hora fin (HH:MM):", tfHoraFin);
        addRow(form, gc, "Participantes (int):", tfParticipantes);

        gc.gridx = 1; gc.gridy++;
        form.add(chkDeposito, gc);

        gc.gridx = 1; gc.gridy++;
        form.add(btnCrear, gc);

        btnCrear.addActionListener(this::accionCrear);

        p.add(form, BorderLayout.NORTH);
        p.add(new JLabel("Nota: si no hay cancha disponible, la solicitud se pondrá en lista de espera."), BorderLayout.SOUTH);
        return p;
    }

    // Panel para cancelar / reasignar
    private JPanel crearPanelCancelarReasignar() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(new EmptyBorder(12,12,12,12));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(8,8,8,8);
        gc.fill = GridBagConstraints.HORIZONTAL;

        tfCancelarId = new JTextField();
        btnCancelar = new JButton("Cancelar reserva");
        btnReasignar = new JButton("Reasignar desde lista de espera");

        gc.gridx = 0; gc.gridy = 0;
        p.add(new JLabel("ID de reserva a cancelar:"), gc);
        gc.gridx = 1;
        p.add(tfCancelarId, gc);

        gc.gridx = 1; gc.gridy = 1;
        p.add(btnCancelar, gc);

        gc.gridx = 1; gc.gridy = 2;
        p.add(btnReasignar, gc);

        btnCancelar.addActionListener(this::accionCancelar);
        btnReasignar.addActionListener(this::accionReasignar);

        return p;
    }

    // Panel de consulta por cancha
    private JPanel crearPanelConsulta() {
        JPanel p = new JPanel(new BorderLayout(10,10));
        p.setBorder(new EmptyBorder(12,12,12,12));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        top.add(new JLabel("Cancha:"));

        cbCanchaConsulta = new JComboBox<>();
        // llenar combo con números de cancha existentes
        for (Cancha c : cList.todas()) {
            if (c != null) cbCanchaConsulta.addItem(c.getNumero());
        }
        top.add(cbCanchaConsulta);

        btnConsultar = new JButton("Ver reservas confirmadas");
        top.add(btnConsultar);

        reservasModel = new DefaultListModel<>();
        reservasList = new JList<>(reservasModel);
        JScrollPane sp = new JScrollPane(reservasList);

        btnConsultar.addActionListener(this::accionConsultar);

        p.add(top, BorderLayout.NORTH);
        p.add(sp, BorderLayout.CENTER);
        return p;
    }

    // Helpers UI
    private void addRow(JPanel form, GridBagConstraints gc, String label, JComponent comp) {
        gc.gridx = 0;
        form.add(new JLabel(label), gc);
        gc.gridx = 1;
        form.add(comp, gc);
        gc.gridy++;
    }

    // Acciones
    private void accionCrear(ActionEvent e) {
        try {
            int id = Integer.parseInt(tfId.getText().trim());
            String responsable = tfResponsable.getText().trim();
            String nombre = tfNombreEvento.getText().trim();
            TipoEvento tipo = (TipoEvento) cbTipoEvento.getSelectedItem();
            LocalDate fecha = LocalDate.parse(tfFecha.getText().trim());
            LocalTime hi = LocalTime.parse(tfHoraIni.getText().trim());
            LocalTime hf = LocalTime.parse(tfHoraFin.getText().trim());
            int participantes = Integer.parseInt(tfParticipantes.getText().trim());
            boolean deposito = chkDeposito.isSelected();

            int genId = ctrl.crearSolicitud(id, responsable, nombre, tipo, fecha, hi, hf, participantes, deposito);
            JOptionPane.showMessageDialog(this,
                    "Solicitud registrada con ID: " + genId + "\n(Confirmada si había disponibilidad; de lo contrario, en espera)",
                    "OK", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al crear la reserva: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void accionCancelar(ActionEvent e) {
        try {
            int id = Integer.parseInt(tfCancelarId.getText().trim());
            boolean ok = ctrl.cancelar(id);
            JOptionPane.showMessageDialog(this,
                    ok ? "Reserva cancelada y se intentó reasignar desde espera."
                       : "No se pudo cancelar (no encontrada o no confirmada).",
                    ok ? "Cancelada" : "Aviso",
                    ok ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al cancelar: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void accionReasignar(ActionEvent e) {
        try {
            int n = ctrl.reasignar();
            JOptionPane.showMessageDialog(this, "Reasignadas desde espera: " + n,
                    "Reasignación", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error en reasignación: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void accionConsultar(ActionEvent e) {
        reservasModel.clear();
        Integer num = (Integer) cbCanchaConsulta.getSelectedItem();
        if (num == null) return;
        Reserva[] rs = ctrl.verReservasPorCancha(num);
        if (rs.length == 0) {
            reservasModel.addElement("Sin reservas confirmadas en la cancha " + num + ".");
        } else {
            for (Reserva r : rs) {
                String linea = String.format("ID %d | %s %s-%s | %s (%s) | Resp: %s",
                        r.getId(),
                        r.getFecha(),
                        r.getHoraInicio(), r.getHoraFin(),
                        r.getNombreEvento(), r.getTipoEvento(),
                        r.getResponsable());
                reservasModel.addElement(linea);
            }
        }
    }

    // Main
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            InterfazReservas ui = new InterfazReservas();
            ui.setVisible(true);
        });
    }
}