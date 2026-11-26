package com.gitb.juandaaguilera.nominalibre.patron;

import com.gitb.juandaaguilera.nominalibre.modelo.Liquidacion;

public interface LiquidacionObserver {
    void pagoLiquidado(Liquidacion liquidacion);
}
