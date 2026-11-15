package br.edu.infnet.clinica.service;

import br.edu.infnet.clinica.dto.Requests.ItemReceitaRequest;
import br.edu.infnet.clinica.entity.*;
import br.edu.infnet.clinica.exception.RegraNegocioException;
import br.edu.infnet.clinica.repository.AnotacaoMedicaRepository;
import br.edu.infnet.clinica.repository.ReceitaRepository;
import br.edu.infnet.clinica.repository.SolicitacaoExameRepository;
import org.springframework.stereotype.Service;
import java.util.List;

/** UC06, UC07, UC08, UC09: registros clinicos de uma consulta. */
@Service
public class ProntuarioService {

    private final ConsultaService consultaService;
    private final AnotacaoMedicaRepository anotacaoRepository;
    private final SolicitacaoExameRepository exameRepository;
    private final ReceitaRepository receitaRepository;

    public ProntuarioService(ConsultaService consultaService, AnotacaoMedicaRepository anotacaoRepository,
                             SolicitacaoExameRepository exameRepository, ReceitaRepository receitaRepository) {
        this.consultaService = consultaService;
        this.anotacaoRepository = anotacaoRepository;
        this.exameRepository = exameRepository;
        this.receitaRepository = receitaRepository;
    }

    /** UC07 - Registrar anotacoes. */
    public AnotacaoMedica registrarAnotacao(UsuarioLogado usuario, Integer consultaId, String conteudo) {
        Consulta consulta = consultaParaRegistro(usuario, consultaId);
        return anotacaoRepository.save(new AnotacaoMedica(consulta, conteudo));
    }

    /** UC08 - Registrar exames solicitados. */
    public SolicitacaoExame solicitarExame(UsuarioLogado usuario, Integer consultaId, String nomeExame,
                                           String orientacoes) {
        Consulta consulta = consultaParaRegistro(usuario, consultaId);
        return exameRepository.save(new SolicitacaoExame(consulta, nomeExame, orientacoes));
    }

    /** UC09 - Emitir receita (regra 7: ao menos um item). */
    public Receita emitirReceita(UsuarioLogado usuario, Integer consultaId, String observacoes,
                                 List<ItemReceitaRequest> itens) {
        if (itens == null || itens.isEmpty()) {
            throw new RegraNegocioException("A receita deve conter pelo menos um item.");
        }
        Consulta consulta = consultaParaRegistro(usuario, consultaId);
        Receita receita = new Receita(consulta, observacoes);
        itens.forEach(i -> receita.adicionarItem(new ItemReceita(null, i.medicamento(), i.dose(), i.viaAdministracao(),
                i.frequencia(), i.duracao(), i.orientacoes())));
        return receitaRepository.save(receita);
    }

    /** UC06 - Paciente consulta as proprias anotacoes, exames e receitas. */
    public Prontuario consultarProprio(UsuarioLogado usuario) {
        usuario.exigirPaciente();
        return montar(usuario.id());
    }

    /** UC12 - Medico consulta registros clinicos de paciente sob sua responsabilidade. */
    public Prontuario consultarDoPaciente(UsuarioLogado usuario, Integer pacienteId) {
        usuario.exigirMedico();
        consultaService.exigirPacienteSobResponsabilidade(usuario.id(), pacienteId);
        return montar(pacienteId);
    }

    public record Prontuario(List<AnotacaoMedica> anotacoes, List<SolicitacaoExame> exames, List<Receita> receitas) {
    }

    private Prontuario montar(Integer pacienteId) {
        return new Prontuario(
                anotacaoRepository.findByPacienteId(pacienteId),
                exameRepository.findByPacienteId(pacienteId),
                receitaRepository.findByPacienteId(pacienteId));
    }

    /** Regra 6: apenas o medico responsavel registra; consulta cancelada nao recebe registros. */
    private Consulta consultaParaRegistro(UsuarioLogado usuario, Integer consultaId) {
        Consulta consulta = consultaService.buscarDoMedico(usuario, consultaId);
        if (consulta.getStatus() == StatusConsulta.CANCELADA) {
            throw new RegraNegocioException("Nao e possivel registrar dados em consulta cancelada.");
        }
        return consulta;
    }
}
