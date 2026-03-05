package br.com.rian.digital_bank_api.controller;

import br.com.rian.digital_bank_api.dto.security.AccountCredentialsDTO;
import br.com.rian.digital_bank_api.dto.security.TokenDTO;
import br.com.rian.digital_bank_api.dto.security.UserResponseDTO;
import br.com.rian.digital_bank_api.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(
        name = "Autenticação",
        description = "Endpoints responsáveis pela autenticação de usuários e gerenciamento de contas"
)
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Operation(
            summary = "Cadastrar um novo usuário",
            description = "Cria uma nova conta de usuário no sistema",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Usuário criado com sucesso",
                            content = @Content(
                                    schema = @Schema(implementation = UserResponseDTO.class)
                            )
                    ),
                    @ApiResponse(responseCode = "400", description = "Dados do usuário inválidos", content = @Content),
                    @ApiResponse(responseCode = "409", description = "Username ou CPF já existe", content = @Content),
                    @ApiResponse(responseCode = "500", description = "Erro interno do servidor", content = @Content)
            }
    )
    @PostMapping("/signup")
    public UserResponseDTO createUser(
            @RequestBody AccountCredentialsDTO data) {

        return authService.create(data);
    }

    @Operation(
            summary = "Autenticar usuário",
            description = "Autentica o usuário e retorna tokens JWT de acesso e atualização",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Autenticação realizada com sucesso",
                            content = @Content(
                                    schema = @Schema(implementation = TokenDTO.class)
                            )
                    ),
                    @ApiResponse(responseCode = "401", description = "Credenciais inválidas", content = @Content),
                    @ApiResponse(responseCode = "404", description = "Usuário não encontrado", content = @Content)
            }
    )
    @PostMapping("/signin")
    public ResponseEntity<TokenDTO> signin(
            @RequestBody AccountCredentialsDTO data) {

        return authService.signIn(data);
    }

    @Operation(
            summary = "Atualizar informações do usuário",
            description = "Atualiza dados do usuário como nome, email, CPF, telefone ou senha",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Usuário atualizado com sucesso",
                            content = @Content(
                                    schema = @Schema(implementation = UserResponseDTO.class)
                            )
                    ),
                    @ApiResponse(responseCode = "401", description = "Não autorizado", content = @Content),
                    @ApiResponse(responseCode = "404", description = "Usuário não encontrado", content = @Content)
            }
    )
    @PutMapping("/update/{username}")
    public UserResponseDTO update(

            @Parameter(description = "Username do usuário que será atualizado", example = "rian")
            @PathVariable String username,

            @RequestBody AccountCredentialsDTO dto) {

        return authService.update(username, dto);
    }

    @Operation(
            summary = "Atualizar token JWT",
            description = "Gera um novo token de acesso utilizando um refresh token válido",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Token atualizado com sucesso",
                            content = @Content(
                                    schema = @Schema(implementation = TokenDTO.class)
                            )
                    ),
                    @ApiResponse(responseCode = "401", description = "Refresh token inválido", content = @Content)
            }
    )
    @PutMapping("/refresh/{username}")
    public ResponseEntity<TokenDTO> refresh(

            @Parameter(description = "Username do usuário autenticado", example = "rian")
            @PathVariable String username,

            @Parameter(description = "Refresh token enviado no header Authorization", example = "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
            @RequestHeader("Authorization") String refreshToken) {

        return authService.refresh(username, refreshToken);
    }
}