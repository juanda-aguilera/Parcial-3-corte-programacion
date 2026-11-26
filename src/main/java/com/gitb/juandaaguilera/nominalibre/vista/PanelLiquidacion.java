package com.gitb.juandaaguilera.nominalibre.vista;

import com.gitb.juandaaguilera.nominalibre.excepciones.NominaException;
import com.gitb.juandaaguilera.nominalibre.modelo.Liquidacion;
import com.gitb.juandaaguilera.nominalibre.modelo.Trabajador;
import com.gitb.juandaaguilera.nominalibre.patron.AlertaObserver;
import com.gitb.juandaaguilera.nominalibre.patron.ContabilidadObserver;
import com.gitb.juandaaguilera.nominalibre.patron.Liquidador;
import com.gitb.juandaaguilera.nominalibre.servicio.GestorNomina;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

class PanelLiquidacion extends JPanel {
    private final GestorNomina gestor;
    private final Liquidador liquidador;
    private final AlertaObserver alerta;
    private final ContabilidadObserver contabilidad;
    private final Runnable alCambiarDatos;

    private final JComboBox<Trabajador> cbTrabajador = new JComboBox<>();
    private final JComboBox<String> cbMes = new JComboBox<>(Formato.MESES);
    private final JSpinner spAnio = new JSpinner(new SpinnerNumberModel(LocalDate.now().getYear(), 2000, 2100, 1));
    private final JTextField txtFecha = new JTextField(10);
    private final JTextField txtHoras = new JTextField(6);
    private final JCheckBox chkAlerta = new JCheckBox("Alerta de pagos mayores a $ 8.000.000 activa", true);
    private final JLabel lblContabilidad = new JLabel();

    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"ID", "Documento", "Nombre", "Tipo", "Mes", "Fecha liquidación",
                "Horas", "Pago", "Bono", "Total"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modelo);
    private List<Liquidacion> pagos = new ArrayList<>();

    PanelLiquidacion(GestorNomina gestor, Liquidador liquidador, AlertaObserver alerta,
            ContabilidadObserver contabilidad, Runnable alCambiarDatos) {
        this.gestor = gestor;
        this.liquidador = liquidador;
        this.alerta = alerta;
        this.contabilidad = contabilidad;
        this.alCambiarDatos = alCambiarDatos;
        cbMes.setSelectedIndex(LocalDate.now().getMonthValue() - 1);
        construir();
        actualizarFechaSugerida();
        actualizarContabilidad();
    }

    private void construir() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Liquidar pago del mes"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(3, 5, 3, 5);
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0; c.gridy = 0; form.add(new JLabel("Trabajador:"), c);
        c.gridx = 1; c.gridwidth = 5; form.add(cbTrabajador, c);
        c.gridwidth = 1;
        c.gridx = 0; c.gridy = 1; form.add(new JLabel("Mes:"), c);
        c.gridx = 1; form.add(cbMes, c);
        c.gridx = 2; form.add(new JLabel("Año:"), c);
        c.gridx = 3; spAnio.setEditor(new JSpinner.NumberEditor(spAnio, "#")); form.add(spAnio, c);
        c.gridx = 4; form.add(new JLabel("Fecha de liquidación (AAAA-MM-DD):"), c);
        c.gridx = 5; form.add(txtFecha, c);
        c.gridx = 0; c.gridy = 2; form.add(new JLabel("Horas del mes:"), c);
        c.gridx = 1; form.add(txtHoras, c);
        c.gridx = 2; c.gridwidth = 4; form.add(new JLabel("(solo para empleados por horas)"), c);

        JButton btnLiquidar = new JButton("Liquidar trabajador");
        JButton btnTodos = new JButton("Liquidar a todos en el mes");
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botones.add(btnLiquidar);
        botones.add(btnTodos);
        botones.add(chkAlerta);
        c.gridx = 0; c.gridy = 3; c.gridwidth = 6; form.add(botones, c);
        c.gridy = 4; form.add(lblContabilidad, c);

        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setRowHeight(22);
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createTitledBorder("Pagos liquidados (leídos de la base de datos)"));

        JButton btnEliminar = new JButton("Eliminar pago seleccionado");
        JPanel sur = new JPanel(new FlowLayout(FlowLayout.LEFT));
        sur.add(btnEliminar);

        add(form, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(sur, BorderLayout.SOUTH);

        cbTrabajador.addActionListener(e -> cargarHorasDelTrabajador());
        cbMes.addActionListener(e -> actualizarFechaSugerida());
        spAnio.addChangeListener(e -> actualizarFechaSugerida());
        btnLiquidar.addActionListener(e -> liquidar());
        btnTodos.addActionListener(e -> liquidarTodos());
        chkAlerta.addActionListener(e -> cambiarAlerta());
        btnEliminar.addActionListener(e -> eliminarPago());
    }

    private YearMonth periodoSeleccionado() {
        return YearMonth.of((Integer) spAnio.getValue(), cbMes.getSelectedIndex() + 1);
    }

    private void actualizarFechaSugerida() {
        txtFecha.setText(periodoSeleccionado().atEndOfMonth().toString());
    }

    private void cargarHorasDelTrabajador() {
        Trabajador t = (Trabajador) cbTrabajador.getSelectedItem();
        boolean usaHoras = t != null && t.getTipo().usaHoras();
        txtHoras.setEnabled(usaHoras);
        txtHoras.setText(usaHoras ? String.valueOf(t.getHorasMes()) : "");
    }

    private void liquidar() {
        Trabajador t = (Trabajador) cbTrabajador.getSelectedItem();
        if (t == null) {
            error("No hay trabajadores registrados para liquidar.");
            return;
        }
        try {
            LocalDate fecha = Formato.leerFecha(txtFecha.getText(), "Fecha de liquidación");
            Integer horas = t.getTipo().usaHoras() ? Formato.leerEntero(txtHoras.getText(), "Horas del mes") : null;
            Liquidacion l = gestor.liquidar(t.getDocumento(), periodoSeleccionado(), fecha, horas);
            info(String.format("Pago liquidado para %s (%s)%nPago: %s%nBono: %s%nTotal: %s",
                    t.getNombre(), l.getPeriodo(), Formato.pesos(l.getPago()),
                    Formato.pesos(l.getBono()), Formato.pesos(l.getTotal())));
            alCambiarDatos.run();
        } catch (NominaException e) {
            error(e.getMessage());
        } catch (RuntimeException e) {
            error("Error inesperado: " + e.getMessage());
        }
    }

    private void liquidarTodos() {
        try {
            LocalDate fecha = Formato.leerFecha(txtFecha.getText(), "Fecha de liquidación");
            List<String> errores = gestor.liquidarTodos(periodoSeleccionado(), fecha);
            alCambiarDatos.run();
            if (errores.isEmpty()) {
                info("Se liquidó a todos los trabajadores para " + periodoSeleccionado() + ".");
            } else {
                error("Algunos trabajadores no se liquidaron:\n" + String.join("\n", errores));
            }
        } catch (NominaException e) {
            error(e.getMessage());
        }
    }

    private void cambiarAlerta() {
        if (chkAlerta.isSelected()) {
            liquidador.agregarObservador(alerta);
        } else {
            liquidador.quitarObservador(alerta);
        }
        actualizarContabilidad();
    }

    private void eliminarPago() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            error("Seleccione en la tabla el pago que desea eliminar.");
            return;
        }
        Liquidacion l = pagos.get(tabla.convertRowIndexToModel(fila));
        int r = JOptionPane.showConfirmDialog(this,
                "¿Eliminar el pago de " + l.getTrabajador().getNombre() + " del mes " + l.getPeriodo() + "?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            gestor.eliminarPago(l.getId());
            alCambiarDatos.run();
        } catch (NominaException e) {
            error(e.getMessage());
        }
    }

    private void actualizarContabilidad() {
        lblContabilidad.setText(String.format(
                "Contabilidad (sesión): %d pagos, total %s    |    Alerta: %s, alertas generadas: %d",
                contabilidad.getCantidadPagos(), Formato.pesos(contabilidad.getTotalSesion()),
                liquidador.tieneObservador(alerta) ? "activa" : "QUITADA", alerta.getAlertasGeneradas()));
    }

    void refrescar() {
        try {
            Object seleccionado = cbTrabajador.getSelectedItem();
            String docSeleccionado = seleccionado == null ? null : ((Trabajador) seleccionado).getDocumento();
            cbTrabajador.removeAllItems();
            for (Trabajador t : gestor.listarTrabajadores()) {
                cbTrabajador.addItem(t);
                if (t.getDocumento().equals(docSeleccionado)) {
                    cbTrabajador.setSelectedItem(t);
                }
            }
            cargarHorasDelTrabajador();

            pagos = gestor.listarPagos();
            modelo.setRowCount(0);
            for (Liquidacion l : pagos) {
                Trabajador t = l.getTrabajador();
                modelo.addRow(new Object[]{l.getId(), t.getDocumento(), t.getNombre(), t.getTipo(),
                    l.getPeriodo(), l.getFechaLiquidacion(), t.getTipo().usaHoras() ? t.getHorasMes() : "-",
                    Formato.pesos(l.getPago()), Formato.pesos(l.getBono()), Formato.pesos(l.getTotal())});
            }
        } catch (NominaException e) {
            error(e.getMessage());
        }
        actualizarContabilidad();
    }

    private void info(String msg) {
        JOptionPane.showMessageDialog(this, msg, "NóminaLibre", JOptionPane.INFORMATION_MESSAGE);
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "No se pudo completar la operación", JOptionPane.ERROR_MESSAGE);
    }
}
