package br.com.rian.digital_bank_api.dto.security;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AccountCredentialsDTO {

    private String userName;

    private String fullName;

    private String passWord;

    @NotNull
    private String cpf;

    @NotNull
    private String email;

    private String telephone;

}