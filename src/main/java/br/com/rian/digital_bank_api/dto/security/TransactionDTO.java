package br.com.rian.digital_bank_api.dto.security;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TransactionDTO {

    private String accountNumberDestino;
    private double valor;

}