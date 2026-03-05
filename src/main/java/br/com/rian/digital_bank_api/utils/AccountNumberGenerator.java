package br.com.rian.digital_bank_api.utils;

public class AccountNumberGenerator {

    public static String generateAccountNumber() {

        int number = (int) (Math.random() * 900000) + 100000;
        return String.valueOf(number);
    }

    public static String generateDigit(String accountNumber) {

        int sum = 0;

        for (char c : accountNumber.toCharArray()) {
            sum += Character.getNumericValue(c);
        }

        int digit = sum % 10;

        return String.valueOf(digit);
    }

}