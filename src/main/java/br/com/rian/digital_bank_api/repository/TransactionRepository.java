package br.com.rian.digital_bank_api.repository;

import br.com.rian.digital_bank_api.model.Transaction;
import br.com.rian.digital_bank_api.model.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {


    List<Transaction> findByContaDestino_AccountNumber(String accountNumber);

    List<Transaction> findByTipo(TransactionType tipo);

    List<Transaction> findByContaDestino_AccountNumberAndTipo(String accountNumber, TransactionType tipo);


}