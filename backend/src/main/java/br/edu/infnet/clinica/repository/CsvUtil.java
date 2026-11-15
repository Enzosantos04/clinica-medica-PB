package br.edu.infnet.clinica.repository;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Leitura e escrita de arquivos CSV (RFC 4180: separador virgula, aspas duplas). */
public final class CsvUtil {

    private CsvUtil() {
    }

    /** Le o arquivo e devolve as linhas de dados (sem o cabecalho). */
    public static List<List<String>> ler(Path arquivo) {
        if (!Files.exists(arquivo)) {
            return List.of();
        }
        try {
            List<List<String>> linhas = parse(Files.readString(arquivo, StandardCharsets.UTF_8));
            return linhas.isEmpty() ? List.of() : linhas.subList(1, linhas.size());
        } catch (IOException e) {
            throw new UncheckedIOException("Erro ao ler " + arquivo, e);
        }
    }

    /** Grava cabecalho + linhas em arquivo temporario e substitui o original (escrita atomica). */
    public static void gravar(Path arquivo, String[] cabecalho, List<List<String>> linhas) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.join(",", cabecalho)).append('\n');
        for (List<String> linha : linhas) {
            for (int i = 0; i < linha.size(); i++) {
                if (i > 0) sb.append(',');
                sb.append(escapar(linha.get(i)));
            }
            sb.append('\n');
        }
        try {
            Files.createDirectories(arquivo.toAbsolutePath().getParent());
            Path tmp = arquivo.resolveSibling(arquivo.getFileName() + ".tmp");
            Files.writeString(tmp, sb.toString(), StandardCharsets.UTF_8);
            Files.move(tmp, arquivo, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            throw new UncheckedIOException("Erro ao gravar " + arquivo, e);
        }
    }

    static String escapar(String valor) {
        if (valor == null) return "";
        if (valor.contains(",") || valor.contains("\"") || valor.contains("\n") || valor.contains("\r")) {
            return '"' + valor.replace("\"", "\"\"") + '"';
        }
        return valor;
    }

    static List<List<String>> parse(String conteudo) {
        List<List<String>> linhas = new ArrayList<>();
        List<String> atual = new ArrayList<>();
        StringBuilder campo = new StringBuilder();
        boolean entreAspas = false;
        for (int i = 0; i < conteudo.length(); i++) {
            char c = conteudo.charAt(i);
            if (entreAspas) {
                if (c == '"' && i + 1 < conteudo.length() && conteudo.charAt(i + 1) == '"') {
                    campo.append('"');
                    i++;
                } else if (c == '"') {
                    entreAspas = false;
                } else {
                    campo.append(c);
                }
            } else if (c == '"') {
                entreAspas = true;
            } else if (c == ',') {
                atual.add(campo.toString());
                campo.setLength(0);
            } else if (c == '\n') {
                atual.add(campo.toString());
                campo.setLength(0);
                linhas.add(atual);
                atual = new ArrayList<>();
            } else if (c != '\r') {
                campo.append(c);
            }
        }
        if (campo.length() > 0 || !atual.isEmpty()) {
            atual.add(campo.toString());
            linhas.add(atual);
        }
        return linhas;
    }

    // ---- conversoes (campo vazio = null) ----
    public static String txt(Object v) { return v == null ? null : v.toString(); }
    public static String str(String v) { return v == null || v.isEmpty() ? null : v; }
    public static Integer inteiro(String v) { return str(v) == null ? null : Integer.valueOf(v); }
    public static LocalDate data(String v) { return str(v) == null ? null : LocalDate.parse(v); }
    public static LocalDateTime dataHora(String v) { return str(v) == null ? null : LocalDateTime.parse(v); }
}
