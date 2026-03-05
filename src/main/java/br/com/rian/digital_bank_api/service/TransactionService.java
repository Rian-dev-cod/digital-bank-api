package br.com.rian.digital_bank_api.service;

import br.com.rian.digital_bank_api.dto.security.TransactionDTO;
import br.com.rian.digital_bank_api.dto.security.TransactionResponseDTO;
import br.com.rian.digital_bank_api.model.*;
import br.com.rian.digital_bank_api.repository.AccountRepository;
import br.com.rian.digital_bank_api.repository.TransactionRepository;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
public class TransactionService {

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransactionRepository transactionRepository;


    public TransactionResponseDTO deposit(String accountNumber, double valor) {

        if (valor <= 0) {
            throw new RuntimeException("Valor inválido");
        }

        Account conta = accountRepository
                .findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Conta não encontrada"));

        conta.setBalance(conta.getBalance() + valor);

        Transaction transaction = Transaction.builder()
                .tipo(TransactionType.DEPOSITO)
                .valor(valor)
                .contaDestino(conta)
                .build();

        accountRepository.save(conta);

        transaction = transactionRepository.save(transaction);

        return convertToDTO(transaction);
    }



    public TransactionResponseDTO saque(String accountNumber, double valor) {

        if (valor <= 0) {
            throw new RuntimeException("Valor inválido");
        }

        Account conta = accountRepository
                .findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Conta não encontrada"));

        if (conta.getBalance() < valor) {
            throw new RuntimeException("Saldo insuficiente");
        }

        conta.setBalance(conta.getBalance() - valor);

        Transaction transaction = Transaction.builder()
                .tipo(TransactionType.SAQUE)
                .valor(valor)
                .contaOrigem(conta)
                .build();

        accountRepository.save(conta);

        transaction = transactionRepository.save(transaction);

        return convertToDTO(transaction);
    }


    public TransactionResponseDTO transfer(String origem, TransactionDTO dto) {

        if (dto.getValor() <= 0) {
            throw new RuntimeException("Valor inválido");
        }

        Account contaOrigem = accountRepository
                .findByAccountNumber(origem)
                .orElseThrow(() -> new RuntimeException("Conta origem não encontrada"));

        Account contaDestino = accountRepository
                .findByAccountNumber(dto.getAccountNumberDestino())
                .orElseThrow(() -> new RuntimeException("Conta destino não encontrada"));

        if (contaOrigem.getBalance() < dto.getValor()) {
            throw new RuntimeException("Saldo insuficiente");
        }

        contaOrigem.setBalance(contaOrigem.getBalance() - dto.getValor());
        contaDestino.setBalance(contaDestino.getBalance() + dto.getValor());

        Transaction transaction = Transaction.builder()
                .tipo(TransactionType.TRANSFERENCIA)
                .valor(dto.getValor())
                .contaOrigem(contaOrigem)
                .contaDestino(contaDestino)
                .build();

        accountRepository.save(contaOrigem);
        accountRepository.save(contaDestino);

        transaction = transactionRepository.save(transaction);

        return convertToDTO(transaction);
    }



    public List<TransactionResponseDTO> getTransactions(String account, String type) {

        List<Transaction> transactions;

        if (account != null && type != null) {

            transactions = transactionRepository
                    .findByContaDestino_AccountNumberAndTipo(
                            account,
                            TransactionType.valueOf(type));

        } else if (account != null) {

            transactions = transactionRepository
                    .findByContaDestino_AccountNumber(account);

        } else if (type != null) {

            transactions = transactionRepository
                    .findByTipo(TransactionType.valueOf(type));

        } else {

            transactions = transactionRepository.findAll();
        }

        return transactions
                .stream()
                .map(this::convertToDTO)
                .toList();
    }


    private TransactionResponseDTO convertToDTO(Transaction transaction) {

        Account origem = transaction.getContaOrigem();
        Account destino = transaction.getContaDestino();

        return TransactionResponseDTO.builder()
                .transactionId(transaction.getId())
                .type(transaction.getTipo().name())
                .amount(transaction.getValor())

                .fromAccount(origem != null
                        ? origem.getAgency() + "-" + origem.getAccountNumber() + "-" + origem.getDigit()
                        : null)

                .fromOwner(origem != null
                        ? origem.getUser().getFullName()
                        : null)

                .toAccount(destino != null
                        ? destino.getAgency() + "-" + destino.getAccountNumber() + "-" + destino.getDigit()
                        : null)

                .toOwner(destino != null
                        ? destino.getUser().getFullName()
                        : null)

                .balanceAfter(destino != null
                        ? destino.getBalance()
                        : origem.getBalance())

                .date(transaction.getData())

                .build();
    }
}