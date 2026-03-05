package br.com.rian.digital_bank_api.repository;

import br.com.rian.digital_bank_api.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {


    Optional<Account> findByAccountNumber(String accountNumber);


}
