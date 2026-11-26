package com.gitb.juandaaguilera.nominalibre.vista;

import com.gitb.juandaaguilera.nominalibre.excepciones.NominaException;
import com.gitb.juandaaguilera.nominalibre.modelo.TipoTrabajador;
import com.gitb.juandaaguilera.nominalibre.modelo.Trabajador;
import com.gitb.juandaaguilera.nominalibre.servicio.GestorNomina;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

class PanelTrabajadores extends JPanel {
    private final GestorNomina gestor;
    private final Runnable alCambiarDatos;

    private final JComboBox<TipoTrabajador> cbTipo = new JComboBox<>(TipoTrabajador.values());
    private final JTextField txtDocumento = new JTextField(14);
    private final JTextField txtNombre = new JTextField(22);
    private final JTextField txtIngreso = new JTextField(10);
    private final JTextField txtSalarioBase = new JTextField(12);
    private final JTextField txtValorContrato = new JTextField(12);
    private final JTextField txtValorHora = new JTextField(12);
    private final JTextField txtHoras = new JTextField(6);
    private final JLabel lblModo = new JLabel("Nuevo trabajador");

    private final Map<TipoTrabajador, JTextField> campoValorBase = new EnumMap<>(TipoTrabajador.class);

    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"Documento", "Nombre", "Tipo", "Ingreso", "Salario / contrato / v. hora",
                "Horas mes", "Pago del mes"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modelo);
    private List<Trabajador> trabajadores = new ArrayList<>();
    private String documentoEnEdicion;

    PanelTrabajadores(GestorNomina gestor, Runnable alCambiarDatos) {
        this.gestor = gestor;
        this.alCambiarDatos = alCambiarDatos;
        campoValorBase.put(TipoTrabajador.PLANTA, txtSalarioBase);
        campoValorBase.put(TipoTrabajador.CONTRATISTA, txtValorContrato);
        campoValorBase.put(TipoTrabajador.POR_HORAS, txtValorHora);
        construir();
        habilitarCamposDelTipo();
    }

    private void construir() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Datos del trabajador"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(3, 5, 3, 5);
        c.anchor = GridBagConstraints.WEST;

        agregar(form, c, 0, 0, "Tipo:", cbTipo);
        agregar(form, c, 2, 0, "Documento:", txtDocumento);
        agregar(form, c, 4, 0, "Nombre:", txtNombre);
        agregar(form, c, 0, 1, "Fecha ingreso (AAAA-MM-DD):", txtIngreso);
        agregar(form, c, 2, 1, "Salario base:", txtSalarioBase);
        agregar(form, c, 4, 1, "Valor del contrato:", txtValorContrato);
        agregar(form, c, 0, 2, "Valor de la hora:", txtValorHora);
        agregar(form, c, 2, 2, "Horas del mes:", txtHoras);

        JButton btnNuevo = new JButton("Nuevo / limpiar");
        JButton btnGuardar = new JButton("Guardar");
        JButton btnEliminar = new JButton("Eliminar seleccionado");
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botones.add(btnNuevo);
        botones.add(btnGuardar);
        botones.add(btnEliminar);
        botones.add(lblModo);
        c.gridx = 0;
        c.gridy = 3;
        c.gridwidth = 6;
        form.add(botones, c);

        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setRowHeight(22);
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createTitledBorder("Trabajadores registrados (seleccione uno para editarlo)"));

        add(form, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);

        cbTipo.addActionListener(e -> habilitarCamposDelTipo());
        btnNuevo.addActionListener(e -> limpiar());
        btnGuardar.addActionListener(e -> guardar());
        btnEliminar.addActionListener(e -> eliminar());
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarSeleccionado();
            }
        });
    }

    private void agregar(JPanel p, GridBagConstraints c, int x, int y, String etiqueta, java.awt.Component campo) {
        c.gridwidth = 1;
        c.gridx = x;
        c.gridy = y;
        p.add(new JLabel(etiqueta), c);
        c.gridx = x + 1;
        p.add(campo, c);
    }

    private void habilitarCamposDelTipo() {
        TipoTrabajador tipo = (TipoTrabajador) cbTipo.getSelectedItem();
        for (Map.Entry<TipoTrabajador, JTextField> entrada : campoValorBase.entrySet()) {
            boolean aplica = entrada.getKey() == tipo;
            entrada.getValue().setEnabled(aplica);
            if (!aplica) {
                entrada.getValue().setText("");
            }
        }
        txtHoras.setEnabled(tipo.usaHoras());
        if (!tipo.usaHoras()) {
            txtHoras.setText("");
        }
    }

    private Trabajador leerFormulario() throws NominaException {
        TipoTrabajador tipo = (TipoTrabajador) cbTipo.getSelectedItem();
        LocalDate ingreso = Formato.leerFecha(txtIngreso.getText(), "Fecha ingreso");
        double valorBase = Formato.leerValor(campoValorBase.get(tipo).getText(), tipo.getEtiquetaValorBase());
        int horas = tipo.usaHoras() ? Formato.leerEntero(txtHoras.getText(), "Horas del mes") : 0;
        return tipo.crear(txtDocumento.getText(), txtNombre.getText(), ingreso, valorBase, horas);
    }

    private void guardar() {
        try {
            Trabajador t = leerFormulario();
            if (documentoEnEdicion == null) {
                gestor.registrar(t);
                info("Trabajador " + t.getNombre() + " registrado.\nPago del mes: " + Formato.pesos(t.calcularPago()));
            } else {
                gestor.actualizar(t);
                info("Cambios guardados para " + t.getNombre() + ".");
            }
            limpiar();
            alCambiarDatos.run();
        } catch (NominaException e) {
            error(e.getMessage());
        } catch (RuntimeException e) {
            error("Error inesperado: " + e.getMessage());
        }
    }

    private void eliminar() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            error("Seleccione en la tabla el trabajador que desea eliminar.");
            return;
        }
        Trabajador t = trabajadores.get(tabla.convertRowIndexToModel(fila));
        int r = JOptionPane.showConfirmDialog(this,
                "¿Eliminar a " + t.getNombre() + " (" + t.getDocumento() + ")?\n"
                + "También se eliminarán sus pagos liquidados.",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            gestor.eliminar(t.getDocumento());
            limpiar();
            alCambiarDatos.run();
        } catch (NominaException e) {
            error(e.getMessage());
        }
    }

    private void cargarSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            return;
        }
        Trabajador t = trabajadores.get(tabla.convertRowIndexToModel(fila));
        cbTipo.setSelectedItem(t.getTipo());
        txtDocumento.setText(t.getDocumento());
        txtDocumento.setEnabled(false);
        txtNombre.setText(t.getNombre());
        txtIngreso.setText(t.getFechaIngreso().toString());
        campoValorBase.get(t.getTipo()).setText(String.format("%.0f", t.getValorBase()));
        if (t.getTipo().usaHoras()) {
            txtHoras.setText(String.valueOf(t.getHorasMes()));
        }
        documentoEnEdicion = t.getDocumento();
        lblModo.setText("Editando " + t.getDocumento() + " — modifique y pulse Guardar");
    }

    private void limpiar() {
        documentoEnEdicion = null;
        tabla.clearSelection();
        txtDocumento.setEnabled(true);
        txtDocumento.setText("");
        txtNombre.setText("");
        txtIngreso.setText("");
        campoValorBase.values().forEach(f -> f.setText(""));
        txtHoras.setText("");
        lblModo.setText("Nuevo trabajador");
        habilitarCamposDelTipo();
    }

    void refrescar() {
        try {
            trabajadores = gestor.listarTrabajadores();
            modelo.setRowCount(0);
            for (Trabajador t : trabajadores) {
                modelo.addRow(new Object[]{t.getDocumento(), t.getNombre(), t.getTipo(), t.getFechaIngreso(),
                    Formato.pesos(t.getValorBase()),
                    t.getTipo().usaHoras() ? t.getHorasMes() : "-", Formato.pesos(t.calcularPago())});
            }
        } catch (NominaException e) {
            error(e.getMessage());
        }
    }

    private void info(String msg) {
        JOptionPane.showMessageDialog(this, msg, "NóminaLibre", JOptionPane.INFORMATION_MESSAGE);
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "No se pudo completar la operación", JOptionPane.ERROR_MESSAGE);
    }
}
