package br.com.rian.digital_bank_api.controller;

import br.com.rian.digital_bank_api.dto.security.TransactionDTO;
import br.com.rian.digital_bank_api.dto.security.TransactionResponseDTO;
import br.com.rian.digital_bank_api.service.TransactionService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(
        name = "Transações",
        description = "Endpoints responsáveis por transações bancárias como depósito, saque, transferência e histórico de transações"
)
@RestController
@RequestMapping("/transactions")
public class TransactionController {

    @Autowired
    private TransactionService transactionService;

    @Operation(
            summary = "Depositar dinheiro",
            description = "Realiza um depósito em uma conta bancária específica",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Depósito realizado com sucesso",
                            content = @Content(
                                    schema = @Schema(implementation = TransactionResponseDTO.class)
                            )
                    ),
                    @ApiResponse(responseCode = "400", description = "Valor inválido", content = @Content),
                    @ApiResponse(responseCode = "401", description = "Não autorizado", content = @Content),
                    @ApiResponse(responseCode = "404", description = "Conta não encontrada", content = @Content),
                    @ApiResponse(responseCode = "500", description = "Erro interno do servidor", content = @Content)
            }
    )
    @PostMapping("/deposit/{accountNumber}")
    public TransactionResponseDTO deposit(

            @Parameter(description = "Número da conta que receberá o depósito", example = "368602")
            @PathVariable String accountNumber,

            @Parameter(description = "Valor do depósito", example = "100")
            @RequestParam double valor) {

        return transactionService.deposit(accountNumber, valor);
    }

    @Operation(
            summary = "Sacar dinheiro",
            description = "Realiza um saque de uma conta bancária específica",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Saque realizado com sucesso",
                            content = @Content(
                                    schema = @Schema(implementation = TransactionResponseDTO.class)
                            )
                    ),
                    @ApiResponse(responseCode = "400", description = "Valor inválido ou saldo insuficiente", content = @Content),
                    @ApiResponse(responseCode = "401", description = "Não autorizado", content = @Content),
                    @ApiResponse(responseCode = "404", description = "Conta não encontrada", content = @Content)
            }
    )
    @PostMapping("/withdraw/{accountNumber}")
    public TransactionResponseDTO withdraw(

            @Parameter(description = "Número da conta que realizará o saque", example = "368602")
            @PathVariable String accountNumber,

            @Parameter(description = "Valor do saque", example = "50")
            @RequestParam double valor) {

        return transactionService.saque(accountNumber, valor);
    }


    @Operation(
            summary = "Transferir dinheiro",
            description = "Transfere dinheiro de uma conta para outra conta",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Transferência realizada com sucesso",
                            content = @Content(
                                    schema = @Schema(implementation = TransactionResponseDTO.class)
                            )
                    ),
                    @ApiResponse(responseCode = "400", description = "Dados de transferência inválidos", content = @Content),
                    @ApiResponse(responseCode = "401", description = "Não autorizado", content = @Content),
                    @ApiResponse(responseCode = "404", description = "Conta não encontrada", content = @Content)
            }
    )
    @PostMapping("/transfer/{accountNumber}")
    public TransactionResponseDTO transfer(

            @Parameter(description = "Número da conta de origem", example = "368602")
            @PathVariable String accountNumber,

            @RequestBody TransactionDTO dto) {

        return transactionService.transfer(accountNumber, dto);
    }


    @Operation(
            summary = "Buscar histórico de transações",
            description = "Retorna todas as transações com filtros opcionais por número da conta e tipo de transação",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Transações recuperadas com sucesso",
                            content = @Content(
                                    schema = @Schema(implementation = TransactionResponseDTO.class)
                            )
                    ),
                    @ApiResponse(responseCode = "401", description = "Não autorizado", content = @Content)
            }
    )
    @GetMapping
    public List<TransactionResponseDTO> getTransactions(

            @Parameter(
                    description = "Filtrar transações pelo número da conta",
                    example = "368602"
            )
            @RequestParam(required = false) String account,

            @Parameter(
                    description = "Filtrar transações pelo tipo (DEPOSITO, SAQUE, TRANSFERENCIA, PIX)",
                    example = "DEPOSITO"
            )
            @RequestParam(required = false) String type) {

        return transactionService.getTransactions(account, type);
    }

}