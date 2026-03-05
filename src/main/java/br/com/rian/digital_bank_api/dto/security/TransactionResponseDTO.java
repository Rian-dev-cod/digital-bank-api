package br.com.rian.digital_bank_api.dto.security;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;

import java.time.LocalDateTime;

@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class TransactionResponseDTO {

    private Long transactionId;

    private String type;

    private double amount;

    private String fromAccount;

    private String fromOwner;

    private String toAccount;

    private String toOwner;

    private double balanceAfter;

    @JsonFormat(pattern = "dd/MM/yyyy HH:mm")
    private LocalDateTime date;
}