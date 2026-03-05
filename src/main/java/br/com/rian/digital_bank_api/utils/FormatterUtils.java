package br.com.rian.digital_bank_api.utils;

public class FormatterUtils {

    public static String formatCpf(String cpf) {

        if (cpf == null || cpf.length() != 11) {
            return cpf;
        }

        return cpf.replaceAll("(\\d{3})(\\d{3})(\\d{3})(\\d{2})", "$1.$2.$3-$4");
    }

    public static String formatPhone(String phone) {

        if (phone == null || phone.length() != 11) {
            return phone;
        }

        return phone.replaceAll("(\\d{2})(\\d{5})(\\d{4})", "($1) $2-$3");
    }
}