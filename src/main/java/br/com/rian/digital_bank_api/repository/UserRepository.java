package br.com.rian.digital_bank_api.repository;

import br.com.rian.digital_bank_api.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByCpf(String cpf);

    boolean existsByEmail(String email);

    Optional<User> findByCpf(String cpf);

    User findUserByUsername(String username);
}