package com.reservas_online.Aplicacao_Reservas.util;

import java.util.regex.Pattern;

public final class CpfUtil {

    private static final Pattern CPF_FORMATO = Pattern.compile("\\d{11}");

    private CpfUtil() {
    }

    public static String normalizeCpf(String cpf) {
        return cpf == null ? null : cpf.replaceAll("[^0-9]", "");
    }

    public static boolean isValid(String cpf) {
        String numero = normalizeCpf(cpf);
        if (numero == null || !CPF_FORMATO.matcher(numero).matches()
                || numero.matches("(\\d)\\1{10}")) {
            return false;
        }

        int digitoPrimeiro = calcularDigito(numero.substring(0, 9), 10);
        int digitoSegundo = calcularDigito(numero.substring(0, 10), 11);

        return numero.charAt(9) - '0' == digitoPrimeiro
                && numero.charAt(10) - '0' == digitoSegundo;
    }

    private static int calcularDigito(String valor, int pesoInicial) {
        int soma = 0;
        for (int i = 0; i < valor.length(); i++) {
            soma += (valor.charAt(i) - '0') * (pesoInicial - i);
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }
}
