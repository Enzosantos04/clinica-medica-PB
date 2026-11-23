package br.edu.infnet.clinica.dto;

import br.edu.infnet.clinica.entity.*;
import java.time.LocalDateTime;
import java.util.List;

/** Representacoes devolvidas pela API (nunca expoem senhaHash). */
public final class Responses {

    private Responses() {
    }

    /** token: enviar em "Authorization: Bearer <token>" nas demais requisicoes. */
    public record SessaoResponse(Integer usuarioId, Perfil perfil, String nome, String token) {
    }

    public record PacienteResponse(Integer id, String nome, String email, String telefone) {
        public static PacienteResponse de(Paciente p) {
            return new PacienteResponse(p.getId(), p.getNome(), p.getEmail(), p.getTelefone());
        }
    }

    public record EspecialidadeResponse(Integer id, String nome) {
        public static EspecialidadeResponse de(Especialidade e) {
            return new EspecialidadeResponse(e.getId(), e.getNome());
        }
    }

    public record MedicoResponse(Integer id, String nome, String crm, List<String> especialidades) {
        public static MedicoResponse de(Medico m) {
            return new MedicoResponse(m.getId(), m.getNome(), m.getCrm() + "/" + m.getUfCrm(),
                    m.getEspecialidades().stream().map(Especialidade::getNome).sorted().toList());
        }
    }

    public record HorarioResponse(Integer id, Integer medicoId, String medico, LocalDateTime inicio,
                                  LocalDateTime fim, boolean bloqueado) {
        public static HorarioResponse de(HorarioAtendimento h) {
            return new HorarioResponse(h.getId(), h.getMedico().getId(), h.getMedico().getNome(),
                    h.getInicio(), h.getFim(), h.isBloqueado());
        }
    }

    public record ConsultaResponse(Integer id, StatusConsulta status, LocalDateTime inicio, String paciente,
                                   Integer medicoId, String medico, Integer especialidadeId,
                                   String especialidade, String motivoCancelamento, Integer consultaOrigemId) {
        public static ConsultaResponse de(Consulta c) {
            return new ConsultaResponse(c.getId(), c.getStatus(), c.getHorario().getInicio(),
                    c.getPaciente().getNome(), c.getMedico().getId(), c.getMedico().getNome(),
                    c.getEspecialidade().getId(), c.getEspecialidade().getNome(),
                    c.getMotivoCancelamento(),
                    c.getConsultaOrigem() == null ? null : c.getConsultaOrigem().getId());
        }
    }

    public record AnotacaoResponse(Integer id, Integer consultaId, LocalDateTime registradaEm, String conteudo) {
        public static AnotacaoResponse de(AnotacaoMedica a) {
            return new AnotacaoResponse(a.getId(), a.getConsulta().getId(), a.getRegistradaEm(), a.getConteudo());
        }
    }

    public record ExameResponse(Integer id, Integer consultaId, LocalDateTime solicitadaEm, String nomeExame,
                                String orientacoes) {
        public static ExameResponse de(SolicitacaoExame s) {
            return new ExameResponse(s.getId(), s.getConsulta().getId(), s.getSolicitadaEm(), s.getNomeExame(),
                    s.getOrientacoes());
        }
    }

    public record ItemReceitaResponse(String medicamento, String dose, String viaAdministracao, String frequencia,
                                      String duracao, String orientacoes) {
        public static ItemReceitaResponse de(ItemReceita i) {
            return new ItemReceitaResponse(i.getMedicamento(), i.getDose(), i.getViaAdministracao(),
                    i.getFrequencia(), i.getDuracao(), i.getOrientacoes());
        }
    }

    public record ReceitaResponse(Integer id, Integer consultaId, LocalDateTime emitidaEm, String observacoes,
                                  List<ItemReceitaResponse> itens) {
        public static ReceitaResponse de(Receita r) {
            return new ReceitaResponse(r.getId(), r.getConsulta().getId(), r.getEmitidaEm(), r.getObservacoes(),
                    r.getItens().stream().map(ItemReceitaResponse::de).toList());
        }
    }

    public record LembreteResponse(Integer id, Integer consultaId, LocalDateTime envioPrevisto,
                                   LocalDateTime enviadoEm, String canal, StatusLembrete status) {
        public static LembreteResponse de(Lembrete l) {
            return new LembreteResponse(l.getId(), l.getConsulta().getId(), l.getEnvioPrevisto(), l.getEnviadoEm(),
                    l.getCanal(), l.getStatus());
        }
    }

    public record ProntuarioResponse(List<AnotacaoResponse> anotacoes, List<ExameResponse> exames,
                                     List<ReceitaResponse> receitas) {
    }
}
