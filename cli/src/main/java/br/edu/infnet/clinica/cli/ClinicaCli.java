package br.edu.infnet.clinica.cli;

import br.edu.infnet.clinica.cli.ApiClient.ApiException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Interface de linha de comando do Sistema de Gestao de Consultas Medicas.
 * Toda regra de negocio fica no back-end; o CLI apenas coleta dados e chama a API REST.
 * Uso: java -jar cli.jar [urlDoBackend]   (padrao http://localhost:8080)
 */
public class ClinicaCli {

    private final ApiClient api;
    private final Console console = new Console();
    private final ObjectMapper json = new ObjectMapper();
    private String nomeUsuario;
    private String perfil;

    public ClinicaCli(String baseUrl) {
        this.api = new ApiClient(baseUrl);
    }

    public static void main(String[] args) {
        new ClinicaCli(args.length > 0 ? args[0] : "http://localhost:8080").executar();
    }

    public void executar() {
        System.out.println("Sistema de Gestao de Consultas Medicas - CLI");
        while (true) {
            console.titulo("Inicio");
            System.out.println("1) Entrar   2) Cadastrar paciente   0) Sair");
            String op = console.opcao();
            try {
                switch (op) {
                    case "1" -> login();
                    case "2" -> cadastrarPaciente();
                    case "0" -> {
                        System.out.println("Ate logo!");
                        return;
                    }
                    default -> console.erro("Opcao invalida.");
                }
            } catch (OperacaoCanceladaException e) {
                System.out.println("[--] " + e.getMessage());
            } catch (ApiException e) {
                console.erro(e.getMessage());
            } catch (RuntimeException e) {
                // Erro inesperado: informa e volta ao menu, sem derrubar a aplicacao.
                console.erro("Erro inesperado (" + e.getClass().getSimpleName() + "): " + e.getMessage()
                        + ". Verifique se o back-end esta atualizado.");
            }
        }
    }

    private void login() {
        console.tituloOperacao("Entrar");
        Map<String, Object> corpo = Map.of("email", console.textoObrigatorio("E-mail"),
                "senha", console.textoObrigatorio("Senha"));
        JsonNode sessao = api.post("/api/auth/login", corpo);
        if (!sessao.hasNonNull("token")) {
            throw new ApiClient.ApiException("O back-end nao devolveu o token de sessao. Atualize o back-end.");
        }
        api.definirSessao(sessao.get("token").asText());
        nomeUsuario = sessao.get("nome").asText();
        perfil = sessao.get("perfil").asText();
        console.ok("Bem-vindo(a), " + nomeUsuario + ".");
        switch (sessao.get("perfil").asText()) {
            case "ADMIN" -> menuAdmin();
            case "MEDICO" -> menuMedico();
            default -> menuPaciente();
        }
        api.encerrarSessao();
    }

    private void cadastrarPaciente() {
        console.tituloOperacao("Cadastrar paciente");
        Map<String, Object> corpo = new LinkedHashMap<>();
        corpo.put("nome", console.textoObrigatorio("Nome"));
        corpo.put("email", console.textoObrigatorio("E-mail"));
        corpo.put("senha", console.textoObrigatorio("Senha (min. 6)"));
        corpo.put("telefone", console.texto("Telefone"));
        corpo.put("dataNascimento", console.dataOpcional("Data de nascimento"));
        api.post("/api/pacientes", corpo);
        console.ok("Cadastro realizado. Faca login.");
    }

    // ---------------------------------------------------------------- Administrador

    private void menuAdmin() {
        while (true) {
            console.titulo("Administrador: " + nomeUsuario);
            System.out.println("1) Cadastrar medico           2) Listar medicos");
            System.out.println("3) Cadastrar especialidade    4) Listar especialidades");
            System.out.println("0) Sair da conta   (dentro de uma opcao, 0 volta para este menu)");
            String op = console.opcao();
            try {
                switch (op) {
                    case "1" -> cadastrarMedico();
                    case "2" -> Telas.medicos(api.get("/api/medicos"));
                    case "3" -> cadastrarEspecialidade();
                    case "4" -> Telas.especialidades(api.get("/api/especialidades"));
                    case "0" -> {
                        return;
                    }
                    default -> console.erro("Opcao invalida.");
                }
            } catch (OperacaoCanceladaException e) {
                System.out.println("[--] " + e.getMessage());
            } catch (ApiException e) {
                console.erro(e.getMessage());
            } catch (RuntimeException e) {
                // Erro inesperado: informa e volta ao menu, sem derrubar a aplicacao.
                console.erro("Erro inesperado (" + e.getClass().getSimpleName() + "): " + e.getMessage()
                        + ". Verifique se o back-end esta atualizado.");
            }
        }
    }

    private void cadastrarMedico() {
        console.tituloOperacao("Cadastrar medico");
        Map<String, Object> corpo = new LinkedHashMap<>();
        corpo.put("nome", console.textoObrigatorio("Nome"));
        corpo.put("email", console.textoObrigatorio("E-mail"));
        corpo.put("senha", console.textoObrigatorio("Senha inicial (min. 6)"));
        corpo.put("crm", console.textoObrigatorio("CRM (somente numeros)"));
        corpo.put("ufCrm", console.textoObrigatorio("UF do CRM (ex.: RJ)"));
        JsonNode especialidades = api.get("/api/especialidades");
        Telas.especialidades(especialidades);
        List<Integer> ids = escolherVariosDaLista(especialidades,
                "Especialidades (ids separados por virgula, ex.: 1,2)");
        corpo.put("especialidadeIds", ids);
        JsonNode m = api.post("/api/admin/medicos", corpo);
        console.ok("Medico #" + m.get("id").asText() + " cadastrado (CRM " + m.get("crm").asText() + ").");
    }

    private void cadastrarEspecialidade() {
        console.tituloOperacao("Cadastrar especialidade");
        JsonNode e = api.post("/api/admin/especialidades", Map.of("nome", console.textoObrigatorio("Nome")));
        console.ok("Especialidade #" + e.get("id").asText() + " cadastrada.");
    }

    // ---------------------------------------------------------------- Paciente

    private void menuPaciente() {
        while (true) {
            console.titulo("Paciente: " + nomeUsuario);
            System.out.println("1) Marcar consulta            2) Reagendar consulta");
            System.out.println("3) Cancelar consulta          4) Meu historico de consultas");
            System.out.println("5) Anotacoes, exames e receitas");
            System.out.println("6) Agendar retorno            7) Meus lembretes");
            System.out.println("0) Sair da conta   (dentro de uma opcao, 0 volta para este menu)");
            String op = console.opcao();
            try {
                switch (op) {
                    case "1" -> marcarConsulta();
                    case "2" -> reagendarConsulta();
                    case "3" -> cancelarConsultaPaciente();
                    case "4" -> Telas.consultas(api.get("/api/consultas/minhas"));
                    case "5" -> Telas.prontuario(api.get("/api/prontuario"));
                    case "6" -> agendarRetorno();
                    case "7" -> Telas.lembretes(api.get("/api/lembretes"));
                    case "0" -> {
                        return;
                    }
                    default -> console.erro("Opcao invalida.");
                }
            } catch (OperacaoCanceladaException e) {
                System.out.println("[--] " + e.getMessage());
            } catch (ApiException e) {
                console.erro(e.getMessage());
            } catch (RuntimeException e) {
                // Erro inesperado: informa e volta ao menu, sem derrubar a aplicacao.
                console.erro("Erro inesperado (" + e.getClass().getSimpleName() + "): " + e.getMessage()
                        + ". Verifique se o back-end esta atualizado.");
            }
        }
    }

    /** UC01: especialidade -> medico -> horario. */
    private void marcarConsulta() {
        console.tituloOperacao("Marcar consulta");
        JsonNode especialidades = api.get("/api/especialidades");
        Telas.especialidades(especialidades);
        int especialidadeId = escolherDaLista(especialidades, "Especialidade").get("id").asInt();
        JsonNode medicos = api.get("/api/medicos?especialidadeId=" + especialidadeId);
        if (medicos.isEmpty()) {
            console.erro("Nenhum medico para esta especialidade.");
            return;
        }
        Telas.medicos(medicos);
        int medicoId = escolherDaLista(medicos, "Medico").get("id").asInt();
        int horarioId = escolherHorario(medicoId);
        if (horarioId < 0) return;
        JsonNode c = api.post("/api/consultas", Map.of("horarioId", horarioId, "especialidadeId", especialidadeId));
        console.ok("Consulta #" + c.get("id").asText() + " agendada para " + Console.formatar(c.get("inicio")) + ".");
    }

    /** UC02 */
    private void reagendarConsulta() {
        console.tituloOperacao("Reagendar consulta");
        JsonNode agendadas = consultasAgendadas(api.get("/api/consultas/minhas"));
        if (agendadas.isEmpty()) return;
        JsonNode consulta = escolherDaLista(agendadas, "Consulta");
        int medicoId = escolherMedico(consulta);
        if (medicoId < 0) return;
        int horarioId = escolherHorario(medicoId);
        if (horarioId < 0) return;
        JsonNode c = api.patch("/api/consultas/" + consulta.get("id").asInt() + "/reagendar",
                Map.of("novoHorarioId", horarioId));
        console.ok("Consulta reagendada para " + Console.formatar(c.get("inicio")) + ".");
    }

    /** UC03 */
    private void cancelarConsultaPaciente() {
        console.tituloOperacao("Cancelar consulta");
        JsonNode agendadas = consultasAgendadas(api.get("/api/consultas/minhas"));
        if (agendadas.isEmpty()) return;
        int consultaId = escolherDaLista(agendadas, "Consulta").get("id").asInt();
        String motivo = console.texto("Motivo (opcional)");
        if (!console.confirmar("Confirma o cancelamento?")) return;
        Map<String, Object> corpo = new LinkedHashMap<>();
        corpo.put("motivo", motivo.isEmpty() ? null : motivo);
        api.patch("/api/consultas/" + consultaId + "/cancelar", corpo);
        console.ok("Consulta cancelada.");
    }

    // ---------------------------------------------------------------- Medico

    private void menuMedico() {
        while (true) {
            console.titulo("Medico: " + nomeUsuario);
            System.out.println("1) Minhas consultas           2) Meus horarios");
            System.out.println("3) Abrir horario              4) Bloquear/desbloquear horario");
            System.out.println("5) Registrar anotacao         6) Solicitar exame");
            System.out.println("7) Emitir receita             8) Concluir atendimento");
            System.out.println("9) Agendar retorno            10) Cancelar consulta com motivo");
            System.out.println("11) Historico do paciente     12) Processar lembretes");
            System.out.println("0) Sair da conta   (dentro de uma opcao, 0 volta para este menu)");
            String op = console.opcao();
            try {
                switch (op) {
                    case "1" -> Telas.consultas(api.get("/api/consultas/agenda"));
                    case "2" -> Telas.horarios(api.get("/api/horarios/meus"));
                    case "3" -> abrirHorario();
                    case "4" -> alternarBloqueio();
                    case "5" -> registrarAnotacao();
                    case "6" -> solicitarExame();
                    case "7" -> emitirReceita();
                    case "8" -> concluir();
                    case "9" -> agendarRetorno();
                    case "10" -> cancelarConsultaMedico();
                    case "11" -> historicoPaciente();
                    case "12" -> console.ok("Lembretes enviados: "
                            + api.post("/api/lembretes/processar", null).get("enviados").asText());
                    case "0" -> {
                        return;
                    }
                    default -> console.erro("Opcao invalida.");
                }
            } catch (OperacaoCanceladaException e) {
                System.out.println("[--] " + e.getMessage());
            } catch (ApiException e) {
                console.erro(e.getMessage());
            } catch (RuntimeException e) {
                // Erro inesperado: informa e volta ao menu, sem derrubar a aplicacao.
                console.erro("Erro inesperado (" + e.getClass().getSimpleName() + "): " + e.getMessage()
                        + ". Verifique se o back-end esta atualizado.");
            }
        }
    }

    private void abrirHorario() {
        console.tituloOperacao("Abrir horario");
        Map<String, Object> corpo = Map.of("inicio", console.dataHora("Inicio"), "fim", console.dataHora("Fim"));
        JsonNode h = api.post("/api/horarios", corpo);
        console.ok("Horario #" + h.get("id").asText() + " criado.");
    }

    private void alternarBloqueio() {
        console.tituloOperacao("Bloquear/desbloquear horario");
        JsonNode horarios = api.get("/api/horarios/meus");
        Telas.horarios(horarios);
        if (horarios.isEmpty()) return;
        int id = escolherDaLista(horarios, "Horario").get("id").asInt();
        String acao = console.confirmar("Bloquear? (n = desbloquear)") ? "bloquear" : "desbloquear";
        api.patch("/api/horarios/" + id + "/" + acao, null);
        console.ok("Horario atualizado.");
    }

    /** UC07 */
    private void registrarAnotacao() {
        console.tituloOperacao("Registrar anotacao");
        int consultaId = escolherConsultaDoMedico();
        api.post("/api/consultas/" + consultaId + "/anotacoes",
                Map.of("conteudo", console.textoObrigatorio("Anotacao")));
        console.ok("Anotacao registrada.");
    }

    /** UC08 */
    private void solicitarExame() {
        console.tituloOperacao("Solicitar exame");
        int consultaId = escolherConsultaDoMedico();
        Map<String, Object> corpo = new LinkedHashMap<>();
        corpo.put("nomeExame", console.textoObrigatorio("Exame"));
        corpo.put("orientacoes", console.texto("Orientacoes (opcional)"));
        api.post("/api/consultas/" + consultaId + "/exames", corpo);
        console.ok("Exame solicitado.");
    }

    /** UC09 */
    private void emitirReceita() {
        console.tituloOperacao("Emitir receita");
        int consultaId = escolherConsultaDoMedico();
        List<Map<String, Object>> itens = new ArrayList<>();
        do {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("medicamento", console.textoObrigatorio("Medicamento"));
            item.put("dose", console.textoObrigatorio("Dose"));
            item.put("viaAdministracao", console.textoObrigatorio("Via de administracao"));
            item.put("frequencia", console.textoObrigatorio("Frequencia"));
            item.put("duracao", console.textoObrigatorio("Duracao"));
            item.put("orientacoes", console.texto("Orientacoes (opcional)"));
            itens.add(item);
        } while (console.confirmar("Adicionar outro medicamento?"));
        Map<String, Object> corpo = new LinkedHashMap<>();
        corpo.put("observacoes", console.texto("Observacoes gerais (opcional)"));
        corpo.put("itens", itens);
        JsonNode r = api.post("/api/consultas/" + consultaId + "/receitas", corpo);
        console.ok("Receita #" + r.get("id").asText() + " emitida com " + itens.size() + " item(ns).");
    }

    private void concluir() {
        console.tituloOperacao("Concluir atendimento");
        int consultaId = escolherConsultaDoMedico();
        api.patch("/api/consultas/" + consultaId + "/concluir", null);
        console.ok("Consulta marcada como REALIZADA.");
    }

    /** UC11 */
    private void cancelarConsultaMedico() {
        console.tituloOperacao("Cancelar consulta com motivo");
        int consultaId = escolherConsultaDoMedico();
        String motivo = console.textoObrigatorio("Motivo do cancelamento");
        api.patch("/api/consultas/" + consultaId + "/cancelar", Map.of("motivo", motivo));
        console.ok("Consulta cancelada.");
    }

    /** UC12 */
    private void historicoPaciente() {
        console.tituloOperacao("Historico do paciente");
        JsonNode pacientes = api.get("/api/pacientes/meus");
        if (pacientes.isEmpty()) {
            console.erro("Voce ainda nao possui pacientes (nenhuma consulta agendada com voce).");
            return;
        }
        System.out.println("Seus pacientes:");
        Telas.pacientes(pacientes);
        JsonNode paciente = escolherDaLista(pacientes, "Paciente");
        int pacienteId = paciente.get("id").asInt();
        System.out.println("Paciente: " + paciente.get("nome").asText());
        console.titulo("Consultas");
        Telas.consultas(api.get("/api/pacientes/" + pacienteId + "/historico"));
        console.titulo("Registros clinicos");
        Telas.prontuario(api.get("/api/pacientes/" + pacienteId + "/prontuario"));
    }

    // ---------------------------------------------------------------- Comum

    /** UC10 - medico ou paciente; o retorno usa a mesma especialidade da consulta de origem. */
    private void agendarRetorno() {
        console.tituloOperacao("Agendar retorno");
        // Paciente ve as proprias consultas; medico ve as que atendeu. Cancelada nao gera retorno.
        JsonNode todas = api.get("MEDICO".equals(perfil) ? "/api/consultas/agenda" : "/api/consultas/minhas");
        List<JsonNode> candidatas = new ArrayList<>();
        todas.forEach(c -> {
            if (!"CANCELADA".equals(c.get("status").asText())) candidatas.add(c);
        });
        if (candidatas.isEmpty()) {
            console.erro("Nao ha consultas que possam originar retorno.");
            return;
        }
        candidatas.forEach(Telas::consulta);
        JsonNode origem = escolherDaLista(json.valueToTree(candidatas), "Consulta de origem");
        int origemId = origem.get("id").asInt();
        int medicoId = escolherMedico(origem);
        if (medicoId < 0) return;
        int horarioId = escolherHorario(medicoId);
        if (horarioId < 0) return;
        JsonNode c = api.post("/api/consultas/" + origemId + "/retorno", Map.of("horarioId", horarioId));
        console.ok("Retorno #" + c.get("id").asText() + " agendado para " + Console.formatar(c.get("inicio")) + ".");
    }

    private int escolherHorario(int medicoId) {
        JsonNode horarios = api.get("/api/medicos/" + medicoId + "/horarios-disponiveis");
        if (horarios.isEmpty()) {
            console.erro("Nao ha horarios disponiveis para este medico.");
            return -1;
        }
        Telas.horarios(horarios);
        return escolherDaLista(horarios, "Horario").get("id").asInt();
    }

    private int escolherConsultaDoMedico() {
        JsonNode consultas = api.get("/api/consultas/agenda");
        Telas.consultas(consultas);
        if (consultas.isEmpty()) {
            throw new OperacaoCanceladaException();
        }
        return escolherDaLista(consultas, "Consulta").get("id").asInt();
    }

    /**
     * Lista os medicos que atendem a especialidade da consulta (regra 4) e pede a escolha.
     * Devolve -1 se nenhum medico atender a especialidade.
     */
    private int escolherMedico(JsonNode consulta) {
        JsonNode medicos = api.get("/api/medicos?especialidadeId=" + especialidadeDa(consulta));
        if (medicos.isEmpty()) {
            console.erro("Nenhum medico atende " + consulta.get("especialidade").asText() + ".");
            return -1;
        }
        System.out.println("Medicos de " + consulta.get("especialidade").asText()
                + " (atual: " + consulta.get("medico").asText() + "):");
        Telas.medicos(medicos);
        return escolherDaLista(medicos, "Medico").get("id").asInt();
    }

    /**
     * Id da especialidade da consulta. Se a API nao enviar o campo especialidadeId
     * (back-end de versao anterior), procura a especialidade pelo nome.
     */
    private int especialidadeDa(JsonNode consulta) {
        JsonNode id = consulta.get("especialidadeId");
        if (id != null && !id.isNull()) {
            return id.asInt();
        }
        String nome = consulta.get("especialidade").asText();
        for (JsonNode e : api.get("/api/especialidades")) {
            if (e.get("nome").asText().equalsIgnoreCase(nome)) {
                return e.get("id").asInt();
            }
        }
        throw new ApiException("Especialidade '" + nome + "' nao encontrada.");
    }

    /** Pede um ou mais ids separados por virgula, todos presentes na lista exibida. */
    private List<Integer> escolherVariosDaLista(JsonNode lista, String rotulo) {
        while (true) {
            List<Integer> escolhidos = new ArrayList<>();
            boolean valido = true;
            for (String parte : console.textoObrigatorio(rotulo).split(",")) {
                Integer id = null;
                try {
                    id = Integer.parseInt(parte.trim());
                } catch (NumberFormatException e) {
                    // tratado abaixo
                }
                boolean existe = false;
                for (JsonNode item : lista) {
                    if (id != null && item.get("id").asInt() == id) existe = true;
                }
                if (!existe) {
                    console.erro("'" + parte.trim() + "' nao esta na lista acima.");
                    valido = false;
                    break;
                }
                if (!escolhidos.contains(id)) escolhidos.add(id);
            }
            if (valido) return escolhidos;
        }
    }

    /** Pede um id ate que seja um dos itens exibidos (0 volta ao menu). */
    private JsonNode escolherDaLista(JsonNode lista, String rotulo) {
        while (true) {
            int id = console.inteiro(rotulo);
            for (JsonNode item : lista) {
                if (item.get("id").asInt() == id) return item;
            }
            console.erro("Escolha um dos ids listados acima.");
        }
    }

    private JsonNode consultasAgendadas(JsonNode todas) {
        List<JsonNode> agendadas = new ArrayList<>();
        todas.forEach(c -> {
            if ("AGENDADA".equals(c.get("status").asText())) agendadas.add(c);
        });
        if (agendadas.isEmpty()) {
            console.erro("Voce nao possui consultas agendadas.");
        }
        agendadas.forEach(Telas::consulta);
        return json.valueToTree(agendadas);
    }
}
