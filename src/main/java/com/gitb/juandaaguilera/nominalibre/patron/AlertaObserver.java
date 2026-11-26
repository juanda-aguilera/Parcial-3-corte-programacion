package com.gitb.juandaaguilera.nominalibre.patron;

import com.gitb.juandaaguilera.nominalibre.modelo.Liquidacion;

public class AlertaObserver implements LiquidacionObserver {
    public static final double LIMITE = 8_000_000;

    private final Notificador notificador;
    private int alertasGeneradas;

    public AlertaObserver(Notificador notificador) {
        this.notificador = notificador;
    }

    @Override
    public void pagoLiquidado(Liquidacion liquidacion) {
        if (liquidacion.getTotal() > LIMITE) {
            alertasGeneradas++;
            notificador.mostrar("Alerta de pago alto", String.format(
                    "El pago de %s (%s) para %s es de $%,.0f y supera $%,.0f.",
                    liquidacion.getTrabajador().getNombre(),
                    liquidacion.getTrabajador().getDocumento(),
                    liquidacion.getPeriodo(), liquidacion.getTotal(), LIMITE));
        }
    }

    public int getAlertasGeneradas() {
        return alertasGeneradas;
    }
}
