package com.mybar.mybar.util;

public final class CpfUtil {

    private CpfUtil() {
    }

    public static String somenteDigitos(String texto) {
        return texto == null ? "" : texto.replaceAll("\\D", "");
    }

    public static boolean valido(String cpf) {
        String d = somenteDigitos(cpf);
        if (d.length() != 11 || d.chars().distinct().count() == 1) {
            return false;
        }
        return digito(d, 9) == d.charAt(9) - '0' && digito(d, 10) == d.charAt(10) - '0';
    }

    // Formato 123.456.789-10 (só use depois de validar)
    public static String formatar(String cpf) {
        String d = somenteDigitos(cpf);
        return d.substring(0, 3) + "." + d.substring(3, 6) + "." + d.substring(6, 9) + "-" + d.substring(9, 11);
    }

    // Calcula o dígito verificador usando os 'quantos' primeiros dígitos
    private static int digito(String d, int quantos) {
        int soma = 0;
        for (int i = 0; i < quantos; i++) {
            soma += (d.charAt(i) - '0') * (quantos + 1 - i);
        }
        int resto = (soma * 10) % 11;
        return resto == 10 ? 0 : resto;
    }
}