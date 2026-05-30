package com.saborgourmet.utilidades;

/**
 * Clase utilitaria para realizar validaciones en tiempo real y lógica de negocio.
 */
public class Validador {

    /**
     * Verifica si una cadena de texto está vacía o es nula.
     * @param texto Cadena a evaluar.
     * @return true si está vacía o es nula, false de lo contrario.
     */
    public static boolean esVacio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }

    /**
     * Valida si la cadena representa un número entero positivo.
     * @param valor Cadena a evaluar.
     * @return true si es entero positivo.
     */
    public static boolean esNumeroEntero(String valor) {
        if (esVacio(valor)) return false;
        return valor.matches("^[0-9]+$");
    }

    /**
     * Valida si la cadena representa un número decimal positivo.
     * @param valor Cadena a evaluar.
     * @return true si es número decimal o entero positivo.
     */
    public static boolean esNumeroDecimal(String valor) {
        if (esVacio(valor)) return false;
        return valor.matches("^[0-9]+([.,][0-9]{1,2})?$");
    }

    /**
     * Valida que un DNI tenga exactamente 8 dígitos numéricos.
     * @param dni Cadena del DNI.
     * @return true si cumple el formato.
     */
    public static boolean esDniValido(String dni) {
        if (esVacio(dni)) return false;
        return dni.matches("^[0-9]{8}$");
    }

    /**
     * Valida que un RUC tenga exactamente 11 dígitos numéricos y comience con 10, 15, 17 o 20.
     * @param ruc Cadena del RUC.
     * @return true si cumple el formato de RUC en Perú.
     */
    public static boolean esRucValido(String ruc) {
        if (esVacio(ruc)) return false;
        return ruc.matches("^(10|15|17|20)[0-9]{9}$");
    }
}
