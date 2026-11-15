package br.edu.infnet.clinica.cli;

import com.fasterxml.jackson.databind.JsonNode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Scanner;

/** Entrada e saida no terminal. */
public class Console {

    private static final DateTimeFormatter BR = DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm")
            .withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter BR_DATA = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);
    private final Scanner scanner = new Scanner(System.in);

    /** Comando que, digitado em qualquer campo de uma operacao, volta ao menu. */
    public static final String VOLTAR = "0";

    /** Le a opcao de um menu (aqui o 0 significa "sair do menu", tratado pelo proprio menu). */
    public String opcao() {
        return ler("Opcao");
    }

    /** Le um campo de uma operacao; digitar 0 cancela a operacao e volta ao menu. */
    public String texto(String rotulo) {
        String valor = ler(rotulo);
        if (VOLTAR.equals(valor)) {
            throw new OperacaoCanceladaException();
        }
        return valor;
    }

    private String ler(String rotulo) {
        System.out.print(rotulo + ": ");
        if (!scanner.hasNextLine()) {
            // Fim da entrada (Ctrl+D ou arquivo encerrado): encerra em vez de repetir o menu indefinidamente.
            System.out.println();
            System.out.println("Entrada encerrada. Ate logo!");
            System.exit(0);
        }
        return scanner.nextLine().trim();
    }

    public String textoObrigatorio(String rotulo) {
        while (true) {
            String v = texto(rotulo);
            if (!v.isEmpty()) return v;
            System.out.println("  Campo obrigatorio.");
        }
    }

    public int inteiro(String rotulo) {
        while (true) {
            try {
                return Integer.parseInt(texto(rotulo));
            } catch (NumberFormatException e) {
                System.out.println("  Informe um numero.");
            }
        }
    }

    /** Le data/hora em dd/MM/yyyy HH:mm e devolve no formato ISO esperado pela API. */
    public String dataHora(String rotulo) {
        while (true) {
            try {
                return LocalDateTime.parse(texto(rotulo + " (dd/MM/aaaa HH:mm)"), BR).toString();
            } catch (DateTimeParseException e) {
                System.out.println("  Formato invalido.");
            }
        }
    }

    /**
     * Le uma data opcional em dd/MM/aaaa (ex.: 07/05/2004) e devolve no formato ISO
     * (aaaa-mm-dd) esperado pela API, ou null se o campo ficar vazio.
     */
    public String dataOpcional(String rotulo) {
        while (true) {
            String v = texto(rotulo + " (dd/mm/aaaa, opcional)");
            if (v.isEmpty()) return null;
            try {
                LocalDate data = LocalDate.parse(v, BR_DATA);
                if (!data.isBefore(LocalDate.now())) {
                    System.out.println("  A data deve estar no passado.");
                    continue;
                }
                return data.toString();
            } catch (DateTimeParseException e) {
                System.out.println("  Formato invalido. Use dd/mm/aaaa, por exemplo 07/05/2004.");
            }
        }
    }

    public boolean confirmar(String pergunta) {
        return texto(pergunta + " (s/n)").equalsIgnoreCase("s");
    }

    public static String formatar(JsonNode isoDataHora) {
        if (isoDataHora == null || isoDataHora.isNull()) return "-";
        return LocalDateTime.parse(isoDataHora.asText()).format(BR);
    }

    public static String valor(JsonNode node, String campo) {
        JsonNode v = node.get(campo);
        return v == null || v.isNull() ? "-" : v.asText();
    }

    public void titulo(String t) {
        System.out.println();
        System.out.println("=== " + t + " ===");
    }

    /** Titulo de uma operacao, lembrando como voltar sem concluir. */
    public void tituloOperacao(String t) {
        titulo(t);
        System.out.println("(digite 0 em qualquer campo para voltar ao menu)");
    }

    public void ok(String msg) {
        System.out.println("[OK] " + msg);
    }

    public void erro(String msg) {
        System.out.println("[ERRO] " + msg);
    }
}
