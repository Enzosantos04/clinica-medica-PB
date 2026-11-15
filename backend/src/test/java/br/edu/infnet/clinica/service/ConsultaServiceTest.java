package br.edu.infnet.clinica.service;

import br.edu.infnet.clinica.dto.Requests.ItemReceitaRequest;
import br.edu.infnet.clinica.entity.*;
import br.edu.infnet.clinica.exception.AcessoNegadoException;
import br.edu.infnet.clinica.exception.RegraNegocioException;
import br.edu.infnet.clinica.repository.LembreteRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Regras de negocio sobre os dados iniciais (Ana: Clinica Geral/Cardiologia; Carlos: Dermatologia). */
@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ConsultaServiceTest {

    private static final UsuarioLogado MARIA = new UsuarioLogado(1, Perfil.PACIENTE);
    private static final UsuarioLogado JOAO = new UsuarioLogado(2, Perfil.PACIENTE);
    private static final UsuarioLogado ANA = new UsuarioLogado(1, Perfil.MEDICO);
    private static final UsuarioLogado CARLOS = new UsuarioLogado(2, Perfil.MEDICO);
    private static final UsuarioLogado ADMIN = new UsuarioLogado(1, Perfil.ADMIN);
    private static final int CARDIOLOGIA = 2;
    private static final int DERMATOLOGIA = 3;

    /** Cada contexto (um por teste) usa uma pasta CSV nova e vazia. */
    @DynamicPropertySource
    static void diretorioCsv(DynamicPropertyRegistry registry) throws IOException {
        String dir = Files.createTempDirectory("clinica-teste").toString();
        registry.add("clinica.csv.diretorio", () -> dir);
    }

    @Autowired ConsultaService consultaService;
    @Autowired MedicoService medicoService;
    @Autowired AgendaService agendaService;
    @Autowired ProntuarioService prontuarioService;
    @Autowired LembreteRepository lembreteRepository;

    private int horarioLivreDaAna(int indice) {
        return agendaService.listarDisponiveis(1).get(indice).getId();
    }

    @Test
    void agendaConsultaEProgramaLembrete() {
        Consulta c = consultaService.agendar(MARIA, horarioLivreDaAna(0), CARDIOLOGIA);
        assertEquals(StatusConsulta.AGENDADA, c.getStatus());
        assertEquals(1, lembreteRepository.findByConsultaId(c.getId()).size());
    }

    @Test
    void naoPermiteDuasConsultasAtivasNoMesmoHorario() {
        int h = horarioLivreDaAna(0);
        consultaService.agendar(MARIA, h, CARDIOLOGIA);
        assertThrows(RegraNegocioException.class, () -> consultaService.agendar(JOAO, h, CARDIOLOGIA));
    }

    @Test
    void horarioVoltaASerLivreAposCancelamento() {
        int h = horarioLivreDaAna(0);
        Consulta c = consultaService.agendar(MARIA, h, CARDIOLOGIA);
        consultaService.cancelarPeloPaciente(MARIA, c.getId(), null);
        assertDoesNotThrow(() -> consultaService.agendar(JOAO, h, CARDIOLOGIA));
        assertEquals(StatusLembrete.CANCELADO, lembreteRepository.findByConsultaId(c.getId()).get(0).getStatus());
    }

    @Test
    void especialidadeDeveSerOferecidaPeloMedico() {
        assertThrows(RegraNegocioException.class,
                () -> consultaService.agendar(MARIA, horarioLivreDaAna(0), DERMATOLOGIA));
    }

    @Test
    void medicoPrecisaInformarMotivoAoCancelar() {
        Consulta c = consultaService.agendar(MARIA, horarioLivreDaAna(0), CARDIOLOGIA);
        assertThrows(RegraNegocioException.class, () -> consultaService.cancelarPeloMedico(ANA, c.getId(), " "));
        assertEquals("Agenda cheia", consultaService.cancelarPeloMedico(ANA, c.getId(), "Agenda cheia")
                .getMotivoCancelamento());
    }

    @Test
    void pacienteNaoAlteraConsultaDeOutro() {
        Consulta c = consultaService.agendar(MARIA, horarioLivreDaAna(0), CARDIOLOGIA);
        assertThrows(AcessoNegadoException.class, () -> consultaService.cancelarPeloPaciente(JOAO, c.getId(), null));
    }

    @Test
    void somenteMedicoResponsavelRegistraNoProntuario() {
        Consulta c = consultaService.agendar(MARIA, horarioLivreDaAna(0), CARDIOLOGIA);
        assertThrows(AcessoNegadoException.class,
                () -> prontuarioService.registrarAnotacao(CARLOS, c.getId(), "x"));
        assertNotNull(prontuarioService.registrarAnotacao(ANA, c.getId(), "ok").getId());
    }

    @Test
    void receitaExigeAoMenosUmItem() {
        Consulta c = consultaService.agendar(MARIA, horarioLivreDaAna(0), CARDIOLOGIA);
        assertThrows(RegraNegocioException.class, () -> prontuarioService.emitirReceita(ANA, c.getId(), null, List.of()));
        Receita r = prontuarioService.emitirReceita(ANA, c.getId(), null,
                List.of(new ItemReceitaRequest("Dipirona", "500mg", "oral", "6/6h", "3 dias", null)));
        assertEquals(1, r.getItens().size());
    }

    @Test
    void retornoPertenceAoMesmoPacienteEReferenciaOrigem() {
        Consulta origem = consultaService.agendar(MARIA, horarioLivreDaAna(0), CARDIOLOGIA);
        consultaService.concluir(ANA, origem.getId());
        Consulta retorno = consultaService.agendarRetorno(ANA, origem.getId(), horarioLivreDaAna(0));
        assertEquals(origem.getPaciente().getId(), retorno.getPaciente().getId());
        assertEquals(origem.getId(), retorno.getConsultaOrigem().getId());
    }

    @Test
    void naoReagendaConsultaRealizada() {
        Consulta c = consultaService.agendar(MARIA, horarioLivreDaAna(0), CARDIOLOGIA);
        consultaService.concluir(ANA, c.getId());
        assertThrows(IllegalStateException.class,
                () -> consultaService.reagendar(MARIA, c.getId(), horarioLivreDaAna(0)));
    }

    @Test
    void medicoSoVeHistoricoDePacienteSobSuaResponsabilidade() {
        consultaService.agendar(MARIA, horarioLivreDaAna(0), CARDIOLOGIA);
        assertEquals(1, consultaService.historicoDoPacienteParaMedico(ANA, 1).size());
        assertThrows(AcessoNegadoException.class, () -> consultaService.historicoDoPacienteParaMedico(CARLOS, 1));
    }

    @Test
    void horarioNaoPodeSobreporOutroDoMesmoMedico() {
        HorarioAtendimento existente = agendaService.listarDoMedico(ANA).get(0);
        LocalDateTime inicio = existente.getInicio().plusMinutes(10);
        assertThrows(RegraNegocioException.class,
                () -> agendaService.criarHorario(ANA, inicio, inicio.plusMinutes(30)));
    }

    @Test
    void somenteAdministradorCadastraMedico() {
        var dados = new br.edu.infnet.clinica.dto.Requests.CadastroMedicoRequest(
                "Dr. Novo", "novo@clinica.com", "123456", "111222", "sp", List.of(DERMATOLOGIA));
        assertThrows(AcessoNegadoException.class, () -> medicoService.cadastrar(ANA, dados));
        assertThrows(AcessoNegadoException.class, () -> medicoService.cadastrar(MARIA, dados));
        Medico novo = medicoService.cadastrar(ADMIN, dados);
        assertEquals("SP", novo.getUfCrm());
        assertTrue(novo.atuaEm(medicoService.buscarEspecialidade(DERMATOLOGIA)));
    }

    @Test
    void cadastroDeMedicoExigeEmailECrmUnicosEEspecialidade() {
        var emailRepetido = new br.edu.infnet.clinica.dto.Requests.CadastroMedicoRequest(
                "X", "maria@email.com", "123456", "999999", "RJ", List.of(1));
        var crmRepetido = new br.edu.infnet.clinica.dto.Requests.CadastroMedicoRequest(
                "X", "x@clinica.com", "123456", "123456", "RJ", List.of(1));
        var semEspecialidade = new br.edu.infnet.clinica.dto.Requests.CadastroMedicoRequest(
                "X", "y@clinica.com", "123456", "999999", "RJ", List.of());
        assertThrows(RegraNegocioException.class, () -> medicoService.cadastrar(ADMIN, emailRepetido));
        assertThrows(RegraNegocioException.class, () -> medicoService.cadastrar(ADMIN, crmRepetido));
        assertThrows(RegraNegocioException.class, () -> medicoService.cadastrar(ADMIN, semEspecialidade));
    }
}
