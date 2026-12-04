package pl.cezary.requestmanagement.auth;

import pl.cezary.requestmanagement.auth.dto.LoginDto;
import pl.cezary.requestmanagement.auth.dto.RegisterDto;
import pl.cezary.requestmanagement.auth.dto.TokenResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public void register(@Valid @RequestBody RegisterDto dto) {
        authService.register(dto);
    }

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginDto dto) {
        return authService.login(dto);
    }
}
