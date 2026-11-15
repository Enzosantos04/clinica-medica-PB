package br.edu.infnet.clinica.controller;

import br.edu.infnet.clinica.dto.Requests.HorarioRequest;
import br.edu.infnet.clinica.dto.Responses.HorarioResponse;
import br.edu.infnet.clinica.service.AgendaService;
import br.edu.infnet.clinica.service.UsuarioLogado;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/** Agenda do medico (HorarioAtendimento). */
@RestController
@RequestMapping("/api/horarios")
public class HorarioController {

    private final AgendaService agendaService;

    public HorarioController(AgendaService agendaService) {
        this.agendaService = agendaService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public HorarioResponse criar(UsuarioLogado usuario, @RequestBody @Valid HorarioRequest req) {
        return HorarioResponse.de(agendaService.criarHorario(usuario, req.inicio(), req.fim()));
    }

    @GetMapping("/meus")
    public List<HorarioResponse> meus(UsuarioLogado usuario) {
        return agendaService.listarDoMedico(usuario).stream().map(HorarioResponse::de).toList();
    }

    @PatchMapping("/{id}/bloquear")
    public HorarioResponse bloquear(UsuarioLogado usuario, @PathVariable Integer id) {
        return HorarioResponse.de(agendaService.bloquear(usuario, id));
    }

    @PatchMapping("/{id}/desbloquear")
    public HorarioResponse desbloquear(UsuarioLogado usuario, @PathVariable Integer id) {
        return HorarioResponse.de(agendaService.desbloquear(usuario, id));
    }
}
