package br.edu.infnet.clinica.cli;

import com.fasterxml.jackson.databind.JsonNode;

import static br.edu.infnet.clinica.cli.Console.formatar;
import static br.edu.infnet.clinica.cli.Console.valor;

/** Impressao das respostas da API em formato de tabela simples. */
public final class Telas {

    private Telas() {
    }

    public static void especialidades(JsonNode lista) {
        lista.forEach(e -> System.out.printf("  [%s] %s%n", e.get("id").asText(), e.get("nome").asText()));
    }

    public static void medicos(JsonNode lista) {
        lista.forEach(m -> System.out.printf("  [%s] %s - CRM %s - %s%n", m.get("id").asText(), m.get("nome").asText(),
                m.get("crm").asText(), m.get("especialidades").toString()));
    }

    public static void pacientes(JsonNode lista) {
        lista.forEach(p -> System.out.printf("  [%s] %s - %s - tel. %s%n", p.get("id").asText(), p.get("nome").asText(),
                p.get("email").asText(), Console.valor(p, "telefone")));
    }

    public static void horarios(JsonNode lista) {
        if (lista.isEmpty()) {
            System.out.println("  Nenhum horario.");
        }
        lista.forEach(h -> System.out.printf("  [%s] %s ate %s%s%n", h.get("id").asText(), formatar(h.get("inicio")),
                formatar(h.get("fim")), h.get("bloqueado").asBoolean() ? " (BLOQUEADO)" : ""));
    }

    public static void consultas(JsonNode lista) {
        if (lista.isEmpty()) {
            System.out.println("  Nenhuma consulta.");
        }
        lista.forEach(Telas::consulta);
    }

    public static void consulta(JsonNode c) {
        System.out.printf("  [%s] %s | %s | %s com %s | paciente: %s%s%s%n", c.get("id").asText(),
                formatar(c.get("inicio")), c.get("status").asText(), valor(c, "especialidade"), valor(c, "medico"),
                valor(c, "paciente"),
                c.get("consultaOrigemId").isNull() ? "" : " | retorno da #" + c.get("consultaOrigemId").asText(),
                c.get("motivoCancelamento").isNull() ? "" : " | motivo: " + c.get("motivoCancelamento").asText());
    }

    public static void prontuario(JsonNode p) {
        System.out.println(" Anotacoes:");
        if (p.get("anotacoes").isEmpty()) System.out.println("   -");
        p.get("anotacoes").forEach(a -> System.out.printf("   Consulta #%s em %s: %s%n", a.get("consultaId").asText(),
                formatar(a.get("registradaEm")), a.get("conteudo").asText()));
        System.out.println(" Exames solicitados:");
        if (p.get("exames").isEmpty()) System.out.println("   -");
        p.get("exames").forEach(e -> System.out.printf("   Consulta #%s: %s (%s)%n", e.get("consultaId").asText(),
                e.get("nomeExame").asText(), valor(e, "orientacoes")));
        System.out.println(" Receitas:");
        if (p.get("receitas").isEmpty()) System.out.println("   -");
        p.get("receitas").forEach(r -> {
            System.out.printf("   Receita #%s (consulta #%s, %s) obs: %s%n", r.get("id").asText(),
                    r.get("consultaId").asText(), formatar(r.get("emitidaEm")), valor(r, "observacoes"));
            r.get("itens").forEach(i -> System.out.printf("     - %s %s, %s, %s por %s %s%n",
                    i.get("medicamento").asText(), i.get("dose").asText(), i.get("viaAdministracao").asText(),
                    i.get("frequencia").asText(), i.get("duracao").asText(),
                    i.get("orientacoes").isNull() ? "" : "(" + i.get("orientacoes").asText() + ")"));
        });
    }

    public static void lembretes(JsonNode lista) {
        if (lista.isEmpty()) System.out.println("  Nenhum lembrete.");
        lista.forEach(l -> System.out.printf("  Consulta #%s | %s | previsto %s | enviado %s | %s%n",
                l.get("consultaId").asText(), l.get("canal").asText(), formatar(l.get("envioPrevisto")),
                formatar(l.get("enviadoEm")), l.get("status").asText()));
    }
}
