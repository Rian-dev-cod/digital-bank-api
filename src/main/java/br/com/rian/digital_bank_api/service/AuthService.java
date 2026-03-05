package br.com.rian.digital_bank_api.service;

import br.com.rian.digital_bank_api.dto.security.AccountCredentialsDTO;
import br.com.rian.digital_bank_api.dto.security.TokenDTO;
import br.com.rian.digital_bank_api.dto.security.UserResponseDTO;
import br.com.rian.digital_bank_api.exception.RequiredObjectIsNullException;
import br.com.rian.digital_bank_api.model.Account;
import br.com.rian.digital_bank_api.model.AccountTypes;
import br.com.rian.digital_bank_api.model.User;
import br.com.rian.digital_bank_api.repository.UserRepository;
import br.com.rian.digital_bank_api.security.jwt.JwtTokenProvider;
import br.com.rian.digital_bank_api.utils.AccountNumberGenerator;

import jakarta.transaction.Transactional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            AuthenticationManager authenticationManager,
            JwtTokenProvider tokenProvider,
            UserRepository repository,
            PasswordEncoder passwordEncoder) {

        this.authenticationManager = authenticationManager;
        this.tokenProvider = tokenProvider;
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponseDTO create(AccountCredentialsDTO dto) {

        if (dto == null) {
            throw new RequiredObjectIsNullException("Os dados do usuário não podem ser nulos");
        }

        logger.info("Criando usuário {}", dto.getUserName());

        if (dto.getUserName() == null || dto.getUserName().isBlank()) {
            throw new IllegalArgumentException("Nome de usuário é obrigatório");
        }

        if (dto.getPassWord() == null || dto.getPassWord().isBlank()) {
            throw new IllegalArgumentException("Senha é obrigatória");
        }

        if (dto.getCpf() == null || dto.getCpf().isBlank()) {
            throw new IllegalArgumentException("CPF é obrigatório");
        }

        if (dto.getEmail() == null || dto.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email é obrigatório");
        }

        if (dto.getTelephone() == null || dto.getTelephone().isBlank()) {
            throw new IllegalArgumentException("Telefone é obrigatório");
        }

        String cpf = dto.getCpf().replaceAll("[^0-9]", "");

        logger.info("CPF recebido {}", cpf);

        if (repository.findUserByUsername(dto.getUserName()) != null) {
            throw new IllegalArgumentException("Nome de usuário já existe");
        }

        if (repository.findByCpf(cpf).isPresent()) {
            throw new IllegalArgumentException("CPF já cadastrado");
        }

        if (repository.findByEmail(dto.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email já cadastrado");
        }

        User usuario = new User();

        usuario.setUsername(dto.getUserName());
        usuario.setFullName(dto.getFullName());
        usuario.setCpf(cpf);
        usuario.setEmail(dto.getEmail());
        usuario.setTelephone(dto.getTelephone());
        usuario.setPassword(passwordEncoder.encode(dto.getPassWord()));

        usuario.setAccountNonExpired(true);
        usuario.setAccountNonLocked(true);
        usuario.setCredentialsNonExpired(true);
        usuario.setEnabled(true);

        String numeroConta = AccountNumberGenerator.generateAccountNumber();
        String digito = AccountNumberGenerator.generateDigit(numeroConta);

        Account conta = new Account();

        conta.setAgency("0001");
        conta.setAccountNumber(numeroConta);
        conta.setDigit(digito);
        conta.setBalance(0.0);
        conta.setAccountTypes(AccountTypes.CHECKING);

        conta.setUser(usuario);
        usuario.setAccount(conta);

        repository.save(usuario);

        logger.info("Usuário {} criado com sucesso", usuario.getUsername());

        return new UserResponseDTO(
                usuario.getUsername(),
                usuario.getFullName()
        );
    }

    @Transactional
    public UserResponseDTO update(String userName, AccountCredentialsDTO dto) {

        if (dto == null) {
            throw new RequiredObjectIsNullException("Os dados do usuário não podem ser nulos");
        }

        logger.info("Atualizando usuário {}", userName);

        User usuario = repository.findUserByUsername(userName);

        if (usuario == null) {
            throw new UsernameNotFoundException("Usuário " + userName + " não encontrado");
        }

        if (dto.getFullName() != null && !dto.getFullName().isBlank()) {
            usuario.setFullName(dto.getFullName());
        }

        if (dto.getCpf() != null && !dto.getCpf().isBlank()) {
            usuario.setCpf(dto.getCpf());
        }

        if (dto.getEmail() != null && !dto.getEmail().isBlank()) {
            usuario.setEmail(dto.getEmail());
        }

        if (dto.getTelephone() != null && !dto.getTelephone().isBlank()) {
            usuario.setTelephone(dto.getTelephone());
        }

        if (dto.getPassWord() != null && !dto.getPassWord().isBlank()) {
            usuario.setPassword(passwordEncoder.encode(dto.getPassWord()));
        }

        repository.save(usuario);

        logger.info("Usuário {} atualizado com sucesso", usuario.getUsername());

        return new UserResponseDTO(
                usuario.getUsername(),
                usuario.getFullName()
        );
    }

    public ResponseEntity<TokenDTO> signIn(AccountCredentialsDTO credentials) {

        logger.info("Autenticando usuário {}", credentials.getUserName());

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        credentials.getUserName(),
                        credentials.getPassWord()
                )
        );

        User usuario = repository.findUserByUsername(credentials.getUserName());

        if (usuario == null) {
            throw new UsernameNotFoundException("Usuário não encontrado");
        }

        List<String> roles = usuario.getAuthorities()
                .stream()
                .map(auth -> auth.getAuthority())
                .collect(Collectors.toList());

        TokenDTO token = tokenProvider.createAccessToken(usuario, roles);

        return ResponseEntity.ok(token);
    }

    public ResponseEntity<TokenDTO> refresh(String userName, String refreshToken) {

        logger.info("Atualizando token do usuário {}", userName);

        User usuario = repository.findUserByUsername((userName));

        if (usuario == null) {
            throw new UsernameNotFoundException("Usuário não encontrado");
        }

        TokenDTO token = tokenProvider.refreshToken(refreshToken);

        return ResponseEntity.ok(token);
    }
}