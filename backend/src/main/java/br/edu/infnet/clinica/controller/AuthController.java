package br.edu.infnet.clinica.controller;

import br.edu.infnet.clinica.dto.Requests.CadastroPacienteRequest;
import br.edu.infnet.clinica.dto.Requests.LoginRequest;
import br.edu.infnet.clinica.dto.Responses.PacienteResponse;
import br.edu.infnet.clinica.dto.Responses.SessaoResponse;
import br.edu.infnet.clinica.service.AuthService;
import br.edu.infnet.clinica.service.PacienteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AuthController {

    private final AuthService authService;
    private final PacienteService pacienteService;

    public AuthController(AuthService authService, PacienteService pacienteService) {
        this.authService = authService;
        this.pacienteService = pacienteService;
    }

    @PostMapping("/auth/login")
    public SessaoResponse login(@RequestBody @Valid LoginRequest req) {
        return authService.login(req.email(), req.senha());
    }

    @PostMapping("/pacientes")
    @ResponseStatus(HttpStatus.CREATED)
    public PacienteResponse cadastrar(@RequestBody @Valid CadastroPacienteRequest req) {
        return PacienteResponse.de(pacienteService.cadastrar(req));
    }
}
