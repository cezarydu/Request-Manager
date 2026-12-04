package pl.cezary.requestmanagement.auth;

import pl.cezary.requestmanagement.auth.dto.LoginDto;
import pl.cezary.requestmanagement.auth.dto.RegisterDto;
import pl.cezary.requestmanagement.auth.dto.TokenResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final AppUserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RevokedTokenRepository revokedTokens;

    public AuthService(AppUserRepository users, PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager, JwtService jwtService,
                       RevokedTokenRepository revokedTokens) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.revokedTokens = revokedTokens;
    }

    @Transactional
    public void register(RegisterDto dto) {
        if (users.existsByUsername(dto.username())) {
            throw new UsernameAlreadyTakenException(dto.username());
        }
        users.save(new AppUser(dto.username(), passwordEncoder.encode(dto.password())));
    }

    public TokenResponse login(LoginDto dto) {
        Authentication auth = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(dto.username(), dto.password()));
        return jwtService.issueToken(auth.getName());
    }

    @Transactional
    public void logout(Jwt jwt) {
        if (!revokedTokens.existsById(jwt.getId())) {
            revokedTokens.save(new RevokedToken(jwt.getId(), jwt.getExpiresAt()));
        }
    }
}
