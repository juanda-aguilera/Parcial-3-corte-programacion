package com.gitb.juandaaguilera.nominalibre;

import com.gitb.juandaaguilera.nominalibre.excepciones.PersistenciaException;
import com.gitb.juandaaguilera.nominalibre.patron.AlertaObserver;
import com.gitb.juandaaguilera.nominalibre.patron.ContabilidadObserver;
import com.gitb.juandaaguilera.nominalibre.patron.Liquidador;
import com.gitb.juandaaguilera.nominalibre.persistencia.InicializadorBD;
import com.gitb.juandaaguilera.nominalibre.persistencia.LiquidacionDAOJdbc;
import com.gitb.juandaaguilera.nominalibre.persistencia.TrabajadorDAOJdbc;
import com.gitb.juandaaguilera.nominalibre.servicio.GestorNomina;
import com.gitb.juandaaguilera.nominalibre.vista.VentanaPrincipal;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class NominaLibre {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
            }

            try {
                InicializadorBD.inicializar();
            } catch (PersistenciaException e) {
                JOptionPane.showMessageDialog(null, e.getMessage(), "Base de datos", JOptionPane.ERROR_MESSAGE);
            }

            Liquidador liquidador = new Liquidador(new LiquidacionDAOJdbc());
            ContabilidadObserver contabilidad = new ContabilidadObserver();
            AlertaObserver alerta = new AlertaObserver((titulo, mensaje) ->
                    JOptionPane.showMessageDialog(null, mensaje, titulo, JOptionPane.WARNING_MESSAGE));
            liquidador.agregarObservador(contabilidad);
            liquidador.agregarObservador(alerta);

            GestorNomina gestor = new GestorNomina(new TrabajadorDAOJdbc(), new LiquidacionDAOJdbc(), liquidador);
            new VentanaPrincipal(gestor, liquidador, alerta, contabilidad).setVisible(true);
        });
    }
}
