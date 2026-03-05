package br.com.rian.digital_bank_api.security.jwt;

import br.com.rian.digital_bank_api.dto.security.TokenDTO;
import br.com.rian.digital_bank_api.exception.InvalidJwtAuthenticationException;
import br.com.rian.digital_bank_api.model.User;
import br.com.rian.digital_bank_api.repository.UserRepository;
import br.com.rian.digital_bank_api.utils.FormatterUtils;
import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.Base64;
import java.util.Date;
import java.util.List;

@Service
public class JwtTokenProvider {

    @Value("${security.jwt.token.secret-key:secret}")
    private String secretKey = "secret";

    @Value("${security.jwt.token.expire-length:3600000}")
    private long validityInMilliSeconds = 3600000;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserDetailsService userDetailsService;

    private Algorithm algorithm;

    @PostConstruct
    protected void init() {
        secretKey = Base64.getEncoder().encodeToString(secretKey.getBytes());
        algorithm = Algorithm.HMAC256(secretKey.getBytes());
    }

    public TokenDTO createAccessToken(User user, List<String> roles) {

        Date now = new Date();
        Date validity = new Date(now.getTime() + validityInMilliSeconds);

        String accessToken = getAccessToken(user.getUsername(), roles, now, validity);
        String refreshToken = getRefreshToken(user.getUsername(), roles, now);

        return TokenDTO.builder()
                .userName(user.getUsername())
                .fullName(user.getFullName())
                .cpf(FormatterUtils.formatCpf(user.getCpf()))
                .email(user.getEmail())
                .telephone(FormatterUtils.formatPhone(user.getTelephone()))
                .agency(user.getAccount().getAgency())
                .accountNumber(user.getAccount().getAccountNumber())
                .digit(user.getAccount().getDigit())
                .balance(user.getAccount().getBalance())
                .registrationDate(user.getRegistrationDate())
                .authenticated(true)
                .created(now)
                .expiration(validity)
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    public TokenDTO refreshToken(String refreshToken) {

        String token = "";

        if (refreshTokenContainsBearers(refreshToken)) {
            token = refreshToken.substring("Bearer ".length());
        }

        JWTVerifier verifier = JWT.require(algorithm).build();
        DecodedJWT decodedJWT = verifier.verify(token);

        String userName = decodedJWT.getSubject();
        List<String> roles = decodedJWT.getClaim("roles").asList(String.class);

        // buscar usuário no banco
        User user = userRepository.findUserByUsername(userName);

        if (user == null) {
            throw new UsernameNotFoundException("Usuário não encontrado: " + userName);
        }

        return createAccessToken(user, roles);
    }

    private String getAccessToken(String userName, List<String> roles, Date now, Date validity) {

        String issuerUrl = ServletUriComponentsBuilder
                .fromCurrentContextPath()
                .build()
                .toUriString();

        return JWT.create()
                .withSubject(userName)
                .withClaim("roles", roles)
                .withIssuedAt(now)
                .withExpiresAt(validity)
                .withIssuer(issuerUrl)
                .sign(algorithm);
    }

    private String getRefreshToken(String userName, List<String> roles, Date now) {

        Date refreshTokenValidity = new Date(now.getTime() + validityInMilliSeconds * 3);

        return JWT.create()
                .withSubject(userName)
                .withClaim("roles", roles)
                .withIssuedAt(now)
                .withExpiresAt(refreshTokenValidity)
                .sign(algorithm);
    }

    public Authentication getAuthentication(String token) {

        DecodedJWT decodedJWT = decodedToken(token);

        UserDetails userDetails = userDetailsService
                .loadUserByUsername(decodedJWT.getSubject());

        return new UsernamePasswordAuthenticationToken(
                userDetails,
                "",
                userDetails.getAuthorities());
    }

    private DecodedJWT decodedToken(String token) {

        JWTVerifier verifier = JWT.require(algorithm).build();

        return verifier.verify(token);
    }

    public String resolveToken(HttpServletRequest request) {

        String bearerToken = request.getHeader("Authorization");

        if (StringUtils.isNotBlank(bearerToken)
                && bearerToken.startsWith("Bearer ")) {

            return bearerToken.substring(7);
        }

        return null;
    }

    public boolean validateToken(String token) {

        try {

            DecodedJWT decodedJWT = decodedToken(token);

            return !decodedJWT.getExpiresAt().before(new Date());

        } catch (Exception e) {

            throw new InvalidJwtAuthenticationException("Token JWT expirado ou inválido!");

        }
    }

    private static boolean refreshTokenContainsBearers(String refreshToken) {

        return StringUtils.isNotBlank(refreshToken)
                && refreshToken.startsWith("Bearer ");
    }
}
