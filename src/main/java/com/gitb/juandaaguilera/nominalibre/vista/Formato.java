package com.gitb.juandaaguilera.nominalibre.vista;

import com.gitb.juandaaguilera.nominalibre.excepciones.DatoInvalidoException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

final class Formato {
    static final String[] MESES = {"Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio", "Julio",
        "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"};

    private static final DecimalFormat PESOS;

    static {
        DecimalFormatSymbols simbolos = new DecimalFormatSymbols();
        simbolos.setGroupingSeparator('.');
        simbolos.setDecimalSeparator(',');
        PESOS = new DecimalFormat("$ #,##0", simbolos);
    }

    private Formato() {
    }

    static String pesos(double valor) {
        return PESOS.format(valor);
    }

    static double leerValor(String texto, String campo) throws DatoInvalidoException {
        String limpio = texto == null ? "" : texto.replace("$", "").replace(" ", "").replace(".", "").replace(",", ".");
        if (limpio.isEmpty()) {
            throw new DatoInvalidoException("El campo \"" + campo + "\" es obligatorio.");
        }
        try {
            return Double.parseDouble(limpio);
        } catch (NumberFormatException e) {
            throw new DatoInvalidoException("El campo \"" + campo + "\" debe ser un número.");
        }
    }

    static int leerEntero(String texto, String campo) throws DatoInvalidoException {
        String limpio = texto == null ? "" : texto.trim();
        if (limpio.isEmpty()) {
            throw new DatoInvalidoException("El campo \"" + campo + "\" es obligatorio.");
        }
        try {
            return Integer.parseInt(limpio);
        } catch (NumberFormatException e) {
            throw new DatoInvalidoException("El campo \"" + campo + "\" debe ser un número entero.");
        }
    }

    static LocalDate leerFecha(String texto, String campo) throws DatoInvalidoException {
        try {
            return LocalDate.parse(texto == null ? "" : texto.trim());
        } catch (DateTimeParseException e) {
            throw new DatoInvalidoException("El campo \"" + campo + "\" debe tener el formato AAAA-MM-DD.");
        }
    }
}
