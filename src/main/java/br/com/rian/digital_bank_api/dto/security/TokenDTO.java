package br.com.rian.digital_bank_api.dto.security;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.Objects;

@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class TokenDTO {

    private String userName;

    private String fullName;

    private String cpf;

    private String email;

    private String telephone;

    // Dados da conta
    private String agency;

    private String accountNumber;

    private String digit;

    private double balance;

    @JsonFormat(pattern = "dd/MM/yyyy HH:mm:ss")
    private LocalDateTime registrationDate;

    private Boolean authenticated;

    private Date created;

    private Date expiration;

    private String accessToken;

    private String refreshToken;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TokenDTO tokenDTO = (TokenDTO) o;
        return Objects.equals(userName, tokenDTO.userName) &&
                Objects.equals(authenticated, tokenDTO.authenticated) &&
                Objects.equals(created, tokenDTO.created) &&
                Objects.equals(expiration, tokenDTO.expiration) &&
                Objects.equals(accessToken, tokenDTO.accessToken) &&
                Objects.equals(refreshToken, tokenDTO.refreshToken);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userName, authenticated, created, expiration, accessToken, refreshToken);
    }
}