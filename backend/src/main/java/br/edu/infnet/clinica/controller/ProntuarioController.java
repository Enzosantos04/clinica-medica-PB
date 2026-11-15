package br.edu.infnet.clinica.controller;

import br.edu.infnet.clinica.dto.Requests.AnotacaoRequest;
import br.edu.infnet.clinica.dto.Requests.ExameRequest;
import br.edu.infnet.clinica.dto.Requests.ReceitaRequest;
import br.edu.infnet.clinica.dto.Responses.*;
import br.edu.infnet.clinica.service.ProntuarioService;
import br.edu.infnet.clinica.service.ProntuarioService.Prontuario;
import br.edu.infnet.clinica.service.UsuarioLogado;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ProntuarioController {

    private final ProntuarioService prontuarioService;

    public ProntuarioController(ProntuarioService prontuarioService) {
        this.prontuarioService = prontuarioService;
    }

    /** UC07 */
    @PostMapping("/consultas/{id}/anotacoes")
    @ResponseStatus(HttpStatus.CREATED)
    public AnotacaoResponse anotar(UsuarioLogado usuario, @PathVariable Integer id,
                                   @RequestBody @Valid AnotacaoRequest req) {
        return AnotacaoResponse.de(prontuarioService.registrarAnotacao(usuario, id, req.conteudo()));
    }

    /** UC08 */
    @PostMapping("/consultas/{id}/exames")
    @ResponseStatus(HttpStatus.CREATED)
    public ExameResponse solicitarExame(UsuarioLogado usuario, @PathVariable Integer id,
                                        @RequestBody @Valid ExameRequest req) {
        return ExameResponse.de(prontuarioService.solicitarExame(usuario, id, req.nomeExame(), req.orientacoes()));
    }

    /** UC09 */
    @PostMapping("/consultas/{id}/receitas")
    @ResponseStatus(HttpStatus.CREATED)
    public ReceitaResponse emitirReceita(UsuarioLogado usuario, @PathVariable Integer id,
                                         @RequestBody @Valid ReceitaRequest req) {
        return ReceitaResponse.de(prontuarioService.emitirReceita(usuario, id, req.observacoes(), req.itens()));
    }

    /** UC06 */
    @GetMapping("/prontuario")
    public ProntuarioResponse meuProntuario(UsuarioLogado usuario) {
        return paraResponse(prontuarioService.consultarProprio(usuario));
    }

    /** UC12 (registros clinicos) */
    @GetMapping("/pacientes/{pacienteId}/prontuario")
    public ProntuarioResponse prontuarioDoPaciente(UsuarioLogado usuario, @PathVariable Integer pacienteId) {
        return paraResponse(prontuarioService.consultarDoPaciente(usuario, pacienteId));
    }

    private ProntuarioResponse paraResponse(Prontuario p) {
        return new ProntuarioResponse(
                p.anotacoes().stream().map(AnotacaoResponse::de).toList(),
                p.exames().stream().map(ExameResponse::de).toList(),
                p.receitas().stream().map(ReceitaResponse::de).toList());
    }
}
