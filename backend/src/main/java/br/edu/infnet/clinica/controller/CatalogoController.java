package br.edu.infnet.clinica.controller;

import br.edu.infnet.clinica.dto.Responses.EspecialidadeResponse;
import br.edu.infnet.clinica.dto.Responses.HorarioResponse;
import br.edu.infnet.clinica.dto.Responses.MedicoResponse;
import br.edu.infnet.clinica.service.AgendaService;
import br.edu.infnet.clinica.service.MedicoService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/** Consultas publicas usadas no UC01: especialidades, medicos e horarios livres. */
@RestController
@RequestMapping("/api")
public class CatalogoController {

    private final MedicoService medicoService;
    private final AgendaService agendaService;

    public CatalogoController(MedicoService medicoService, AgendaService agendaService) {
        this.medicoService = medicoService;
        this.agendaService = agendaService;
    }

    @GetMapping("/especialidades")
    public List<EspecialidadeResponse> especialidades() {
        return medicoService.listarEspecialidades().stream().map(EspecialidadeResponse::de).toList();
    }

    @GetMapping("/medicos")
    public List<MedicoResponse> medicos(@RequestParam(required = false) Integer especialidadeId) {
        return medicoService.listarPorEspecialidade(especialidadeId).stream().map(MedicoResponse::de).toList();
    }

    @GetMapping("/medicos/{medicoId}/horarios-disponiveis")
    public List<HorarioResponse> horariosDisponiveis(@PathVariable Integer medicoId) {
        return agendaService.listarDisponiveis(medicoId).stream().map(HorarioResponse::de).toList();
    }
}
