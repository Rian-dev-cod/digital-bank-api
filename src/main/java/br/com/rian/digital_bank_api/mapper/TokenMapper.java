package br.com.rian.digital_bank_api.mapper;

import br.com.rian.digital_bank_api.dto.security.TokenDTO;
import br.com.rian.digital_bank_api.model.User;
import br.com.rian.digital_bank_api.utils.FormatterUtils;

public class TokenMapper {

    public static TokenDTO toDTO(User user, String accessToken, String refreshToken) {

        return TokenDTO.builder()
                .userName(user.getUsername())
                .fullName(user.getFullName())
                .cpf(FormatterUtils.formatCpf(user.getCpf()))
                .email(user.getEmail())
                .telephone(FormatterUtils.formatPhone(user.getTelephone()))
                .registrationDate(user.getRegistrationDate())
                .authenticated(true)
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }
}