package br.edu.infnet.clinica.controller;

import br.edu.infnet.clinica.dto.Requests.*;
import br.edu.infnet.clinica.dto.Responses.ConsultaResponse;
import br.edu.infnet.clinica.dto.Responses.PacienteResponse;
import br.edu.infnet.clinica.entity.Perfil;
import br.edu.infnet.clinica.service.ConsultaService;
import br.edu.infnet.clinica.service.UsuarioLogado;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
public class ConsultaController {

    private final ConsultaService consultaService;

    public ConsultaController(ConsultaService consultaService) {
        this.consultaService = consultaService;
    }

    /** UC01 */
    @PostMapping("/consultas")
    @ResponseStatus(HttpStatus.CREATED)
    public ConsultaResponse agendar(UsuarioLogado usuario, @RequestBody @Valid AgendarConsultaRequest req) {
        return ConsultaResponse.de(consultaService.agendar(usuario, req.horarioId(), req.especialidadeId()));
    }

    /** UC05 */
    @GetMapping("/consultas/minhas")
    public List<ConsultaResponse> minhas(UsuarioLogado usuario) {
        return consultaService.historicoDoPaciente(usuario).stream().map(ConsultaResponse::de).toList();
    }

    /** Agenda de consultas do medico logado. */
    @GetMapping("/consultas/agenda")
    public List<ConsultaResponse> agenda(UsuarioLogado usuario) {
        return consultaService.agendaDoMedico(usuario).stream().map(ConsultaResponse::de).toList();
    }

    /** UC02 */
    @PatchMapping("/consultas/{id}/reagendar")
    public ConsultaResponse reagendar(UsuarioLogado usuario, @PathVariable Integer id,
                                      @RequestBody @Valid ReagendarRequest req) {
        return ConsultaResponse.de(consultaService.reagendar(usuario, id, req.novoHorarioId()));
    }

    /** UC03 (paciente) e UC11 (medico, motivo obrigatorio). */
    @PatchMapping("/consultas/{id}/cancelar")
    public ConsultaResponse cancelar(UsuarioLogado usuario, @PathVariable Integer id,
                                     @RequestBody(required = false) CancelarRequest req) {
        String motivo = req == null ? null : req.motivo();
        return ConsultaResponse.de(usuario.perfil() == Perfil.MEDICO
                ? consultaService.cancelarPeloMedico(usuario, id, motivo)
                : consultaService.cancelarPeloPaciente(usuario, id, motivo));
    }

    @PatchMapping("/consultas/{id}/concluir")
    public ConsultaResponse concluir(UsuarioLogado usuario, @PathVariable Integer id) {
        return ConsultaResponse.de(consultaService.concluir(usuario, id));
    }

    /** UC10 */
    @PostMapping("/consultas/{id}/retorno")
    @ResponseStatus(HttpStatus.CREATED)
    public ConsultaResponse retorno(UsuarioLogado usuario, @PathVariable Integer id,
                                    @RequestBody @Valid RetornoRequest req) {
        return ConsultaResponse.de(consultaService.agendarRetorno(usuario, id, req.horarioId()));
    }

    /** Pacientes sob responsabilidade do medico logado (usado para escolher o paciente no UC12). */
    @GetMapping("/pacientes/meus")
    public List<PacienteResponse> meusPacientes(UsuarioLogado usuario) {
        return consultaService.pacientesDoMedico(usuario).stream().map(PacienteResponse::de).toList();
    }

    /** UC12 */
    @GetMapping("/pacientes/{pacienteId}/historico")
    public List<ConsultaResponse> historicoDoPaciente(UsuarioLogado usuario, @PathVariable Integer pacienteId) {
        return consultaService.historicoDoPacienteParaMedico(usuario, pacienteId).stream()
                .map(ConsultaResponse::de).toList();
    }
}
