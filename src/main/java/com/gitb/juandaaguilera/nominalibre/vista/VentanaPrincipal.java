package com.gitb.juandaaguilera.nominalibre.vista;

import com.gitb.juandaaguilera.nominalibre.patron.AlertaObserver;
import com.gitb.juandaaguilera.nominalibre.patron.ContabilidadObserver;
import com.gitb.juandaaguilera.nominalibre.patron.Liquidador;
import com.gitb.juandaaguilera.nominalibre.servicio.GestorNomina;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JTabbedPane;

public class VentanaPrincipal extends JFrame {
    private final ContabilidadObserver contabilidad;
    private final PanelTrabajadores panelTrabajadores;
    private final PanelLiquidacion panelLiquidacion;

    public VentanaPrincipal(GestorNomina gestor, Liquidador liquidador,
            AlertaObserver alerta, ContabilidadObserver contabilidad) {
        super("NóminaLibre — Liquidación de nómina");
        this.contabilidad = contabilidad;

        panelTrabajadores = new PanelTrabajadores(gestor, this::refrescarTodo);
        panelLiquidacion = new PanelLiquidacion(gestor, liquidador, alerta, contabilidad, this::refrescarTodo);
        PanelConsultas panelConsultas = new PanelConsultas(gestor);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Trabajadores", panelTrabajadores);
        pestanas.addTab("Liquidación y pagos", panelLiquidacion);
        pestanas.addTab("Consultas", panelConsultas);
        add(pestanas);

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                cerrar();
            }
        });
        setSize(1100, 650);
        setLocationRelativeTo(null);
        refrescarTodo();
    }

    public final void refrescarTodo() {
        panelTrabajadores.refrescar();
        panelLiquidacion.refrescar();
    }

    private void cerrar() {
        JOptionPane.showMessageDialog(this, contabilidad.resumen(),
                "Contabilidad — resumen de la sesión", JOptionPane.INFORMATION_MESSAGE);
        dispose();
        System.exit(0);
    }
}
