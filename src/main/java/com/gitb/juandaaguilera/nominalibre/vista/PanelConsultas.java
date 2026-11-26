package com.gitb.juandaaguilera.nominalibre.vista;

import com.gitb.juandaaguilera.nominalibre.excepciones.NominaException;
import com.gitb.juandaaguilera.nominalibre.modelo.Trabajador;
import com.gitb.juandaaguilera.nominalibre.persistencia.ResumenNomina;
import com.gitb.juandaaguilera.nominalibre.servicio.GestorNomina;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

class PanelConsultas extends JPanel {
    private final GestorNomina gestor;
    private final JComboBox<String> cbMes = new JComboBox<>(Formato.MESES);
    private final JSpinner spAnio = new JSpinner(new SpinnerNumberModel(LocalDate.now().getYear(), 2000, 2100, 1));
    private final JTable tabla = new JTable();
    private final JLabel lblResultado = new JLabel(" ");
    private final JScrollPane scroll = new JScrollPane(tabla);

    PanelConsultas(GestorNomina gestor) {
        this.gestor = gestor;
        cbMes.setSelectedIndex(LocalDate.now().getMonthValue() - 1);
        construir();
    }

    private void construir() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filtros.setBorder(BorderFactory.createTitledBorder("Mes a consultar"));
        spAnio.setEditor(new JSpinner.NumberEditor(spAnio, "#"));
        JButton btnTotal = new JButton("a) Total de la nómina por tipo");
        JButton btnSinPago = new JButton("b) Trabajadores sin pago en el mes");
        filtros.add(new JLabel("Mes:"));
        filtros.add(cbMes);
        filtros.add(new JLabel("Año:"));
        filtros.add(spAnio);
        filtros.add(btnTotal);
        filtros.add(btnSinPago);

        tabla.setRowHeight(22);
        tabla.setDefaultEditor(Object.class, null);
        scroll.setBorder(BorderFactory.createTitledBorder("Resultado"));

        add(filtros, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(lblResultado, BorderLayout.SOUTH);

        btnTotal.addActionListener(e -> consultarTotal());
        btnSinPago.addActionListener(e -> consultarSinPago());
    }

    private YearMonth periodo() {
        return YearMonth.of((Integer) spAnio.getValue(), cbMes.getSelectedIndex() + 1);
    }

    private void consultarTotal() {
        try {
            YearMonth p = periodo();
            List<ResumenNomina> filas = gestor.totalNominaPorTipo(p);
            DefaultTableModel m = new DefaultTableModel(
                    new String[]{"Tipo de trabajador", "Pagos", "Total pago", "Total bono", "Total nómina"}, 0);
            double granTotal = 0;
            for (ResumenNomina r : filas) {
                m.addRow(new Object[]{r.getTipo(), r.getCantidad(), Formato.pesos(r.getTotalPago()),
                    Formato.pesos(r.getTotalBono()), Formato.pesos(r.getTotal())});
                granTotal += r.getTotal();
            }
            tabla.setModel(m);
            scroll.setBorder(BorderFactory.createTitledBorder("Total de la nómina de " + p + " por tipo"));
            lblResultado.setText(filas.isEmpty()
                    ? "No hay pagos liquidados en " + p + "."
                    : "Total de la nómina de " + p + ": " + Formato.pesos(granTotal));
        } catch (NominaException e) {
            error(e.getMessage());
        }
    }

    private void consultarSinPago() {
        try {
            YearMonth p = periodo();
            List<Trabajador> lista = gestor.trabajadoresSinPago(p);
            DefaultTableModel m = new DefaultTableModel(
                    new String[]{"Documento", "Nombre", "Tipo", "Fecha ingreso"}, 0);
            for (Trabajador t : lista) {
                m.addRow(new Object[]{t.getDocumento(), t.getNombre(), t.getTipo(), t.getFechaIngreso()});
            }
            tabla.setModel(m);
            scroll.setBorder(BorderFactory.createTitledBorder("Trabajadores sin pago liquidado en " + p));
            lblResultado.setText(lista.isEmpty()
                    ? "Todos los trabajadores tienen pago liquidado en " + p + "."
                    : lista.size() + " trabajador(es) sin pago en " + p + ".");
        } catch (NominaException e) {
            error(e.getMessage());
        }
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "No se pudo completar la consulta", JOptionPane.ERROR_MESSAGE);
    }
}
